package com.franquicias.infrastructure.persistence.document;

import com.franquicias.domain.model.Franchise;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "franchises")
public class FranchiseDocument {

    @Id
    private String id;
    private String name;

    public FranchiseDocument() {
    }

    public FranchiseDocument(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public static FranchiseDocument from(Franchise franchise) {
        return new FranchiseDocument(franchise.id(), franchise.name());
    }

    public Franchise toDomain() {
        return new Franchise(id, name);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
