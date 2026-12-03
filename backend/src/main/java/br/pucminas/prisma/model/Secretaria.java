package br.pucminas.prisma.model;

import org.springframework.data.mongodb.core.mapping.Document;
import br.pucminas.prisma.model.enums.Perfil;

/**
 * Usuário da secretaria acadêmica. Gera o currículo e mantém cursos, disciplinas, professores e alunos.
 */
@Document(collection = "secretaria")
public class Secretaria extends Usuario {

    /** Setor da secretaria acadêmica */
    private String setor;

    public Secretaria() { }

    @Override
    public Perfil getPerfil() { return Perfil.SECRETARIA; }

    // ===== getters e setters =====
    public String getSetor() { return setor; }
    public void setSetor(String setor) { this.setor = setor; }
}
