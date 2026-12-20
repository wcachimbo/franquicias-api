package com.franquicias.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class DomainModelTest {

    @Test
    void franchiseRejectsBlankName() {
        assertThrows(IllegalArgumentException.class, () -> new Franchise(null, "   "));
        assertThrows(IllegalArgumentException.class, () -> new Franchise(null, null));
    }

    @Test
    void branchRejectsBlankNameAndMissingFranchiseReference() {
        assertThrows(IllegalArgumentException.class, () -> new Branch(null, "  ", "f1"));
        assertThrows(IllegalArgumentException.class, () -> new Branch(null, "Centro", "  "));
    }

    @Test
    void productRejectsBlankNameNegativeStockAndMissingBranchReference() {
        assertThrows(IllegalArgumentException.class, () -> new Product(null, "  ", 1, "b1"));
        assertThrows(IllegalArgumentException.class, () -> new Product(null, "Laptop", -1, "b1"));
        assertThrows(IllegalArgumentException.class, () -> new Product(null, "Laptop", 1, "  "));
    }

    @Test
    void trimsNamesAndAllowsZeroStock() {
        Franchise franchise = new Franchise(null, "  Norte  ");
        Branch branch = new Branch(null, " Centro ", " f1 ");
        Product product = new Product(null, " Laptop ", 0, " b1 ");

        assertEquals("Norte", franchise.name());
        assertEquals("Centro", branch.name());
        assertEquals("f1", branch.franchiseId());
        assertEquals("Laptop", product.name());
        assertEquals(0, product.stock());
        assertEquals("b1", product.branchId());
    }
}
