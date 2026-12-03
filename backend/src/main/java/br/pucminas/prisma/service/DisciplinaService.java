package br.pucminas.prisma.service;

import br.pucminas.prisma.dto.DisciplinaDTO;
import br.pucminas.prisma.exception.RecursoNaoEncontradoException;
import br.pucminas.prisma.exception.RegraNegocioException;
import br.pucminas.prisma.model.Curso;
import br.pucminas.prisma.model.Disciplina;
import br.pucminas.prisma.model.Professor;
import br.pucminas.prisma.model.enums.StatusDisciplina;
import br.pucminas.prisma.repository.CurriculoRepository;
import br.pucminas.prisma.repository.CursoRepository;
import br.pucminas.prisma.repository.DisciplinaRepository;
import br.pucminas.prisma.repository.MatriculaRepository;
import br.pucminas.prisma.repository.ProfessorRepository;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Regras de disciplinas (mantidas pela secretaria). */
@Service
public class DisciplinaService {

    private final DisciplinaRepository disciplinas;
    private final CursoRepository cursos;
    private final ProfessorRepository professores;
    private final MatriculaRepository matriculas;
    private final CurriculoRepository curriculos;

    public DisciplinaService(DisciplinaRepository disciplinas, CursoRepository cursos, ProfessorRepository professores,
                             MatriculaRepository matriculas, CurriculoRepository curriculos) {
        this.disciplinas = disciplinas;
        this.cursos = cursos;
        this.professores = professores;
        this.matriculas = matriculas;
        this.curriculos = curriculos;
    }

    public List<DisciplinaDTO> listar() {
        return paraDTOs(disciplinas.findAll());
    }

    public Disciplina buscar(String id) {
        return disciplinas.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada."));
    }

    public Disciplina salvar(Disciplina d) {
        validar(d);
        d.setId(null);
        d.setCodigo(d.getCodigo().trim().toUpperCase());
        d.setAlunosInscritos(0);
        d.setStatus(StatusDisciplina.ABERTA);
        return disciplinas.save(d);
    }

    /** Atualiza só os dados cadastrais; contagem de alunos e status são controlados pelas regras de matrícula. */
    public Disciplina atualizar(String id, Disciplina dados) {
        Disciplina d = buscar(id);
        validar(dados);
        d.setCodigo(dados.getCodigo().trim().toUpperCase());
        d.setNome(dados.getNome().trim());
        d.setDescricao(dados.getDescricao());
        d.setCreditos(dados.getCreditos());
        d.setValor(dados.getValor());
        d.setCursoId(dados.getCursoId());
        d.setProfessorId(dados.getProfessorId());
        return disciplinas.save(d);
    }

    public void excluir(String id) {
        buscar(id);
        if (matriculas.existsByDisciplinaId(id)) {
            throw new RegraNegocioException("A disciplina possui matrículas e não pode ser excluída.");
        }
        boolean emCurriculo = curriculos.findAll().stream().anyMatch(c -> c.ofereceDisciplina(id));
        if (emCurriculo) {
            throw new RegraNegocioException("A disciplina faz parte de um currículo e não pode ser excluída.");
        }
        disciplinas.deleteById(id);
    }

    public DisciplinaDTO paraDTO(Disciplina d) {
        return paraDTOs(List.of(d)).get(0);
    }

    /** Monta os DTOs com nome/cor do curso e nome do professor, ordenados por curso e nome. */
    public List<DisciplinaDTO> paraDTOs(Collection<Disciplina> lista) {
        Map<String, Curso> mapaCursos = cursos.findAll().stream().collect(Collectors.toMap(Curso::getId, Function.identity()));
        Map<String, Professor> mapaProfs = professores.findAll().stream().collect(Collectors.toMap(Professor::getId, Function.identity()));
        return lista.stream()
                .map(d -> {
                    Curso c = d.getCursoId() == null ? null : mapaCursos.get(d.getCursoId());
                    Professor p = d.getProfessorId() == null ? null : mapaProfs.get(d.getProfessorId());
                    return DisciplinaDTO.de(d, c == null ? "—" : c.getNome(), c == null ? null : c.getCor(),
                            p == null ? "A definir" : p.getNome());
                })
                .sorted(Comparator.comparing(DisciplinaDTO::cursoNome).thenComparing(DisciplinaDTO::nome))
                .toList();
    }

    private void validar(Disciplina d) {
        if (d == null || d.getNome() == null || d.getNome().isBlank()) throw new RegraNegocioException("Informe o nome da disciplina.");
        if (d.getCodigo() == null || d.getCodigo().isBlank()) throw new RegraNegocioException("Informe o código da disciplina.");
        if (d.getCreditos() <= 0) throw new RegraNegocioException("Os créditos da disciplina devem ser maiores que zero.");
        if (d.getValor() < 0) throw new RegraNegocioException("O valor da disciplina não pode ser negativo.");
        if (d.getCursoId() == null || !cursos.existsById(d.getCursoId())) throw new RegraNegocioException("Selecione um curso válido.");
        if (d.getProfessorId() == null || !professores.existsById(d.getProfessorId())) throw new RegraNegocioException("Selecione um professor válido.");
    }
}
