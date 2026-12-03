package br.pucminas.prisma.model;

/**
 * Linha da cobrança: uma disciplina e seu valor.
 */
public class ItemCobranca {

    private String disciplinaId;
    private String disciplinaNome;
    private double valor;

    public ItemCobranca() { }

    public ItemCobranca(String disciplinaId, String disciplinaNome, double valor) {
        this.disciplinaId = disciplinaId;
        this.disciplinaNome = disciplinaNome;
        this.valor = valor;
    }

    // ===== getters e setters =====
    public String getDisciplinaId() { return disciplinaId; }
    public void setDisciplinaId(String disciplinaId) { this.disciplinaId = disciplinaId; }
    public String getDisciplinaNome() { return disciplinaNome; }
    public void setDisciplinaNome(String disciplinaNome) { this.disciplinaNome = disciplinaNome; }
    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }
}
