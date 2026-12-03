package br.pucminas.prisma.service;

import br.pucminas.prisma.dto.*;
import br.pucminas.prisma.model.*;
import br.pucminas.prisma.model.enums.*;
import org.springframework.stereotype.Service;

import java.util.List;

/** Consulta das cobranças (stub — Projeto Estrutural) */
@Service
public class CobrancaService {

    /** Cobrança do aluno no semestre atual */
    public Cobranca doAluno(String alunoId) {
        throw new UnsupportedOperationException("TODO: implementar");
    }

    /** Cobranças do semestre */
    public List<CobrancaDTO> doSemestreAtual() {
        throw new UnsupportedOperationException("TODO: implementar");
    }

    /** Notifica o Sistema de Cobranças */
    public void notificar(String alunoId, Curriculo curriculo, boolean valorFinal) {
        throw new UnsupportedOperationException("TODO: implementar");
    }
}
