package com.franquicias.infrastructure.persistence.document;

import com.franquicias.domain.model.Product;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "products")
public class ProductDocument {

    @Id
    private String id;
    private String name;
    private int stock;
    private String branchId;

    public ProductDocument() {
    }

    public ProductDocument(String id, String name, int stock, String branchId) {
        this.id = id;
        this.name = name;
        this.stock = stock;
        this.branchId = branchId;
    }

    public static ProductDocument from(Product product) {
        return new ProductDocument(product.id(), product.name(), product.stock(), product.branchId());
    }

    public Product toDomain() {
        return new Product(id, name, stock, branchId);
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

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getBranchId() {
        return branchId;
    }

    public void setBranchId(String branchId) {
        this.branchId = branchId;
    }
}
