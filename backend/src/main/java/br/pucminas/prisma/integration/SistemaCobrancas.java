package br.pucminas.prisma.integration;

import br.pucminas.prisma.model.Aluno;
import br.pucminas.prisma.model.Cobranca;
import br.pucminas.prisma.model.Curriculo;
import br.pucminas.prisma.model.Disciplina;

import java.util.List;

/**
 * Contrato com o Sistema de Cobranças (sistema externo).
 * O Sistema de Matrículas notifica a cobrança sempre que a inscrição do aluno no semestre muda,
 * para que o aluno seja cobrado pelas disciplinas daquele semestre.
 */
public interface SistemaCobrancas {

    /** Notifica as disciplinas cobráveis do aluno no semestre. */
    Cobranca notificarInscricao(Aluno aluno, Curriculo curriculo, List<Disciplina> disciplinas, boolean valorFinal);
}
