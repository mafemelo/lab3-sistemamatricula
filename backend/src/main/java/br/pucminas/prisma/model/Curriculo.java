package br.pucminas.prisma.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import br.pucminas.prisma.model.enums.StatusCurriculo;

/**
 * Currículo gerado pela secretaria para um semestre: define as disciplinas ofertadas
 * e controla o período de matrículas.
 */
@Document(collection = "curriculos")
public class Curriculo {

    @Id
    private String id;
    /** Semestre letivo (ex.: 2027/1) */
    private String semestre;
    /** Disciplinas ofertadas no semestre */
    private List<String> disciplinaIds = new ArrayList<>();
    /** Situação do currículo */
    private StatusCurriculo status = StatusCurriculo.PLANEJADO;
    /** Período de matrículas */
    private PeriodoMatricula periodo = new PeriodoMatricula();
    /** Quando a secretaria gerou o currículo */
    private LocalDateTime dataGeracao;

    public Curriculo() { }

    /** Indica se os alunos podem se matricular ou cancelar matrículas agora. */
    public boolean isPeriodoAberto() {
        return status == StatusCurriculo.MATRICULAS_ABERTAS && periodo != null && periodo.isAberto();
    }

    /** Verifica se a disciplina faz parte do currículo. */
    public boolean ofereceDisciplina(String disciplinaId) {
        return disciplinaIds.contains(disciplinaId);
    }

    // ===== getters e setters =====
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }
    public List<String> getDisciplinaIds() { return disciplinaIds; }
    public void setDisciplinaIds(List<String> disciplinaIds) { this.disciplinaIds = disciplinaIds; }
    public StatusCurriculo getStatus() { return status; }
    public void setStatus(StatusCurriculo status) { this.status = status; }
    public PeriodoMatricula getPeriodo() { return periodo; }
    public void setPeriodo(PeriodoMatricula periodo) { this.periodo = periodo; }
    public LocalDateTime getDataGeracao() { return dataGeracao; }
    public void setDataGeracao(LocalDateTime dataGeracao) { this.dataGeracao = dataGeracao; }
}
