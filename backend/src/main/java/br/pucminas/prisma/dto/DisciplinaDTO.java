package br.pucminas.prisma.dto;

import br.pucminas.prisma.model.Disciplina;
import br.pucminas.prisma.model.enums.StatusDisciplina;

/** Disciplina com nomes do curso e do professor, para exibição. */
public record DisciplinaDTO(String id, String codigo, String nome, String descricao, int creditos, double valor,
                            String cursoId, String cursoNome, String cursoCor,
                            String professorId, String professorNome,
                            int alunosInscritos, int vagasMaximas, int vagasRestantes, StatusDisciplina status) {

    public static DisciplinaDTO de(Disciplina d, String cursoNome, String cursoCor, String professorNome) {
        return new DisciplinaDTO(d.getId(), d.getCodigo(), d.getNome(), d.getDescricao(), d.getCreditos(), d.getValor(),
                d.getCursoId(), cursoNome, cursoCor, d.getProfessorId(), professorNome,
                d.getAlunosInscritos(), Disciplina.MAX_ALUNOS, Math.max(0, Disciplina.MAX_ALUNOS - d.getAlunosInscritos()),
                d.getStatus());
    }
}
