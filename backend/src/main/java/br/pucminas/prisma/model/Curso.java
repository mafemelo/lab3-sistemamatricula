package br.pucminas.prisma.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Curso da universidade. Tem nome, número de créditos e é constituído por diversas disciplinas
 * (cada Disciplina guarda o cursoId).
 */
@Document(collection = "cursos")
public class Curso {

    @Id
    private String id;
    /** Nome do curso */
    private String nome;
    /** Número total de créditos do curso */
    private int creditos;
    /** Descrição curta */
    private String descricao;
    /** Cor do curso na interface (hex) */
    private String cor;

    public Curso() { }

    // ===== getters e setters =====
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public int getCreditos() { return creditos; }
    public void setCreditos(int creditos) { this.creditos = creditos; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getCor() { return cor; }
    public void setCor(String cor) { this.cor = cor; }
}
