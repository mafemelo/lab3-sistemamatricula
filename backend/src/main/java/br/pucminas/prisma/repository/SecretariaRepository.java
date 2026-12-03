package br.pucminas.prisma.repository;

import br.pucminas.prisma.model.Secretaria;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

/** Acesso à coleção de Secretaria no MongoDB (Spring Data MongoDB). */
public interface SecretariaRepository extends MongoRepository<Secretaria, String> {
    Optional<Secretaria> findByLogin(String login);
    boolean existsByLogin(String login);
}
