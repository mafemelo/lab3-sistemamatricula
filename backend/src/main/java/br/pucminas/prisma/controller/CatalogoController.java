package br.pucminas.prisma.controller;

import br.pucminas.prisma.model.Curso;
import br.pucminas.prisma.service.CursoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Dados públicos para qualquer usuário logado (ex.: lista de cursos para filtros). */
@RestController
@RequestMapping("/api/catalogo")
public class CatalogoController {

    private final CursoService cursoService;

    public CatalogoController(CursoService cursoService) {
        this.cursoService = cursoService;
    }

    @GetMapping("/cursos")
    public List<Curso> cursos() { return cursoService.listar(); }
}
