package br.pucminas.prisma.model.enums;

/** Situação da cobrança enviada ao Sistema de Cobranças. */
public enum StatusCobranca {
    /** Pode mudar enquanto o período de matrículas estiver aberto */
    ABERTA,
    /** Valor final, calculado no encerramento do período */
    FECHADA
}
