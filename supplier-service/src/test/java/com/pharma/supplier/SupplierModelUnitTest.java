package com.pharma.supplier;

import com.pharma.supplier.model.Supplier;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

class SupplierModelUnitTest {

    @Test
    void initializesDefaultValues() {
        Supplier entity = new Supplier();

        assertThat(entity.getStatus())
            .isEqualTo(Supplier.Status.ACTIVE);

        assertThat(entity.getCreatedAt()).isNotNull();
        assertThat(entity.getUpdatedAt()).isNotNull();
    }

    @Test
    void storesEntityFields() {
        Supplier entity = new Supplier();

        entity.setId(1L);

        entity.setSupplierCode("SUP-001");
        entity.setCompanyName("Test Pharma Supplier");
        entity.setContactPerson("Test Contact");
        entity.setEmail("supplier@example.com");
        entity.setPhone("1234567890");

        assertThat(entity.getId()).isEqualTo(1L);

        assertThat(entity.getSupplierCode()).isEqualTo("SUP-001");
        assertThat(entity.getCompanyName()).isEqualTo("Test Pharma Supplier");
        assertThat(entity.getContactPerson()).isEqualTo("Test Contact");
        assertThat(entity.getEmail()).isEqualTo("supplier@example.com");
        assertThat(entity.getPhone()).isEqualTo("1234567890");
    }

    @Test
    void supportsStatusTransition() {
        Supplier entity = new Supplier();

        entity.setStatus(Supplier.Status.INACTIVE);

        assertThat(entity.getStatus())
            .isEqualTo(Supplier.Status.INACTIVE);
    }

    @Test
    void refreshesTimestampBeforeUpdate() {
        Supplier entity = new Supplier();

        LocalDateTime previous =
            LocalDateTime.now().minusDays(1);

        entity.setUpdatedAt(previous);
        entity.preUpdate();

        assertThat(entity.getUpdatedAt()).isAfter(previous);
    }

    @Test
    void supportsEnumConversion() {
        assertThat(Supplier.Status.valueOf("ACTIVE"))
            .isEqualTo(Supplier.Status.ACTIVE);

        assertThat(Supplier.Status.values())
            .contains(
                Supplier.Status.ACTIVE,
                Supplier.Status.INACTIVE
            );
    }


}
