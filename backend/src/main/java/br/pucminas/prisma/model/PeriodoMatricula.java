package br.pucminas.prisma.model;

/**
 * Período durante o qual os alunos podem se matricular e cancelar matrículas.
 * Fica embutido no documento do Currículo.
 */
public class PeriodoMatricula {

    /** Abertura do período */
    private java.time.LocalDateTime dataInicio;
    /** Encerramento do período */
    private java.time.LocalDateTime dataFim;
    /** Indica se o período está em andamento */
    private boolean aberto;

    public PeriodoMatricula() { }

    /** Abre o período de matrículas agora. */
    public void abrir() {
        this.dataInicio = java.time.LocalDateTime.now();
        this.dataFim = null;
        this.aberto = true;
    }

    /** Encerra o período de matrículas agora. */
    public void encerrar() {
        this.dataFim = java.time.LocalDateTime.now();
        this.aberto = false;
    }

    // ===== getters e setters =====
    public java.time.LocalDateTime getDataInicio() { return dataInicio; }
    public void setDataInicio(java.time.LocalDateTime dataInicio) { this.dataInicio = dataInicio; }
    public java.time.LocalDateTime getDataFim() { return dataFim; }
    public void setDataFim(java.time.LocalDateTime dataFim) { this.dataFim = dataFim; }
    public boolean isAberto() { return aberto; }
    public void setAberto(boolean aberto) { this.aberto = aberto; }
}
