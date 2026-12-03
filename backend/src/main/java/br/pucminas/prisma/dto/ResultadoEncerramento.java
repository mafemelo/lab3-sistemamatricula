package br.pucminas.prisma.dto;

import java.util.List;

/** Resumo do encerramento do período de matrículas. */
public record ResultadoEncerramento(String semestre, List<String> disciplinasAtivas, List<String> disciplinasCanceladas,
                                    int alternativasPromovidas, int cobrancasEnviadas) { }
