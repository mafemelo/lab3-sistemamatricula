package br.pucminas.prisma.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import br.pucminas.prisma.model.enums.StatusCobranca;

/**
 * Cobrança registrada pelo Sistema de Cobranças após a notificação do Sistema de Matrículas.
 */
@Document(collection = "cobrancas")
public class Cobranca {

    @Id
    private String id;
    /** Aluno cobrado */
    private String alunoId;
    /** Semestre da cobrança */
    private String curriculoId;
    /** Semestre letivo (ex.: 2027/1) */
    private String semestre;
    /** Disciplinas cobradas */
    private List<ItemCobranca> itens = new ArrayList<>();
    /** Soma dos itens */
    private double valorTotal;
    /** Situação */
    private StatusCobranca status = StatusCobranca.ABERTA;
    /** Quando o Sistema de Cobranças foi notificado pela última vez */
    private LocalDateTime ultimaNotificacao;

    public Cobranca() { }

    /** Recalcula o total a partir dos itens. */
    public void calcularTotal() {
        this.valorTotal = itens.stream().mapToDouble(ItemCobranca::getValor).sum();
    }

    // ===== getters e setters =====
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getAlunoId() { return alunoId; }
    public void setAlunoId(String alunoId) { this.alunoId = alunoId; }
    public String getCurriculoId() { return curriculoId; }
    public void setCurriculoId(String curriculoId) { this.curriculoId = curriculoId; }
    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }
    public List<ItemCobranca> getItens() { return itens; }
    public void setItens(List<ItemCobranca> itens) { this.itens = itens; }
    public double getValorTotal() { return valorTotal; }
    public void setValorTotal(double valorTotal) { this.valorTotal = valorTotal; }
    public StatusCobranca getStatus() { return status; }
    public void setStatus(StatusCobranca status) { this.status = status; }
    public LocalDateTime getUltimaNotificacao() { return ultimaNotificacao; }
    public void setUltimaNotificacao(LocalDateTime ultimaNotificacao) { this.ultimaNotificacao = ultimaNotificacao; }
}
