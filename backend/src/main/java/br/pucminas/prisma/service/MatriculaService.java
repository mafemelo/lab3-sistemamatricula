package br.pucminas.prisma.service;

import br.pucminas.prisma.dto.AlunoNaTurmaDTO;
import br.pucminas.prisma.dto.DisciplinaDTO;
import br.pucminas.prisma.dto.MatriculaDTO;
import br.pucminas.prisma.dto.MatriculaRequest;
import br.pucminas.prisma.dto.TurmaDTO;
import br.pucminas.prisma.exception.RecursoNaoEncontradoException;
import br.pucminas.prisma.exception.RegraNegocioException;
import br.pucminas.prisma.model.Aluno;
import br.pucminas.prisma.model.Curriculo;
import br.pucminas.prisma.model.Curso;
import br.pucminas.prisma.model.Disciplina;
import br.pucminas.prisma.model.Matricula;
import br.pucminas.prisma.model.enums.PrioridadeMatricula;
import br.pucminas.prisma.model.enums.StatusDisciplina;
import br.pucminas.prisma.model.enums.StatusMatricula;
import br.pucminas.prisma.repository.AlunoRepository;
import br.pucminas.prisma.repository.CurriculoRepository;
import br.pucminas.prisma.repository.CursoRepository;
import br.pucminas.prisma.repository.DisciplinaRepository;
import br.pucminas.prisma.repository.MatriculaRepository;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Regras de matrícula do aluno e consulta de turmas do professor. */
@Service
public class MatriculaService {

    private final MatriculaRepository matriculas;
    private final DisciplinaRepository disciplinas;
    private final AlunoRepository alunos;
    private final CursoRepository cursos;
    private final CurriculoRepository curriculos;
    private final CurriculoService curriculoService;
    private final DisciplinaService disciplinaService;
    private final CobrancaService cobrancaService;
    private final MongoTemplate mongo;

    public MatriculaService(MatriculaRepository matriculas, DisciplinaRepository disciplinas, AlunoRepository alunos,
                            CursoRepository cursos, CurriculoRepository curriculos, CurriculoService curriculoService,
                            DisciplinaService disciplinaService, CobrancaService cobrancaService, MongoTemplate mongo) {
        this.matriculas = matriculas;
        this.disciplinas = disciplinas;
        this.alunos = alunos;
        this.cursos = cursos;
        this.curriculos = curriculos;
        this.curriculoService = curriculoService;
        this.disciplinaService = disciplinaService;
        this.cobrancaService = cobrancaService;
        this.mongo = mongo;
    }

