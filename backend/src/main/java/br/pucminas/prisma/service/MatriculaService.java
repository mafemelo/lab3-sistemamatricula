package br.pucminas.prisma.service;

import br.pucminas.prisma.dto.*;
import br.pucminas.prisma.model.*;
import br.pucminas.prisma.model.enums.*;
import org.springframework.stereotype.Service;

import java.util.List;

/** Regras de matrícula do aluno (stub — Projeto Estrutural) */
@Service
public class MatriculaService {

    /** Matricula o aluno (4 de 1ª opção + 2 alternativas, máx. 60 por disciplina) */
    public MatriculaDTO matricular(String alunoId, MatriculaRequest request) {
        throw new UnsupportedOperationException("TODO: implementar");
    }

    /** Cancela uma matrícula dentro do período */
    public void cancelar(String alunoId, String matriculaId) {
        throw new UnsupportedOperationException("TODO: implementar");
    }

    /** Matrículas do aluno no semestre atual */
    public List<MatriculaDTO> listarDoAluno(String alunoId) {
        throw new UnsupportedOperationException("TODO: implementar");
    }

    /** Disciplinas do professor com seus alunos */
    public List<TurmaDTO> turmasDoProfessor(String professorId) {
        throw new UnsupportedOperationException("TODO: implementar");
    }
}
