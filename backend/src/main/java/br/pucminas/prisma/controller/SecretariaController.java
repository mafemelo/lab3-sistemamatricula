package br.pucminas.prisma.controller;

import br.pucminas.prisma.dto.*;
import br.pucminas.prisma.model.Curriculo;
import br.pucminas.prisma.model.Curso;
import br.pucminas.prisma.model.Disciplina;
import br.pucminas.prisma.service.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Funcionalidades da secretaria (acesso exclusivo do perfil SECRETARIA). */
@RestController
@RequestMapping("/api/secretaria")
public class SecretariaController {

    private final CursoService cursoService;
    private final DisciplinaService disciplinaService;
    private final UsuarioService usuarioService;
    private final CurriculoService curriculoService;
    private final MatriculaService matriculaService;
    private final CobrancaService cobrancaService;

    public SecretariaController(CursoService cursoService, DisciplinaService disciplinaService, UsuarioService usuarioService,
                                CurriculoService curriculoService, MatriculaService matriculaService, CobrancaService cobrancaService) {
        this.cursoService = cursoService;
        this.disciplinaService = disciplinaService;
        this.usuarioService = usuarioService;
        this.curriculoService = curriculoService;
        this.matriculaService = matriculaService;
        this.cobrancaService = cobrancaService;
    }

    // ----- Cursos -----
    @GetMapping("/cursos")
    public List<Curso> listarCursos() { return cursoService.listar(); }

    @PostMapping("/cursos")
    @ResponseStatus(HttpStatus.CREATED)
    public Curso criarCurso(@RequestBody Curso curso) { return cursoService.salvar(curso); }

    @PutMapping("/cursos/{id}")
    public Curso atualizarCurso(@PathVariable String id, @RequestBody Curso curso) { return cursoService.atualizar(id, curso); }

    @DeleteMapping("/cursos/{id}")
    public ResponseEntity<Void> excluirCurso(@PathVariable String id) {
        cursoService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    // ----- Disciplinas -----
    @GetMapping("/disciplinas")
    public List<DisciplinaDTO> listarDisciplinas() { return disciplinaService.listar(); }

    @PostMapping("/disciplinas")
    @ResponseStatus(HttpStatus.CREATED)
    public DisciplinaDTO criarDisciplina(@RequestBody Disciplina d) { return disciplinaService.paraDTO(disciplinaService.salvar(d)); }

    @PutMapping("/disciplinas/{id}")
    public DisciplinaDTO atualizarDisciplina(@PathVariable String id, @RequestBody Disciplina d) {
        return disciplinaService.paraDTO(disciplinaService.atualizar(id, d));
    }

    @DeleteMapping("/disciplinas/{id}")
    public ResponseEntity<Void> excluirDisciplina(@PathVariable String id) {
        disciplinaService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/disciplinas/{id}/alunos")
    public TurmaDTO turma(@PathVariable String id) { return matriculaService.turma(id); }

    // ----- Alunos -----
    @GetMapping("/alunos")
    public List<UsuarioDTO> listarAlunos() { return usuarioService.listarAlunos(); }

    @PostMapping("/alunos")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioDTO criarAluno(@RequestBody AlunoForm form) { return usuarioService.salvarAluno(form); }

    @PutMapping("/alunos/{id}")
    public UsuarioDTO atualizarAluno(@PathVariable String id, @RequestBody AlunoForm form) { return usuarioService.atualizarAluno(id, form); }

    @DeleteMapping("/alunos/{id}")
    public ResponseEntity<Void> excluirAluno(@PathVariable String id) {
        usuarioService.excluirAluno(id);
        return ResponseEntity.noContent().build();
    }

    // ----- Professores -----
    @GetMapping("/professores")
    public List<UsuarioDTO> listarProfessores() { return usuarioService.listarProfessores(); }

    @PostMapping("/professores")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioDTO criarProfessor(@RequestBody ProfessorForm form) { return usuarioService.salvarProfessor(form); }

    @PutMapping("/professores/{id}")
    public UsuarioDTO atualizarProfessor(@PathVariable String id, @RequestBody ProfessorForm form) { return usuarioService.atualizarProfessor(id, form); }

    @DeleteMapping("/professores/{id}")
    public ResponseEntity<Void> excluirProfessor(@PathVariable String id) {
        usuarioService.excluirProfessor(id);
        return ResponseEntity.noContent().build();
    }

    // ----- Currículo e período de matrículas -----
    @GetMapping("/curriculo-atual")
    public ResponseEntity<CurriculoDTO> curriculoAtual() {
        CurriculoDTO dto = curriculoService.atualDTO();
        return dto == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(dto);
    }

    @GetMapping("/curriculos")
    public List<CurriculoDTO> historico() { return curriculoService.historico(); }

    @PostMapping("/curriculos")
    @ResponseStatus(HttpStatus.CREATED)
    public Curriculo gerarCurriculo(@RequestBody CurriculoRequest request) { return curriculoService.gerarCurriculo(request); }

    @PostMapping("/curriculos/{id}/abrir")
    public Curriculo abrirPeriodo(@PathVariable String id) { return curriculoService.abrirPeriodo(id); }

    @PostMapping("/curriculos/{id}/encerrar")
    public ResultadoEncerramento encerrarPeriodo(@PathVariable String id) { return curriculoService.encerrarPeriodo(id); }

    // ----- Cobranças -----
    @GetMapping("/cobrancas")
    public List<CobrancaDTO> cobrancas() { return cobrancaService.doSemestreAtual(); }
}
