package br.pucminas.prisma.dto;

import br.pucminas.prisma.model.PeriodoMatricula;
import br.pucminas.prisma.model.enums.StatusCurriculo;

import java.time.LocalDateTime;
import java.util.List;

/** Currículo do semestre com as disciplinas ofertadas. */
public record CurriculoDTO(String id, String semestre, StatusCurriculo status, PeriodoMatricula periodo,
                           LocalDateTime dataGeracao, boolean periodoAberto, List<DisciplinaDTO> disciplinas) { }
