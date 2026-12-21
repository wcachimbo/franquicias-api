package com.franquicias.infrastructure.dto.response;

import com.franquicias.domain.model.Branch;
import com.franquicias.domain.model.Product;

public record TopStockProductResponse(ProductResponse product, BranchResponse branch) {

    public static TopStockProductResponse of(Product product, Branch branch) {
        return new TopStockProductResponse(ProductResponse.from(product), BranchResponse.from(branch));
    }
}
