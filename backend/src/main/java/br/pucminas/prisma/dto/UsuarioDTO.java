package br.pucminas.prisma.dto;

import br.pucminas.prisma.model.Aluno;
import br.pucminas.prisma.model.Professor;
import br.pucminas.prisma.model.Usuario;
import br.pucminas.prisma.model.enums.Perfil;

/** Usuário sem a senha, para devolver ao front-end. */
public record UsuarioDTO(String id, String nome, String login, Perfil perfil,
                         String matricula, String email, String cursoId, String areaArtistica) {

    public static UsuarioDTO de(Usuario u) {
        if (u instanceof Aluno a) {
            return new UsuarioDTO(a.getId(), a.getNome(), a.getLogin(), a.getPerfil(), a.getMatricula(), a.getEmail(), a.getCursoId(), null);
        }
        if (u instanceof Professor p) {
            return new UsuarioDTO(p.getId(), p.getNome(), p.getLogin(), p.getPerfil(), null, p.getEmail(), null, p.getAreaArtistica());
        }
        return new UsuarioDTO(u.getId(), u.getNome(), u.getLogin(), u.getPerfil(), null, null, null, null);
    }
}
