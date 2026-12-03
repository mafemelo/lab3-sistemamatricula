package br.pucminas.prisma.dto;

import java.util.List;

/** Geração do currículo do semestre pela secretaria. */
public record CurriculoRequest(String semestre, List<String> disciplinaIds) { }
