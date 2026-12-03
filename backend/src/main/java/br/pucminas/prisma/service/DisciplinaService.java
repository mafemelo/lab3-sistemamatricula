package br.pucminas.prisma.service;

import br.pucminas.prisma.dto.*;
import br.pucminas.prisma.model.*;
import br.pucminas.prisma.model.enums.*;
import org.springframework.stereotype.Service;

import java.util.List;

/** Regras de disciplinas (stub — Projeto Estrutural) */
@Service
public class DisciplinaService {

    /** Lista as disciplinas */
    public List<DisciplinaDTO> listar() {
        throw new UnsupportedOperationException("TODO: implementar");
    }

    /** Busca uma disciplina */
    public Disciplina buscar(String id) {
        throw new UnsupportedOperationException("TODO: implementar");
    }

    /** Cadastra uma disciplina */
    public Disciplina salvar(Disciplina disciplina) {
        throw new UnsupportedOperationException("TODO: implementar");
    }

    /** Atualiza uma disciplina */
    public Disciplina atualizar(String id, Disciplina dados) {
        throw new UnsupportedOperationException("TODO: implementar");
    }

    /** Exclui uma disciplina sem matrículas */
    public void excluir(String id) {
        throw new UnsupportedOperationException("TODO: implementar");
    }

    /** Monta o DTO com curso e professor */
    public DisciplinaDTO paraDTO(Disciplina d) {
        throw new UnsupportedOperationException("TODO: implementar");
    }
}
