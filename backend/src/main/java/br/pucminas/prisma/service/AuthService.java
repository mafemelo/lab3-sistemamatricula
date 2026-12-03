package br.pucminas.prisma.service;

import br.pucminas.prisma.dto.LoginRequest;
import br.pucminas.prisma.dto.LoginResponse;
import br.pucminas.prisma.dto.UsuarioDTO;
import br.pucminas.prisma.exception.RecursoNaoEncontradoException;
import br.pucminas.prisma.exception.RegraNegocioException;
import br.pucminas.prisma.model.Usuario;
import br.pucminas.prisma.repository.AlunoRepository;
import br.pucminas.prisma.repository.ProfessorRepository;
import br.pucminas.prisma.repository.SecretariaRepository;
import br.pucminas.prisma.security.TokenService;
import br.pucminas.prisma.security.UsuarioAutenticado;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** Login de todos os usuários (alunos, professores e secretaria), com validação de senha. */
@Service
public class AuthService {

    private final AlunoRepository alunos;
    private final ProfessorRepository professores;
    private final SecretariaRepository secretaria;
    private final PasswordEncoder encoder;
    private final TokenService tokenService;

    public AuthService(AlunoRepository alunos, ProfessorRepository professores, SecretariaRepository secretaria,
                       PasswordEncoder encoder, TokenService tokenService) {
        this.alunos = alunos;
        this.professores = professores;
        this.secretaria = secretaria;
        this.encoder = encoder;
        this.tokenService = tokenService;
    }

    /** Procura o login nas três coleções de usuários, valida a senha e gera o token. */
    public LoginResponse login(LoginRequest request) {
        if (request == null || vazio(request.login()) || vazio(request.senha())) {
            throw new RegraNegocioException("Informe usuário e senha.");
        }
        String login = request.login().trim().toLowerCase();
        Usuario usuario = buscarPorLogin(login)
                .filter(u -> u.validarSenha(request.senha(), encoder))
                .orElseThrow(() -> new RegraNegocioException("Usuário ou senha inválidos."));
        return new LoginResponse(tokenService.gerarToken(usuario), usuario.getId(), usuario.getNome(),
                usuario.getLogin(), usuario.getPerfil());
    }

    /** Dados do usuário logado (usado ao recarregar a página). */
    public UsuarioDTO me(UsuarioAutenticado autenticado) {
        Optional<? extends Usuario> u = switch (autenticado.perfil()) {
            case ALUNO -> alunos.findById(autenticado.id());
            case PROFESSOR -> professores.findById(autenticado.id());
            case SECRETARIA -> secretaria.findById(autenticado.id());
        };
        return u.map(UsuarioDTO::de).orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
    }

    public Optional<Usuario> buscarPorLogin(String login) {
        Optional<Usuario> u = alunos.findByLogin(login).map(a -> (Usuario) a);
        if (u.isEmpty()) u = professores.findByLogin(login).map(p -> (Usuario) p);
        if (u.isEmpty()) u = secretaria.findByLogin(login).map(s -> (Usuario) s);
        return u;
    }

    private static boolean vazio(String s) { return s == null || s.isBlank(); }
}
