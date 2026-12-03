package br.pucminas.prisma.security;

import br.pucminas.prisma.model.enums.Perfil;

/** Usuário identificado pelo token, disponível nos controllers via @AuthenticationPrincipal. */
public record UsuarioAutenticado(String id, Perfil perfil) { }
