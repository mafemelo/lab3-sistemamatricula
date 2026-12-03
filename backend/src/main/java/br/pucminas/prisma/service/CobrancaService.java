package br.pucminas.prisma.service;

import br.pucminas.prisma.dto.CobrancaDTO;
import br.pucminas.prisma.exception.RecursoNaoEncontradoException;
import br.pucminas.prisma.integration.SistemaCobrancas;
import br.pucminas.prisma.model.Aluno;
import br.pucminas.prisma.model.Cobranca;
import br.pucminas.prisma.model.Curriculo;
import br.pucminas.prisma.model.Disciplina;
import br.pucminas.prisma.model.Matricula;
import br.pucminas.prisma.model.enums.StatusMatricula;
import br.pucminas.prisma.repository.AlunoRepository;
import br.pucminas.prisma.repository.CobrancaRepository;
import br.pucminas.prisma.repository.CurriculoRepository;
import br.pucminas.prisma.repository.DisciplinaRepository;
import br.pucminas.prisma.repository.MatriculaRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Monta e consulta as cobranças, notificando o Sistema de Cobranças. */
@Service
public class CobrancaService {

    private final SistemaCobrancas sistemaCobrancas;
    private final CobrancaRepository cobrancas;
    private final MatriculaRepository matriculas;
    private final DisciplinaRepository disciplinas;
    private final AlunoRepository alunos;
    private final CurriculoRepository curriculos;

    public CobrancaService(SistemaCobrancas sistemaCobrancas, CobrancaRepository cobrancas, MatriculaRepository matriculas,
                           DisciplinaRepository disciplinas, AlunoRepository alunos, CurriculoRepository curriculos) {
        this.sistemaCobrancas = sistemaCobrancas;
        this.cobrancas = cobrancas;
        this.matriculas = matriculas;
        this.disciplinas = disciplinas;
        this.alunos = alunos;
        this.curriculos = curriculos;
    }

    /**
     * Notifica o Sistema de Cobranças com as disciplinas cobráveis do aluno no semestre.
     * Durante o período: as de 1ª opção inscritas. No encerramento (valorFinal): as efetivadas.
     */
    public void notificar(String alunoId, Curriculo curriculo, boolean valorFinal) {
        Aluno aluno = alunos.findById(alunoId).orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado."));
        StatusMatricula cobravel = valorFinal ? StatusMatricula.EFETIVADA : StatusMatricula.INSCRITA;
        List<String> ids = matriculas.findByAlunoIdAndCurriculoId(alunoId, curriculo.getId()).stream()
                .filter(m -> m.getStatus() == cobravel)
                .map(Matricula::getDisciplinaId)
                .toList();
        List<Disciplina> lista = disciplinas.findAllById(ids);
        sistemaCobrancas.notificarInscricao(aluno, curriculo, lista, valorFinal);
    }

    /** Cobrança do aluno no semestre atual (ou null se ainda não houver). */
    public Cobranca doAluno(String alunoId) {
        return curriculos.findFirstByOrderByDataGeracaoDesc()
                .flatMap(c -> cobrancas.findByAlunoIdAndCurriculoId(alunoId, c.getId()))
                .orElse(null);
    }

    /** Todas as cobranças do semestre atual, com o nome do aluno. */
    public List<CobrancaDTO> doSemestreAtual() {
        return curriculos.findFirstByOrderByDataGeracaoDesc().map(c -> {
            Map<String, Aluno> mapa = alunos.findAll().stream().collect(Collectors.toMap(Aluno::getId, Function.identity()));
            return cobrancas.findByCurriculoId(c.getId()).stream()
                    .map(cb -> {
                        Aluno a = mapa.get(cb.getAlunoId());
                        return new CobrancaDTO(cb, a == null ? "—" : a.getNome(), a == null ? "—" : a.getMatricula());
                    })
                    .sorted(Comparator.comparing(CobrancaDTO::alunoNome))
                    .toList();
        }).orElse(List.of());
    }
}
