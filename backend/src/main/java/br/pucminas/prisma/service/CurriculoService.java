package br.pucminas.prisma.service;

import br.pucminas.prisma.dto.CurriculoDTO;
import br.pucminas.prisma.dto.CurriculoRequest;
import br.pucminas.prisma.dto.ResultadoEncerramento;
import br.pucminas.prisma.exception.RecursoNaoEncontradoException;
import br.pucminas.prisma.exception.RegraNegocioException;
import br.pucminas.prisma.model.Curriculo;
import br.pucminas.prisma.model.Disciplina;
import br.pucminas.prisma.model.Matricula;
import br.pucminas.prisma.model.PeriodoMatricula;
import br.pucminas.prisma.model.enums.PrioridadeMatricula;
import br.pucminas.prisma.model.enums.StatusCurriculo;
import br.pucminas.prisma.model.enums.StatusDisciplina;
import br.pucminas.prisma.model.enums.StatusMatricula;
import br.pucminas.prisma.repository.CurriculoRepository;
import br.pucminas.prisma.repository.DisciplinaRepository;
import br.pucminas.prisma.repository.MatriculaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Currículo do semestre e período de matrículas (secretaria). */
@Service
public class CurriculoService {

    private final CurriculoRepository curriculos;
    private final DisciplinaRepository disciplinas;
    private final MatriculaRepository matriculas;
    private final DisciplinaService disciplinaService;
    private final CobrancaService cobrancaService;

    public CurriculoService(CurriculoRepository curriculos, DisciplinaRepository disciplinas, MatriculaRepository matriculas,
                            DisciplinaService disciplinaService, CobrancaService cobrancaService) {
        this.curriculos = curriculos;
        this.disciplinas = disciplinas;
        this.matriculas = matriculas;
        this.disciplinaService = disciplinaService;
        this.cobrancaService = cobrancaService;
    }

    /**
     * Gera o currículo de um novo semestre com as disciplinas ofertadas.
     * As disciplinas escolhidas recomeçam o semestre com 0 alunos e status ABERTA.
     */
    public Curriculo gerarCurriculo(CurriculoRequest request) {
        if (request == null || request.semestre() == null || request.semestre().isBlank()) {
            throw new RegraNegocioException("Informe o semestre (ex.: 2027/2).");
        }
        if (request.disciplinaIds() == null || request.disciplinaIds().isEmpty()) {
            throw new RegraNegocioException("Selecione pelo menos uma disciplina para o currículo.");
        }
        atualOpcional().ifPresent(c -> {
            if (c.getStatus() == StatusCurriculo.MATRICULAS_ABERTAS) {
                throw new RegraNegocioException("Encerre o período de matrículas do semestre " + c.getSemestre() + " antes de gerar outro currículo.");
            }
        });
        Set<String> ids = new LinkedHashSet<>(request.disciplinaIds());
        List<Disciplina> lista = disciplinas.findAllById(ids);
        if (lista.size() != ids.size()) throw new RegraNegocioException("Há disciplinas inválidas na seleção.");

        for (Disciplina d : lista) {
            d.setAlunosInscritos(0);
            d.setStatus(StatusDisciplina.ABERTA);
        }
        disciplinas.saveAll(lista);

        Curriculo c = new Curriculo();
        c.setSemestre(request.semestre().trim());
        c.setDisciplinaIds(new ArrayList<>(ids));
        c.setStatus(StatusCurriculo.PLANEJADO);
        c.setPeriodo(new PeriodoMatricula());
        c.setDataGeracao(LocalDateTime.now());
        return curriculos.save(c);
    }

    public Optional<Curriculo> atualOpcional() {
        return curriculos.findFirstByOrderByDataGeracaoDesc();
    }

    /** Currículo mais recente (semestre atual). */
    public Curriculo atual() {
        return atualOpcional().orElseThrow(() -> new RecursoNaoEncontradoException("Nenhum currículo foi gerado ainda."));
    }

    /** Currículo atual com as disciplinas ofertadas; null se ainda não houver currículo. */
    public CurriculoDTO atualDTO() {
        return atualOpcional().map(this::paraDTO).orElse(null);
    }

