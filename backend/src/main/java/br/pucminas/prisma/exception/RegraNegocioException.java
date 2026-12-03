package br.pucminas.prisma.exception;

/** Violação de uma regra de negócio (ex.: disciplina lotada, período fechado). Vira HTTP 400. */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) { super(mensagem); }
}
