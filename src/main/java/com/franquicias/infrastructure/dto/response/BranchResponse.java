package com.franquicias.infrastructure.dto.response;

import com.franquicias.domain.model.Branch;

public record BranchResponse(String id, String name, String franchiseId) {

    public static BranchResponse from(Branch branch) {
        return new BranchResponse(branch.id(), branch.name(), branch.franchiseId());
    }
}
