package br.pucminas.prisma.model.enums;

/** Situação do currículo do semestre. */
public enum StatusCurriculo {
    /** Currículo gerado, período ainda não aberto */
    PLANEJADO,
    /** Período de matrículas em andamento */
    MATRICULAS_ABERTAS,
    /** Período de matrículas encerrado */
    ENCERRADO
}
