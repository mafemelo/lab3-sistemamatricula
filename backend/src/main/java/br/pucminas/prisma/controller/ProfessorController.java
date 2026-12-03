package br.pucminas.prisma.controller;

import br.pucminas.prisma.dto.TurmaDTO;
import br.pucminas.prisma.security.UsuarioAutenticado;
import br.pucminas.prisma.service.MatriculaService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Funcionalidades do professor (acesso exclusivo do perfil PROFESSOR). */
@RestController
@RequestMapping("/api/professor")
public class ProfessorController {

    private final MatriculaService matriculaService;

    public ProfessorController(MatriculaService matriculaService) {
        this.matriculaService = matriculaService;
    }

    /** Disciplinas que o professor leciona no semestre, com os alunos matriculados em cada uma. */
    @GetMapping("/turmas")
    public List<TurmaDTO> minhasTurmas(@AuthenticationPrincipal UsuarioAutenticado professor) {
        return matriculaService.turmasDoProfessor(professor.id());
    }
}
