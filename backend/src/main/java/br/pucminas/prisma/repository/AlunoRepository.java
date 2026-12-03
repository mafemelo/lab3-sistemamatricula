package br.pucminas.prisma.repository;

import br.pucminas.prisma.model.Aluno;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;
import java.util.List;

/** Acesso à coleção de Aluno no MongoDB (Spring Data MongoDB). */
public interface AlunoRepository extends MongoRepository<Aluno, String> {
    Optional<Aluno> findByLogin(String login);
    boolean existsByLogin(String login);
    List<Aluno> findByCursoId(String cursoId);
}
