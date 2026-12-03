package br.pucminas.prisma.config;

import br.pucminas.prisma.dto.AlunoForm;
import br.pucminas.prisma.dto.CurriculoRequest;
import br.pucminas.prisma.dto.MatriculaRequest;
import br.pucminas.prisma.dto.ProfessorForm;
import br.pucminas.prisma.dto.UsuarioDTO;
import br.pucminas.prisma.model.Curriculo;
import br.pucminas.prisma.model.Curso;
import br.pucminas.prisma.model.Disciplina;
import br.pucminas.prisma.model.Secretaria;
import br.pucminas.prisma.model.enums.PrioridadeMatricula;
import br.pucminas.prisma.repository.CursoRepository;
import br.pucminas.prisma.repository.SecretariaRepository;
import br.pucminas.prisma.service.CurriculoService;
import br.pucminas.prisma.service.CursoService;
import br.pucminas.prisma.service.DisciplinaService;
import br.pucminas.prisma.service.MatriculaService;
import br.pucminas.prisma.service.UsuarioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Dados de demonstração da Prisma — Universidade de Artes.
 * Só executa se o banco estiver vazio (sem cursos) e app.seed.ativo=true.
 * Todos os usuários de exemplo usam a senha "prisma123".
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final String SENHA = "prisma123";

    private final boolean ativo;
    private final CursoRepository cursoRepository;
    private final SecretariaRepository secretariaRepository;
    private final CursoService cursoService;
    private final DisciplinaService disciplinaService;
    private final UsuarioService usuarioService;
    private final CurriculoService curriculoService;
    private final MatriculaService matriculaService;
    private final PasswordEncoder encoder;

    public DataSeeder(@Value("${app.seed.ativo:true}") boolean ativo, CursoRepository cursoRepository,
                      SecretariaRepository secretariaRepository, CursoService cursoService, DisciplinaService disciplinaService,
                      UsuarioService usuarioService, CurriculoService curriculoService, MatriculaService matriculaService,
                      PasswordEncoder encoder) {
        this.ativo = ativo;
        this.cursoRepository = cursoRepository;
        this.secretariaRepository = secretariaRepository;
        this.cursoService = cursoService;
        this.disciplinaService = disciplinaService;
        this.usuarioService = usuarioService;
        this.curriculoService = curriculoService;
        this.matriculaService = matriculaService;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (!ativo || cursoRepository.count() > 0) return;
        log.info("Banco vazio: criando dados de demonstração da Prisma — Universidade de Artes...");

        // ----- Secretaria -----
        Secretaria sec = new Secretaria();
        sec.setNome("Helena Duarte");
        sec.setLogin("secretaria");
        sec.setSenha(encoder.encode(SENHA));
        sec.setSetor("Secretaria Acadêmica");
        secretariaRepository.save(sec);

        // ----- Cursos -----
        Curso visuais = curso("Artes Visuais", 240, "Desenho, pintura, gravura e arte contemporânea.", "#E4572E");
        Curso musica = curso("Música", 240, "Teoria, harmonia, instrumento e prática de conjunto.", "#2E86AB");
        Curso cenicas = curso("Artes Cênicas", 220, "Interpretação, corpo, voz e dramaturgia.", "#A23B72");
        Curso cinema = curso("Cinema e Audiovisual", 240, "Roteiro, fotografia, direção e montagem.", "#E0A100");
        Curso design = curso("Design", 220, "Tipografia, interação, cor e forma.", "#3BB273");

        // ----- Professores -----
        String pMarina = prof("Marina Lacerda", "prof.marina", "Artes Visuais");
        String pCaio = prof("Caio Bittencourt", "prof.caio", "Música");
        String pLia = prof("Lia Fontana", "prof.lia", "Artes Cênicas");
        String pOtavio = prof("Otávio Brandão", "prof.otavio", "Cinema e Audiovisual");
        String pClara = prof("Clara Nogueira", "prof.clara", "Design");

        // ----- Disciplinas -----
        Map<String, String> d = new HashMap<>();
        d.put("AV101", disc("AV101", "Desenho de Observação", "Linha, proporção, luz e sombra a partir do modelo vivo.", 4, 520, visuais, pMarina));
        d.put("AV102", disc("AV102", "Pintura Contemporânea", "Processos pictóricos e poéticas da pintura atual.", 4, 560, visuais, pMarina));
        d.put("AV103", disc("AV103", "Gravura e Impressão", "Xilogravura, serigrafia e matrizes experimentais.", 2, 380, visuais, pMarina));
        d.put("MUS101", disc("MUS101", "Teoria Musical", "Escalas, intervalos, ritmo e percepção.", 4, 500, musica, pCaio));
        d.put("MUS102", disc("MUS102", "Harmonia e Contraponto", "Encadeamentos, vozes e análise harmônica.", 4, 540, musica, pCaio));
        d.put("MUS103", disc("MUS103", "Prática de Conjunto", "Ensaios e repertório em grupo.", 2, 360, musica, pCaio));
        d.put("CEN101", disc("CEN101", "Interpretação Teatral", "Construção de personagem e jogo de cena.", 4, 520, cenicas, pLia));
        d.put("CEN102", disc("CEN102", "Expressão Corporal", "Consciência corporal, presença e movimento.", 2, 340, cenicas, pLia));
        d.put("CEN103", disc("CEN103", "Dramaturgia", "Escrita para a cena: estrutura, conflito e diálogo.", 4, 500, cenicas, pLia));
        d.put("CIN101", disc("CIN101", "Roteiro", "Da ideia ao roteiro: estrutura, cena e personagem.", 4, 530, cinema, pOtavio));
        d.put("CIN102", disc("CIN102", "Direção de Fotografia", "Câmera, lentes, luz e linguagem visual.", 4, 610, cinema, pOtavio));
        d.put("CIN103", disc("CIN103", "Montagem e Edição", "Ritmo, continuidade e narrativa na ilha de edição.", 4, 580, cinema, pOtavio));
        d.put("DES101", disc("DES101", "Tipografia", "Anatomia da letra, hierarquia e composição.", 4, 500, design, pClara));
        d.put("DES102", disc("DES102", "Design de Interação", "Pesquisa, protótipos e experiência do usuário.", 4, 590, design, pClara));
        d.put("DES103", disc("DES103", "Cor e Forma", "Teoria da cor, Gestalt e composição.", 2, 360, design, pClara));

        // ----- Alunos -----
        String ana = aluno("Ana Beatriz Rocha", "aluno.ana", "2027001", visuais);
        String bruno = aluno("Bruno Teixeira", "aluno.bruno", "2027002", musica);
        String camila = aluno("Camila Furtado", "aluno.camila", "2027003", cenicas);
        String davi = aluno("Davi Moreira", "aluno.davi", "2027004", cinema);
        String elisa = aluno("Elisa Prado", "aluno.elisa", "2027005", design);
        String felipe = aluno("Felipe Antunes", "aluno.felipe", "2027006", visuais);
        String gabriela = aluno("Gabriela Sena", "aluno.gabriela", "2027007", musica);
        String heitor = aluno("Heitor Campos", "aluno.heitor", "2027008", cinema);
        String isadora = aluno("Isadora Lima", "aluno.isadora", "2027009", design);
        String joao = aluno("João Pedro Viana", "aluno.joao", "2027010", cenicas);
        String larissa = aluno("Larissa Mota", "aluno.larissa", "2027011", visuais);
        String mateus = aluno("Mateus Faria", "aluno.mateus", "2027012", musica);
        String nina = aluno("Nina Albuquerque", "aluno.nina", "2027013", design);
        String pedro = aluno("Pedro Henrique Salles", "aluno.pedro", "2027014", cinema);
        String yasmin = aluno("Yasmin Costa", "aluno.yasmin", "2027015", visuais);
        log.info("Aluno de demonstração sem matrículas: aluno.ana (id {})", ana);

        // ----- Currículo 2027/1 com período de matrículas aberto -----
        Curriculo c = curriculoService.gerarCurriculo(new CurriculoRequest("2027/1", new ArrayList<>(d.values())));
        curriculoService.abrirPeriodo(c.getId());

        // ----- Matrículas de exemplo (passam pelas mesmas regras do sistema) -----
        escolher(bruno, d, List.of("MUS101", "MUS102", "AV101", "CIN101"), List.of("MUS103"));
        escolher(camila, d, List.of("CEN101", "CEN103", "AV101", "DES103"), List.of("CEN102"));
        escolher(davi, d, List.of("CIN101", "CIN102", "CIN103", "DES101"), List.of());
        escolher(elisa, d, List.of("DES101", "DES102", "DES103", "AV102"), List.of("AV103"));
        escolher(felipe, d, List.of("AV101", "AV102", "AV103", "MUS101"), List.of("CEN103"));
        escolher(gabriela, d, List.of("MUS101", "MUS102", "CEN101", "DES101"), List.of("CIN103"));
        escolher(heitor, d, List.of("CIN101", "CIN102", "CIN103", "MUS101"), List.of());
        escolher(isadora, d, List.of("DES101", "DES102", "AV101", "CIN101"), List.of());
        escolher(joao, d, List.of("CEN101", "CEN103", "CEN102", "MUS101"), List.of("DES103"));
        escolher(larissa, d, List.of("AV101", "AV102", "DES103", "CIN101"), List.of("DES102"));
        escolher(mateus, d, List.of("MUS101", "MUS102", "CIN102"), List.of("MUS103", "AV103"));
        escolher(nina, d, List.of("DES101", "DES102", "CIN103", "AV102"), List.of());
        escolher(pedro, d, List.of("CIN101", "CIN102", "DES101", "CEN103"), List.of());
        escolher(yasmin, d, List.of("AV101", "AV102", "CEN101", "DES102"), List.of());

        log.info("Dados de demonstração criados. Logins: secretaria / prof.caio / aluno.ana — senha: {}", SENHA);
    }

    private Curso curso(String nome, int creditos, String descricao, String cor) {
        Curso c = new Curso();
        c.setNome(nome);
        c.setCreditos(creditos);
        c.setDescricao(descricao);
        c.setCor(cor);
        return cursoService.salvar(c);
    }

    private String prof(String nome, String login, String area) {
        UsuarioDTO p = usuarioService.salvarProfessor(new ProfessorForm(nome, login, SENHA, area, login + "@prisma.edu.br"));
        return p.id();
    }

    private String aluno(String nome, String login, String matricula, Curso curso) {
        UsuarioDTO a = usuarioService.salvarAluno(new AlunoForm(nome, login, SENHA, matricula, login + "@prisma.edu.br", curso.getId()));
        return a.id();
    }

    private String disc(String codigo, String nome, String descricao, int creditos, double valor, Curso curso, String professorId) {
        Disciplina x = new Disciplina();
        x.setCodigo(codigo);
        x.setNome(nome);
        x.setDescricao(descricao);
        x.setCreditos(creditos);
        x.setValor(valor);
        x.setCursoId(curso.getId());
        x.setProfessorId(professorId);
        return disciplinaService.salvar(x).getId();
    }

    private void escolher(String alunoId, Map<String, String> d, List<String> primeiras, List<String> alternativas) {
        primeiras.forEach(cod -> matriculaService.matricular(alunoId, new MatriculaRequest(d.get(cod), PrioridadeMatricula.PRIMEIRA_OPCAO)));
        alternativas.forEach(cod -> matriculaService.matricular(alunoId, new MatriculaRequest(d.get(cod), PrioridadeMatricula.ALTERNATIVA)));
    }
}
