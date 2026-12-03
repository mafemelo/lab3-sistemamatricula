package br.pucminas.prisma.repository;

import br.pucminas.prisma.model.Professor;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

/** Acesso à coleção de Professor no MongoDB (Spring Data MongoDB). */
public interface ProfessorRepository extends MongoRepository<Professor, String> {
    Optional<Professor> findByLogin(String login);
    boolean existsByLogin(String login);
}