    /**
     * Matricula o aluno em uma disciplina do currículo atual.
     * Regras: período aberto; disciplina ofertada; sem repetir disciplina;
     * no máximo 4 de 1ª opção e 2 alternativas; no máximo 60 alunos por disciplina.
     */
    public MatriculaDTO matricular(String alunoId, MatriculaRequest request) {
        if (request == null || request.disciplinaId() == null || request.prioridade() == null) {
            throw new RegraNegocioException("Informe a disciplina e se ela é 1ª opção ou alternativa.");
        }
        Curriculo curriculo = curriculoService.atual();
        if (!curriculo.isPeriodoAberto()) throw new RegraNegocioException("O período de matrículas não está aberto.");
        if (!curriculo.ofereceDisciplina(request.disciplinaId())) throw new RegraNegocioException("Esta disciplina não é ofertada neste semestre.");
        Disciplina disciplina = disciplinaService.buscar(request.disciplinaId());

        List<Matricula> vigentes = matriculas.findByAlunoIdAndCurriculoId(alunoId, curriculo.getId()).stream()
                .filter(Matricula::isVigente).toList();
        if (vigentes.stream().anyMatch(m -> m.getDisciplinaId().equals(disciplina.getId()))) {
            throw new RegraNegocioException("Você já escolheu esta disciplina.");
        }
        long primeiras = vigentes.stream().filter(Matricula::isPrimeiraOpcao).count();
        long alternativas = vigentes.size() - primeiras;
        boolean ehPrimeira = request.prioridade() == PrioridadeMatricula.PRIMEIRA_OPCAO;

        if (ehPrimeira && primeiras >= Aluno.MAX_PRIMEIRA_OPCAO) {
            throw new RegraNegocioException("Você já escolheu as " + Aluno.MAX_PRIMEIRA_OPCAO + " disciplinas de 1ª opção.");
        }
        if (!ehPrimeira && alternativas >= Aluno.MAX_ALTERNATIVAS) {
            throw new RegraNegocioException("Você já escolheu as " + Aluno.MAX_ALTERNATIVAS + " disciplinas alternativas.");
        }

        if (ehPrimeira) {
            reservarVaga(disciplina.getId());
        } else if (disciplina.getStatus() != StatusDisciplina.ABERTA) {
            throw new RegraNegocioException("Disciplina lotada: as matrículas para ela foram encerradas.");
        }

        Matricula m = new Matricula();
        m.setAlunoId(alunoId);
        m.setDisciplinaId(disciplina.getId());
        m.setCurriculoId(curriculo.getId());
        m.setPrioridade(request.prioridade());
        m.setOrdem((int) (ehPrimeira ? primeiras + 1 : alternativas + 1));
        m.setStatus(ehPrimeira ? StatusMatricula.INSCRITA : StatusMatricula.RESERVA);
        m.setDataInscricao(LocalDateTime.now());
        Matricula salva = matriculas.save(m);

        // Após a inscrição, o Sistema de Cobranças é notificado
        cobrancaService.notificar(alunoId, curriculo, false);

        return paraDTO(salva, disciplinaService.paraDTO(disciplinaService.buscar(disciplina.getId())));
    }

