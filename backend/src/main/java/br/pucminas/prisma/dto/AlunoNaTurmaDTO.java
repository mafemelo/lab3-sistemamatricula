package br.pucminas.prisma.dto;

import br.pucminas.prisma.model.enums.PrioridadeMatricula;
import br.pucminas.prisma.model.enums.StatusMatricula;

/** Linha da lista de alunos que o professor vê em cada disciplina. */
public record AlunoNaTurmaDTO(String alunoId, String nome, String matricula, String email, String cursoNome,
                              PrioridadeMatricula prioridade, StatusMatricula status) { }
