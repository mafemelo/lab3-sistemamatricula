package br.pucminas.prisma.service;

import br.pucminas.prisma.dto.*;
import br.pucminas.prisma.model.*;
import br.pucminas.prisma.model.enums.*;
import org.springframework.stereotype.Service;

import java.util.List;

/** Cadastro de alunos e professores (stub — Projeto Estrutural) */
@Service
public class UsuarioService {

    /** Lista alunos */
    public List<UsuarioDTO> listarAlunos() {
        throw new UnsupportedOperationException("TODO: implementar");
    }

    /** Cadastra aluno com senha BCrypt */
    public UsuarioDTO salvarAluno(AlunoForm form) {
        throw new UnsupportedOperationException("TODO: implementar");
    }

    /** Atualiza aluno */
    public UsuarioDTO atualizarAluno(String id, AlunoForm form) {
        throw new UnsupportedOperationException("TODO: implementar");
    }

    /** Exclui aluno */
    public void excluirAluno(String id) {
        throw new UnsupportedOperationException("TODO: implementar");
    }

    /** Lista professores */
    public List<UsuarioDTO> listarProfessores() {
        throw new UnsupportedOperationException("TODO: implementar");
    }

    /** Cadastra professor */
    public UsuarioDTO salvarProfessor(ProfessorForm form) {
        throw new UnsupportedOperationException("TODO: implementar");
    }

    /** Atualiza professor */
    public UsuarioDTO atualizarProfessor(String id, ProfessorForm form) {
        throw new UnsupportedOperationException("TODO: implementar");
    }

    /** Exclui professor */
    public void excluirProfessor(String id) {
        throw new UnsupportedOperationException("TODO: implementar");
    }

    /** Verifica se o login é único */
    public boolean loginDisponivel(String login) {
        throw new UnsupportedOperationException("TODO: implementar");
    }
}
