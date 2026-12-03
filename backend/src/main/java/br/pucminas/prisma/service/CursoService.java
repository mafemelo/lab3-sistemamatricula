package br.pucminas.prisma.service;

import br.pucminas.prisma.exception.RecursoNaoEncontradoException;
import br.pucminas.prisma.exception.RegraNegocioException;
import br.pucminas.prisma.model.Curso;
import br.pucminas.prisma.repository.AlunoRepository;
import br.pucminas.prisma.repository.CursoRepository;
import br.pucminas.prisma.repository.DisciplinaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

/** Regras de cursos (mantidos pela secretaria). */
@Service
public class CursoService {

    private final CursoRepository cursos;
    private final DisciplinaRepository disciplinas;
    private final AlunoRepository alunos;

    public CursoService(CursoRepository cursos, DisciplinaRepository disciplinas, AlunoRepository alunos) {
        this.cursos = cursos;
        this.disciplinas = disciplinas;
        this.alunos = alunos;
    }

    public List<Curso> listar() {
        return cursos.findAll(Sort.by("nome"));
    }

    public Curso buscar(String id) {
        return cursos.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Curso não encontrado."));
    }

    public Curso salvar(Curso curso) {
        validar(curso);
        curso.setId(null);
        return cursos.save(curso);
    }

    public Curso atualizar(String id, Curso dados) {
        Curso curso = buscar(id);
        validar(dados);
        curso.setNome(dados.getNome().trim());
        curso.setCreditos(dados.getCreditos());
        curso.setDescricao(dados.getDescricao());
        curso.setCor(dados.getCor());
        return cursos.save(curso);
    }

    /** Só exclui cursos sem disciplinas e sem alunos vinculados. */
    public void excluir(String id) {
        buscar(id);
        if (!disciplinas.findByCursoId(id).isEmpty()) {
            throw new RegraNegocioException("O curso possui disciplinas. Exclua ou mova as disciplinas antes.");
        }
        if (!alunos.findByCursoId(id).isEmpty()) {
            throw new RegraNegocioException("O curso possui alunos matriculados.");
        }
        cursos.deleteById(id);
    }

    private void validar(Curso c) {
        if (c == null || c.getNome() == null || c.getNome().isBlank()) {
            throw new RegraNegocioException("Informe o nome do curso.");
        }
        if (c.getCreditos() <= 0) {
            throw new RegraNegocioException("O número de créditos do curso deve ser maior que zero.");
        }
    }
}
