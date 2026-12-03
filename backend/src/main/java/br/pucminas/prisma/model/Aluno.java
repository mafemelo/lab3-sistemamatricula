package br.pucminas.prisma.model;

import org.springframework.data.mongodb.core.mapping.Document;
import br.pucminas.prisma.model.enums.Perfil;

/**
 * Aluno da Prisma. Pode se matricular em até 4 disciplinas de 1ª opção e 2 alternativas.
 */
@Document(collection = "alunos")
public class Aluno extends Usuario {

    /** Número de matrícula do aluno (ex.: 2027001) */
    private String matricula;
    /** E-mail de contato */
    private String email;
    /** Curso em que o aluno está matriculado */
    private String cursoId;

    public Aluno() { }

    /** Limite de disciplinas de 1ª opção por semestre. */
    public static final int MAX_PRIMEIRA_OPCAO = 4;
    /** Limite de disciplinas alternativas por semestre. */
    public static final int MAX_ALTERNATIVAS = 2;

    @Override
    public Perfil getPerfil() { return Perfil.ALUNO; }

    // ===== getters e setters =====
    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCursoId() { return cursoId; }
    public void setCursoId(String cursoId) { this.cursoId = cursoId; }
}
