package br.pucminas.prisma.model.enums;

/** Situação de uma disciplina no semestre. */
public enum StatusDisciplina {
    /** Aceitando matrículas */
    ABERTA,
    /** Atingiu 60 alunos: matrículas encerradas */
    LOTADA,
    /** Período encerrado com 3 ou mais alunos: vai ocorrer */
    ATIVA,
    /** Período encerrado com menos de 3 alunos: não vai ocorrer */
    CANCELADA
}
