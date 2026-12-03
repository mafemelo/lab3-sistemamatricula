package br.pucminas.prisma.dto;

/** Cadastro/edição de professor pela secretaria. Na edição, senha vazia mantém a senha atual. */
public record ProfessorForm(String nome, String login, String senha, String areaArtistica, String email) { }
