package com.franquicias.infrastructure.persistence.document;

import com.franquicias.domain.model.Branch;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "branches")
public class BranchDocument {

    @Id
    private String id;
    private String name;
    private String franchiseId;

    public BranchDocument() {
    }

    public BranchDocument(String id, String name, String franchiseId) {
        this.id = id;
        this.name = name;
        this.franchiseId = franchiseId;
    }

    public static BranchDocument from(Branch branch) {
        return new BranchDocument(branch.id(), branch.name(), branch.franchiseId());
    }

    public Branch toDomain() {
        return new Branch(id, name, franchiseId);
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

    public String getFranchiseId() {
        return franchiseId;
    }

    public void setFranchiseId(String franchiseId) {
        this.franchiseId = franchiseId;
    }
}