    public List<CurriculoDTO> historico() {
        return curriculos.findAll().stream()
                .sorted(Comparator.comparing(Curriculo::getDataGeracao, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(c -> new CurriculoDTO(c.getId(), c.getSemestre(), c.getStatus(), c.getPeriodo(), c.getDataGeracao(),
                        c.isPeriodoAberto(), List.of()))
                .toList();
    }

    public Curriculo abrirPeriodo(String id) {
        Curriculo c = buscar(id);
        if (c.getStatus() == StatusCurriculo.ENCERRADO) throw new RegraNegocioException("O período deste semestre já foi encerrado.");
        if (c.getStatus() == StatusCurriculo.MATRICULAS_ABERTAS) throw new RegraNegocioException("O período de matrículas já está aberto.");
        Curriculo maisRecente = atual();
        if (!maisRecente.getId().equals(c.getId())) throw new RegraNegocioException("Só é possível abrir o período do currículo mais recente.");
        c.getPeriodo().abrir();
        c.setStatus(StatusCurriculo.MATRICULAS_ABERTAS);
        return curriculos.save(c);
    }

    /**
     * Encerra o período de matrículas:
     * 1) disciplina com 3 ou mais alunos de 1ª opção fica ATIVA; com menos de 3, é CANCELADA;
     * 2) matrículas de 1ª opção em disciplinas ativas são efetivadas; nas canceladas, ficam DISCIPLINA_CANCELADA;
     * 3) para cada 1ª opção perdida, o aluno recebe a próxima alternativa (na ordem de escolha) que esteja ATIVA e com vaga;
     * 4) o Sistema de Cobranças é notificado com o valor final de cada aluno.
     */
    public ResultadoEncerramento encerrarPeriodo(String id) {
        Curriculo c = buscar(id);
        if (c.getStatus() != StatusCurriculo.MATRICULAS_ABERTAS) {
            throw new RegraNegocioException("O período de matrículas deste semestre não está aberto.");
        }
        Map<String, Disciplina> mapa = disciplinas.findAllById(c.getDisciplinaIds()).stream()
                .collect(Collectors.toMap(Disciplina::getId, Function.identity()));

        // 1) avalia o mínimo de 3 alunos
        mapa.values().forEach(Disciplina::encerrarPeriodo);

        List<Matricula> todas = matriculas.findByCurriculoId(c.getId());

        // 2) efetiva ou marca as de 1ª opção
        for (Matricula m : todas) {
            if (m.getPrioridade() == PrioridadeMatricula.PRIMEIRA_OPCAO && m.getStatus() == StatusMatricula.INSCRITA) {
                Disciplina d = mapa.get(m.getDisciplinaId());
                if (d != null && d.getStatus() == StatusDisciplina.ATIVA) m.efetivar();
                else m.setStatus(StatusMatricula.DISCIPLINA_CANCELADA);
            }
        }

        // 3) promove alternativas para quem perdeu disciplinas de 1ª opção
        int promovidas = 0;
        Map<String, List<Matricula>> porAluno = todas.stream().collect(Collectors.groupingBy(Matricula::getAlunoId));
        for (List<Matricula> doAluno : porAluno.values()) {
            long perdidas = doAluno.stream().filter(m -> m.getStatus() == StatusMatricula.DISCIPLINA_CANCELADA).count();
            List<Matricula> alternativas = doAluno.stream()
                    .filter(m -> m.getPrioridade() == PrioridadeMatricula.ALTERNATIVA && m.getStatus() == StatusMatricula.RESERVA)
                    .sorted(Comparator.comparingInt(Matricula::getOrdem))
                    .toList();
            for (Matricula alt : alternativas) {
                Disciplina d = mapa.get(alt.getDisciplinaId());
                boolean podeUsar = perdidas > 0 && d != null && d.getStatus() == StatusDisciplina.ATIVA
                        && d.getAlunosInscritos() < Disciplina.MAX_ALUNOS;
                if (podeUsar) {
                    alt.efetivar();
                    d.setAlunosInscritos(d.getAlunosInscritos() + 1);
                    perdidas--;
                    promovidas++;
                } else {
                    alt.setStatus(StatusMatricula.NAO_UTILIZADA);
                }
            }
        }

        disciplinas.saveAll(mapa.values());
        matriculas.saveAll(todas);
        c.getPeriodo().encerrar();
        c.setStatus(StatusCurriculo.ENCERRADO);
        curriculos.save(c);

        // 4) cobrança final
        Set<String> alunosComMatricula = porAluno.keySet();
        alunosComMatricula.forEach(alunoId -> cobrancaService.notificar(alunoId, c, true));

        List<String> ativas = mapa.values().stream().filter(d -> d.getStatus() == StatusDisciplina.ATIVA)
                .map(d -> d.getCodigo() + " · " + d.getNome() + " (" + d.getAlunosInscritos() + " alunos)").sorted().toList();
        List<String> canceladas = mapa.values().stream().filter(d -> d.getStatus() == StatusDisciplina.CANCELADA)
                .map(d -> d.getCodigo() + " · " + d.getNome() + " (" + d.getAlunosInscritos() + " alunos)").sorted().toList();
        return new ResultadoEncerramento(c.getSemestre(), ativas, canceladas, promovidas, alunosComMatricula.size());
    }

    private Curriculo buscar(String id) {
        return curriculos.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Currículo não encontrado."));
    }

    private CurriculoDTO paraDTO(Curriculo c) {
        return new CurriculoDTO(c.getId(), c.getSemestre(), c.getStatus(), c.getPeriodo(), c.getDataGeracao(),
                c.isPeriodoAberto(), disciplinaService.paraDTOs(disciplinas.findAllById(c.getDisciplinaIds())));
    }
}
