package br.pucminas.prisma.dto;

import br.pucminas.prisma.model.enums.PrioridadeMatricula;

/** Pedido de matrícula do aluno: disciplina + 1ª opção ou alternativa. */
public record MatriculaRequest(String disciplinaId, PrioridadeMatricula prioridade) { }
