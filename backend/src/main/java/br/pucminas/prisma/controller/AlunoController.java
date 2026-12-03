package br.pucminas.prisma.controller;

import br.pucminas.prisma.dto.CurriculoDTO;
import br.pucminas.prisma.dto.MatriculaDTO;
import br.pucminas.prisma.dto.MatriculaRequest;
import br.pucminas.prisma.model.Cobranca;
import br.pucminas.prisma.security.UsuarioAutenticado;
import br.pucminas.prisma.service.CobrancaService;
import br.pucminas.prisma.service.CurriculoService;
import br.pucminas.prisma.service.MatriculaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Funcionalidades do aluno (acesso exclusivo do perfil ALUNO). */
@RestController
@RequestMapping("/api/aluno")
public class AlunoController {

    private final CurriculoService curriculoService;
    private final MatriculaService matriculaService;
    private final CobrancaService cobrancaService;

    public AlunoController(CurriculoService curriculoService, MatriculaService matriculaService, CobrancaService cobrancaService) {
        this.curriculoService = curriculoService;
        this.matriculaService = matriculaService;
        this.cobrancaService = cobrancaService;
    }

    /** Currículo do semestre com as disciplinas disponíveis. */
    @GetMapping("/curriculo")
    public ResponseEntity<CurriculoDTO> curriculo() {
        CurriculoDTO dto = curriculoService.atualDTO();
        return dto == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(dto);
    }

    @GetMapping("/matriculas")
    public List<MatriculaDTO> minhasMatriculas(@AuthenticationPrincipal UsuarioAutenticado aluno) {
        return matriculaService.listarDoAluno(aluno.id());
    }

    @PostMapping("/matriculas")
    @ResponseStatus(HttpStatus.CREATED)
    public MatriculaDTO matricular(@AuthenticationPrincipal UsuarioAutenticado aluno, @RequestBody MatriculaRequest request) {
        return matriculaService.matricular(aluno.id(), request);
    }

    @DeleteMapping("/matriculas/{id}")
    public ResponseEntity<Void> cancelar(@AuthenticationPrincipal UsuarioAutenticado aluno, @PathVariable String id) {
        matriculaService.cancelar(aluno.id(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/cobranca")
    public ResponseEntity<Cobranca> minhaCobranca(@AuthenticationPrincipal UsuarioAutenticado aluno) {
        Cobranca c = cobrancaService.doAluno(aluno.id());
        return c == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(c);
    }
}
