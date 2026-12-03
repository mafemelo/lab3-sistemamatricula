package br.pucminas.prisma.dto;

/** Cadastro/edição de aluno pela secretaria. Na edição, senha vazia mantém a senha atual. */
public record AlunoForm(String nome, String login, String senha, String matricula, String email, String cursoId) { }
