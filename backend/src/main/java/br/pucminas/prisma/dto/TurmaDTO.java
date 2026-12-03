package br.pucminas.prisma.dto;

import java.util.List;

/** Disciplina do professor com a lista de alunos matriculados. */
public record TurmaDTO(DisciplinaDTO disciplina, List<AlunoNaTurmaDTO> alunos) { }
