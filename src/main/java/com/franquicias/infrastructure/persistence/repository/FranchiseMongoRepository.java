package com.franquicias.infrastructure.persistence.repository;

import com.franquicias.infrastructure.persistence.document.FranchiseDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
/**
 * Repositorio para la entidad FranchiseDocument.
 * Proporciona operaciones CRUD y consultas personalizadas para documentos de franquicia en MongoDB.
 */
public interface FranchiseMongoRepository extends ReactiveMongoRepository<FranchiseDocument, String> {
}
