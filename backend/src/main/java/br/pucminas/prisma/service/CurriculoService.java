package br.pucminas.prisma.service;

import br.pucminas.prisma.dto.*;
import br.pucminas.prisma.model.*;
import br.pucminas.prisma.model.enums.*;
import org.springframework.stereotype.Service;

import java.util.List;

/** Currículo do semestre e período de matrículas (stub — Projeto Estrutural) */
@Service
public class CurriculoService {

    /** Gera o currículo do semestre */
    public Curriculo gerarCurriculo(CurriculoRequest request) {
        throw new UnsupportedOperationException("TODO: implementar");
    }

    /** Currículo mais recente */
    public Curriculo atual() {
        throw new UnsupportedOperationException("TODO: implementar");
    }

    /** Currículo atual com as disciplinas */
    public CurriculoDTO atualDTO() {
        throw new UnsupportedOperationException("TODO: implementar");
    }

    /** Abre o período de matrículas */
    public Curriculo abrirPeriodo(String id) {
        throw new UnsupportedOperationException("TODO: implementar");
    }

    /** Encerra o período: ativa ou cancela disciplinas e promove alternativas */
    public ResultadoEncerramento encerrarPeriodo(String id) {
        throw new UnsupportedOperationException("TODO: implementar");
    }
}
