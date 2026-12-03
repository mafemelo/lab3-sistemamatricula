package br.pucminas.prisma.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import br.pucminas.prisma.model.enums.StatusDisciplina;

/**
 * Disciplina ofertada pela universidade.
 * Regras: no máximo 60 alunos (ao atingir, as matrículas são encerradas) e no mínimo 3 alunos
 * no fim do período de matrículas para ficar ativa; caso contrário, é cancelada.
 */
@Document(collection = "disciplinas")
public class Disciplina {

    @Id
    private String id;
    /** Código da disciplina (ex.: MUS101) */
    private String codigo;
    /** Nome da disciplina */
    private String nome;
    /** Ementa resumida */
    private String descricao;
    /** Créditos da disciplina */
    private int creditos;
    /** Valor cobrado do aluno no semestre (R$) */
    private double valor;
    /** Curso ao qual pertence */
    private String cursoId;
    /** Professor responsável */
    private String professorId;
    /** Quantidade de alunos inscritos como 1ª opção */
    private int alunosInscritos = 0;
    /** Situação no semestre */
    private StatusDisciplina status = StatusDisciplina.ABERTA;

    public Disciplina() { }

    /** Número máximo de alunos inscritos em uma disciplina. */
    public static final int MAX_ALUNOS = 60;
    /** Número mínimo de alunos para a disciplina ocorrer no semestre seguinte. */
    public static final int MIN_ALUNOS = 3;

    /** Indica se ainda há vaga e se a disciplina aceita matrículas. */
    public boolean temVaga() {
        return status == StatusDisciplina.ABERTA && alunosInscritos < MAX_ALUNOS;
    }

    /** Indica se a disciplina atingiu o mínimo de alunos para ocorrer. */
    public boolean atingiuMinimo() {
        return alunosInscritos >= MIN_ALUNOS;
    }

    /** Ao fim do período: fica ATIVA com 3 ou mais alunos, ou CANCELADA com menos de 3. */
    public void encerrarPeriodo() {
        this.status = atingiuMinimo() ? StatusDisciplina.ATIVA : StatusDisciplina.CANCELADA;
    }

    // ===== getters e setters =====
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public int getCreditos() { return creditos; }
    public void setCreditos(int creditos) { this.creditos = creditos; }
    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }
    public String getCursoId() { return cursoId; }
    public void setCursoId(String cursoId) { this.cursoId = cursoId; }
    public String getProfessorId() { return professorId; }
    public void setProfessorId(String professorId) { this.professorId = professorId; }
    public int getAlunosInscritos() { return alunosInscritos; }
    public void setAlunosInscritos(int alunosInscritos) { this.alunosInscritos = alunosInscritos; }
    public StatusDisciplina getStatus() { return status; }
    public void setStatus(StatusDisciplina status) { this.status = status; }
}