    /** Cancela uma matrícula do próprio aluno, liberando a vaga. Só dentro do período. */
    public void cancelar(String alunoId, String matriculaId) {
        Matricula m = matriculas.findById(matriculaId)
                .filter(x -> x.getAlunoId().equals(alunoId))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matrícula não encontrada."));
        Curriculo curriculo = curriculos.findById(m.getCurriculoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Currículo não encontrado."));
        if (!curriculo.isPeriodoAberto()) throw new RegraNegocioException("O período de matrículas não está aberto: não é possível cancelar.");
        if (!m.isVigente()) throw new RegraNegocioException("Esta matrícula já foi cancelada.");

        if (m.getStatus() == StatusMatricula.INSCRITA) {
            liberarVaga(m.getDisciplinaId());
        }
        m.cancelar();
        matriculas.save(m);
        cobrancaService.notificar(alunoId, curriculo, false);
    }

    /** Matrículas do aluno no semestre atual. */
    public List<MatriculaDTO> listarDoAluno(String alunoId) {
        return curriculoService.atualOpcional().map(c -> {
            List<Matricula> lista = matriculas.findByAlunoIdAndCurriculoId(alunoId, c.getId());
            Map<String, DisciplinaDTO> mapa = mapaDisciplinas(lista.stream().map(Matricula::getDisciplinaId).collect(Collectors.toSet()));
            return lista.stream()
                    .sorted(Comparator.comparing(Matricula::getPrioridade).thenComparingInt(Matricula::getOrdem))
                    .map(m -> paraDTO(m, mapa.get(m.getDisciplinaId())))
                    .toList();
        }).orElse(List.of());
    }

    /** Disciplinas do professor no semestre atual, com os alunos matriculados em cada uma. */
    public List<TurmaDTO> turmasDoProfessor(String professorId) {
        return curriculoService.atualOpcional().map(c -> disciplinas.findByProfessorId(professorId).stream()
                .filter(d -> c.ofereceDisciplina(d.getId()))
                .map(d -> new TurmaDTO(disciplinaService.paraDTO(d), alunosDaDisciplina(d.getId(), c.getId())))
                .sorted(Comparator.comparing(t -> t.disciplina().nome()))
                .toList()).orElse(List.of());
    }

    /** Turma de uma disciplina no semestre atual (visão da secretaria). */
    public TurmaDTO turma(String disciplinaId) {
        Curriculo c = curriculoService.atual();
        return new TurmaDTO(disciplinaService.paraDTO(disciplinaService.buscar(disciplinaId)), alunosDaDisciplina(disciplinaId, c.getId()));
    }

    // ===================== auxiliares =====================

    private List<AlunoNaTurmaDTO> alunosDaDisciplina(String disciplinaId, String curriculoId) {
        Map<String, Curso> mapaCursos = cursos.findAll().stream().collect(Collectors.toMap(Curso::getId, Function.identity()));
        List<Matricula> lista = matriculas.findByDisciplinaIdAndCurriculoId(disciplinaId, curriculoId).stream()
                .filter(m -> m.getStatus() == StatusMatricula.INSCRITA || m.getStatus() == StatusMatricula.EFETIVADA)
                .toList();
        Map<String, Aluno> mapaAlunos = alunos.findAllById(lista.stream().map(Matricula::getAlunoId).toList()).stream()
                .collect(Collectors.toMap(Aluno::getId, Function.identity()));
        return lista.stream()
                .filter(m -> mapaAlunos.containsKey(m.getAlunoId()))
                .map(m -> {
                    Aluno a = mapaAlunos.get(m.getAlunoId());
                    Curso curso = a.getCursoId() == null ? null : mapaCursos.get(a.getCursoId());
                    return new AlunoNaTurmaDTO(a.getId(), a.getNome(), a.getMatricula(), a.getEmail(),
                            curso == null ? "—" : curso.getNome(), m.getPrioridade(), m.getStatus());
                })
                .sorted(Comparator.comparing(AlunoNaTurmaDTO::nome))
                .toList();
    }

    /**
     * Reserva uma vaga de forma atômica no MongoDB: só incrementa se a disciplina estiver ABERTA
     * e com menos de 60 alunos. Evita passar de 60 quando dois alunos se matriculam ao mesmo tempo.
     */
    private void reservarVaga(String disciplinaId) {
        Query query = new Query(Criteria.where("id").is(disciplinaId)
                .and("status").is(StatusDisciplina.ABERTA.name())
                .and("alunosInscritos").lt(Disciplina.MAX_ALUNOS));
        Update update = new Update().inc("alunosInscritos", 1);
        Disciplina atualizada = mongo.findAndModify(query, update, FindAndModifyOptions.options().returnNew(true), Disciplina.class);
        if (atualizada == null) {
            throw new RegraNegocioException("Disciplina lotada: as matrículas para ela foram encerradas (máximo de " + Disciplina.MAX_ALUNOS + " alunos).");
        }
        if (atualizada.getAlunosInscritos() >= Disciplina.MAX_ALUNOS) {
            mongo.updateFirst(new Query(Criteria.where("id").is(disciplinaId)),
                    new Update().set("status", StatusDisciplina.LOTADA.name()), Disciplina.class);
        }
    }

    /** Libera uma vaga; se a disciplina estava LOTADA, ela volta a aceitar matrículas. */
    private void liberarVaga(String disciplinaId) {
        Query query = new Query(Criteria.where("id").is(disciplinaId).and("alunosInscritos").gt(0));
        Update update = new Update().inc("alunosInscritos", -1).set("status", StatusDisciplina.ABERTA.name());
        mongo.updateFirst(query, update, Disciplina.class);
    }

    private Map<String, DisciplinaDTO> mapaDisciplinas(Set<String> ids) {
        return disciplinaService.paraDTOs(disciplinas.findAllById(ids)).stream()
                .collect(Collectors.toMap(DisciplinaDTO::id, Function.identity()));
    }

    private MatriculaDTO paraDTO(Matricula m, DisciplinaDTO d) {
        return new MatriculaDTO(m.getId(), m.getPrioridade(), m.getOrdem(), m.getStatus(), m.getDataInscricao(), d);
    }
}
