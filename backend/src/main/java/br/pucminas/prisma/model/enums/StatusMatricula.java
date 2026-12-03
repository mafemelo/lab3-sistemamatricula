package br.pucminas.prisma.model.enums;

/** Situação de uma matrícula. */
public enum StatusMatricula {
    /** 1ª opção registrada (ocupa vaga) */
    INSCRITA,
    /** Alternativa aguardando o encerramento (não ocupa vaga) */
    RESERVA,
    /** Confirmada no encerramento do período */
    EFETIVADA,
    /** Cancelada pelo aluno */
    CANCELADA,
    /** A disciplina não atingiu o mínimo de 3 alunos */
    DISCIPLINA_CANCELADA,
    /** Alternativa que não precisou ser usada */
    NAO_UTILIZADA
}
