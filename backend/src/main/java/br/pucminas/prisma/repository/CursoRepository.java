package br.pucminas.prisma.repository;

import br.pucminas.prisma.model.Curso;
import org.springframework.data.mongodb.repository.MongoRepository;


/** Acesso à coleção de Curso no MongoDB (Spring Data MongoDB). */
public interface CursoRepository extends MongoRepository<Curso, String> {

}
