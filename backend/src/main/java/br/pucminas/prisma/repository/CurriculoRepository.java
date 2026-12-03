package br.pucminas.prisma.repository;

import br.pucminas.prisma.model.Curriculo;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

/** Acesso à coleção de Curriculo no MongoDB (Spring Data MongoDB). */
public interface CurriculoRepository extends MongoRepository<Curriculo, String> {
    Optional<Curriculo> findFirstByOrderByDataGeracaoDesc();
}
