package br.pucminas.prisma.model;

import org.springframework.data.annotation.Id;
import br.pucminas.prisma.model.enums.Perfil;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Superclasse de todos os usuários do sistema (Aluno, Professor e Secretaria).
 * Todos têm login e senha, usados na validação do login.
 */
public abstract class Usuario {

    /** Identificador no MongoDB */
    @Id
    private String id;
    /** Nome completo */
    private String nome;
    /** Usuário de acesso (único no sistema) */
    private String login;
    /** Senha criptografada com BCrypt */
    private String senha;

    /** Perfil de acesso do usuário (definido por cada subclasse). */
    public abstract Perfil getPerfil();

    /** Valida a senha digitada no login comparando com o hash BCrypt armazenado. */
    public boolean validarSenha(String senhaDigitada, PasswordEncoder encoder) {
        return senhaDigitada != null && encoder.matches(senhaDigitada, this.senha);
    }

    // ===== getters e setters =====
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
}
