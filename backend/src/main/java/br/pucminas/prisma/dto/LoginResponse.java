package br.pucminas.prisma.dto;

import br.pucminas.prisma.model.enums.Perfil;

/** Resposta do login: token de acesso e dados básicos do usuário. */
public record LoginResponse(String token, String id, String nome, String login, Perfil perfil) { }
