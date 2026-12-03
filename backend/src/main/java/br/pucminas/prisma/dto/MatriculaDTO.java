package br.pucminas.prisma.dto;

import br.pucminas.prisma.model.enums.PrioridadeMatricula;
import br.pucminas.prisma.model.enums.StatusMatricula;

import java.time.LocalDateTime;

/** Matrícula do aluno com os dados da disciplina. */
public record MatriculaDTO(String id, PrioridadeMatricula prioridade, int ordem, StatusMatricula status,
                           LocalDateTime dataInscricao, DisciplinaDTO disciplina) { }
