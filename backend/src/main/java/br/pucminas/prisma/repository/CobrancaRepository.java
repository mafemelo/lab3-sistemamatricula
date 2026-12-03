package br.pucminas.prisma.repository;

import br.pucminas.prisma.model.Cobranca;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;
import java.util.List;

/** Acesso à coleção de Cobranca no MongoDB (Spring Data MongoDB). */
public interface CobrancaRepository extends MongoRepository<Cobranca, String> {
    Optional<Cobranca> findByAlunoIdAndCurriculoId(String alunoId, String curriculoId);
    List<Cobranca> findByCurriculoId(String curriculoId);
}
