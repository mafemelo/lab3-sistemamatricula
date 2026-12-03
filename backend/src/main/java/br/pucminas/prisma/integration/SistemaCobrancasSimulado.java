package br.pucminas.prisma.integration;

import br.pucminas.prisma.model.Aluno;
import br.pucminas.prisma.model.Cobranca;
import br.pucminas.prisma.model.Curriculo;
import br.pucminas.prisma.model.Disciplina;
import br.pucminas.prisma.model.ItemCobranca;
import br.pucminas.prisma.model.enums.StatusCobranca;
import br.pucminas.prisma.repository.CobrancaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Implementação simulada do Sistema de Cobranças.
 * Em produção, este componente chamaria a API do sistema financeiro da universidade;
 * no protótipo, registra a cobrança na coleção "cobrancas" e no log.
 */
@Component
public class SistemaCobrancasSimulado implements SistemaCobrancas {

    private static final Logger log = LoggerFactory.getLogger(SistemaCobrancasSimulado.class);
    private final CobrancaRepository cobrancas;

    public SistemaCobrancasSimulado(CobrancaRepository cobrancas) {
        this.cobrancas = cobrancas;
    }

    @Override
    public Cobranca notificarInscricao(Aluno aluno, Curriculo curriculo, List<Disciplina> disciplinas, boolean valorFinal) {
        Cobranca cobranca = cobrancas.findByAlunoIdAndCurriculoId(aluno.getId(), curriculo.getId()).orElseGet(Cobranca::new);
        cobranca.setAlunoId(aluno.getId());
        cobranca.setCurriculoId(curriculo.getId());
        cobranca.setSemestre(curriculo.getSemestre());
        cobranca.setItens(disciplinas.stream()
                .map(d -> new ItemCobranca(d.getId(), d.getCodigo() + " · " + d.getNome(), d.getValor()))
                .toList());
        cobranca.calcularTotal();
        cobranca.setStatus(valorFinal ? StatusCobranca.FECHADA : StatusCobranca.ABERTA);
        cobranca.setUltimaNotificacao(LocalDateTime.now());
        Cobranca salva = cobrancas.save(cobranca);
        log.info("[Sistema de Cobranças] Notificação recebida — aluno {} ({}), semestre {}, {} disciplina(s), total R$ {}",
                aluno.getNome(), aluno.getMatricula(), curriculo.getSemestre(), disciplinas.size(),
                String.format("%.2f", salva.getValorTotal()));
        return salva;
    }
}
