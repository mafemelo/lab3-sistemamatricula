package br.pucminas.prisma.service;

import br.pucminas.prisma.dto.AlunoForm;
import br.pucminas.prisma.dto.ProfessorForm;
import br.pucminas.prisma.dto.UsuarioDTO;
import br.pucminas.prisma.exception.RecursoNaoEncontradoException;
import br.pucminas.prisma.exception.RegraNegocioException;
import br.pucminas.prisma.model.Aluno;
import br.pucminas.prisma.model.Professor;
import br.pucminas.prisma.repository.AlunoRepository;
import br.pucminas.prisma.repository.CursoRepository;
import br.pucminas.prisma.repository.DisciplinaRepository;
import br.pucminas.prisma.repository.MatriculaRepository;
import br.pucminas.prisma.repository.ProfessorRepository;
import br.pucminas.prisma.repository.SecretariaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/** Cadastro de alunos e professores pela secretaria. Senhas sempre salvas com BCrypt. */
@Service
public class UsuarioService {

    private final AlunoRepository alunos;
    private final ProfessorRepository professores;
    private final SecretariaRepository secretaria;
    private final CursoRepository cursos;
    private final DisciplinaRepository disciplinas;
    private final MatriculaRepository matriculas;
    private final PasswordEncoder encoder;

    public UsuarioService(AlunoRepository alunos, ProfessorRepository professores, SecretariaRepository secretaria,
                          CursoRepository cursos, DisciplinaRepository disciplinas, MatriculaRepository matriculas,
                          PasswordEncoder encoder) {
        this.alunos = alunos;
        this.professores = professores;
        this.secretaria = secretaria;
        this.cursos = cursos;
        this.disciplinas = disciplinas;
        this.matriculas = matriculas;
        this.encoder = encoder;
    }

    // ===================== Alunos =====================

    public List<UsuarioDTO> listarAlunos() {
        return alunos.findAll(Sort.by("nome")).stream().map(UsuarioDTO::de).toList();
    }

    public UsuarioDTO salvarAluno(AlunoForm f) {
        validarComum(f.nome(), f.login(), f.senha(), true);
        validarAluno(f);
        String login = normalizar(f.login());
        if (!loginDisponivel(login)) throw new RegraNegocioException("Este usuário (login) já está em uso.");
        Aluno a = new Aluno();
        preencherAluno(a, f);
        a.setLogin(login);
        a.setSenha(encoder.encode(f.senha()));
        return UsuarioDTO.de(alunos.save(a));
    }

    public UsuarioDTO atualizarAluno(String id, AlunoForm f) {
        Aluno a = alunos.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado."));
        validarComum(f.nome(), f.login(), f.senha(), false);
        validarAluno(f);
        String login = normalizar(f.login());
        if (!login.equals(a.getLogin()) && !loginDisponivel(login)) throw new RegraNegocioException("Este usuário (login) já está em uso.");
        preencherAluno(a, f);
        a.setLogin(login);
        if (f.senha() != null && !f.senha().isBlank()) a.setSenha(encoder.encode(f.senha()));
        return UsuarioDTO.de(alunos.save(a));
    }

    public void excluirAluno(String id) {
        if (!alunos.existsById(id)) throw new RecursoNaoEncontradoException("Aluno não encontrado.");
        if (matriculas.existsByAlunoId(id)) throw new RegraNegocioException("O aluno possui matrículas e não pode ser excluído.");
        alunos.deleteById(id);
    }

    // ===================== Professores =====================

    public List<UsuarioDTO> listarProfessores() {
        return professores.findAll(Sort.by("nome")).stream().map(UsuarioDTO::de).toList();
    }

    public UsuarioDTO salvarProfessor(ProfessorForm f) {
        validarComum(f.nome(), f.login(), f.senha(), true);
        String login = normalizar(f.login());
        if (!loginDisponivel(login)) throw new RegraNegocioException("Este usuário (login) já está em uso.");
        Professor p = new Professor();
        p.setNome(f.nome().trim());
        p.setLogin(login);
        p.setSenha(encoder.encode(f.senha()));
        p.setAreaArtistica(f.areaArtistica());
        p.setEmail(f.email());
        return UsuarioDTO.de(professores.save(p));
    }

    public UsuarioDTO atualizarProfessor(String id, ProfessorForm f) {
        Professor p = professores.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Professor não encontrado."));
        validarComum(f.nome(), f.login(), f.senha(), false);
        String login = normalizar(f.login());
        if (!login.equals(p.getLogin()) && !loginDisponivel(login)) throw new RegraNegocioException("Este usuário (login) já está em uso.");
        p.setNome(f.nome().trim());
        p.setLogin(login);
        p.setAreaArtistica(f.areaArtistica());
        p.setEmail(f.email());
        if (f.senha() != null && !f.senha().isBlank()) p.setSenha(encoder.encode(f.senha()));
        return UsuarioDTO.de(professores.save(p));
    }

    public void excluirProfessor(String id) {
        if (!professores.existsById(id)) throw new RecursoNaoEncontradoException("Professor não encontrado.");
        if (!disciplinas.findByProfessorId(id).isEmpty()) throw new RegraNegocioException("O professor leciona disciplinas. Troque o professor delas antes de excluir.");
        professores.deleteById(id);
    }

    /** O login precisa ser único entre alunos, professores e secretaria. */
    public boolean loginDisponivel(String login) {
        String l = normalizar(login);
        return !alunos.existsByLogin(l) && !professores.existsByLogin(l) && !secretaria.existsByLogin(l);
    }

    // ===================== auxiliares =====================

    private void preencherAluno(Aluno a, AlunoForm f) {
        a.setNome(f.nome().trim());
        a.setMatricula(f.matricula().trim());
        a.setEmail(f.email());
        a.setCursoId(f.cursoId());
    }

    private void validarAluno(AlunoForm f) {
        if (f.matricula() == null || f.matricula().isBlank()) throw new RegraNegocioException("Informe o número de matrícula do aluno.");
        if (f.cursoId() == null || !cursos.existsById(f.cursoId())) throw new RegraNegocioException("Selecione o curso do aluno.");
    }

    private void validarComum(String nome, String login, String senha, boolean senhaObrigatoria) {
        if (nome == null || nome.isBlank()) throw new RegraNegocioException("Informe o nome.");
        if (login == null || login.isBlank()) throw new RegraNegocioException("Informe o usuário (login).");
        if (senhaObrigatoria && (senha == null || senha.length() < 6)) throw new RegraNegocioException("A senha deve ter pelo menos 6 caracteres.");
        if (!senhaObrigatoria && senha != null && !senha.isBlank() && senha.length() < 6) throw new RegraNegocioException("A senha deve ter pelo menos 6 caracteres.");
    }

    private static String normalizar(String login) {
        return login == null ? "" : login.trim().toLowerCase();
    }
}
