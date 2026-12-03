package br.pucminas.prisma.dto;

import br.pucminas.prisma.model.Cobranca;

/** Cobrança com o nome do aluno. */
public record CobrancaDTO(Cobranca cobranca, String alunoNome, String alunoMatricula) { }
