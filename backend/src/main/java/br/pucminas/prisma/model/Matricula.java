package br.pucminas.prisma.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import br.pucminas.prisma.model.enums.PrioridadeMatricula;
import br.pucminas.prisma.model.enums.StatusMatricula;

/**
 * Inscrição de um aluno em uma disciplina de um semestre.
 */
@Document(collection = "matriculas")
public class Matricula {

    @Id
    private String id;
    /** Aluno que se matriculou */
    private String alunoId;
    /** Disciplina escolhida */
    private String disciplinaId;
    /** Currículo (semestre) da matrícula */
    private String curriculoId;
    /** 1ª opção ou alternativa */
    private PrioridadeMatricula prioridade;
    /** Ordem de escolha (define qual alternativa é usada primeiro) */
    private int ordem;
    /** Situação da matrícula */
    private StatusMatricula status;
    /** Data e hora da inscrição */
    private LocalDateTime dataInscricao;

    public Matricula() { }

    public boolean isPrimeiraOpcao() { return prioridade == PrioridadeMatricula.PRIMEIRA_OPCAO; }

    /** Matrícula ainda válida (não cancelada) dentro do período. */
    public boolean isVigente() {
        return status == StatusMatricula.INSCRITA || status == StatusMatricula.RESERVA || status == StatusMatricula.EFETIVADA;
    }

    /** Cancelamento feito pelo próprio aluno. */
    public void cancelar() { this.status = StatusMatricula.CANCELADA; }

    /** Confirmação no encerramento do período. */
    public void efetivar() { this.status = StatusMatricula.EFETIVADA; }

    // ===== getters e setters =====
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getAlunoId() { return alunoId; }
    public void setAlunoId(String alunoId) { this.alunoId = alunoId; }
    public String getDisciplinaId() { return disciplinaId; }
    public void setDisciplinaId(String disciplinaId) { this.disciplinaId = disciplinaId; }
    public String getCurriculoId() { return curriculoId; }
    public void setCurriculoId(String curriculoId) { this.curriculoId = curriculoId; }
    public PrioridadeMatricula getPrioridade() { return prioridade; }
    public void setPrioridade(PrioridadeMatricula prioridade) { this.prioridade = prioridade; }
    public int getOrdem() { return ordem; }
    public void setOrdem(int ordem) { this.ordem = ordem; }
    public StatusMatricula getStatus() { return status; }
    public void setStatus(StatusMatricula status) { this.status = status; }
    public LocalDateTime getDataInscricao() { return dataInscricao; }
    public void setDataInscricao(LocalDateTime dataInscricao) { this.dataInscricao = dataInscricao; }
}
