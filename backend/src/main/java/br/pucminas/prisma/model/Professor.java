package br.pucminas.prisma.model;

import org.springframework.data.mongodb.core.mapping.Document;
import br.pucminas.prisma.model.enums.Perfil;

/**
 * Professor da Prisma. Consulta os alunos matriculados em cada disciplina que leciona.
 */
@Document(collection = "professores")
public class Professor extends Usuario {

    /** Área artística de atuação (ex.: Música) */
    private String areaArtistica;
    /** E-mail de contato */
    private String email;

    public Professor() { }

    @Override
    public Perfil getPerfil() { return Perfil.PROFESSOR; }

    // ===== getters e setters =====
    public String getAreaArtistica() { return areaArtistica; }
    public void setAreaArtistica(String areaArtistica) { this.areaArtistica = areaArtistica; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
