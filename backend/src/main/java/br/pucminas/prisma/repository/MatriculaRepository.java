package br.pucminas.prisma.repository;

import br.pucminas.prisma.model.Matricula;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

/** Acesso à coleção de Matricula no MongoDB (Spring Data MongoDB). */
public interface MatriculaRepository extends MongoRepository<Matricula, String> {
    List<Matricula> findByAlunoIdAndCurriculoId(String alunoId, String curriculoId);
    List<Matricula> findByCurriculoId(String curriculoId);
    List<Matricula> findByDisciplinaIdAndCurriculoId(String disciplinaId, String curriculoId);
    boolean existsByDisciplinaId(String disciplinaId);
    boolean existsByAlunoId(String alunoId);
}
