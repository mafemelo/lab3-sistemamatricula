package br.pucminas.prisma.repository;

import br.pucminas.prisma.model.Disciplina;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

/** Acesso à coleção de Disciplina no MongoDB (Spring Data MongoDB). */
public interface DisciplinaRepository extends MongoRepository<Disciplina, String> {
    List<Disciplina> findByProfessorId(String professorId);
    List<Disciplina> findByCursoId(String cursoId);
}
