package com.pharma.drugcatalog;

import com.pharma.drugcatalog.model.Drug;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

class DrugModelUnitTest {

    @Test
    void initializesDefaultValues() {
        Drug entity = new Drug();

        assertThat(entity.getStatus())
            .isEqualTo(Drug.Status.ACTIVE);

        assertThat(entity.getCreatedAt()).isNotNull();
        assertThat(entity.getUpdatedAt()).isNotNull();
    }

    @Test
    void storesEntityFields() {
        Drug entity = new Drug();

        entity.setId(1L);

        entity.setName("Paracetamol");
        entity.setGenericName("Acetaminophen");
        entity.setCategory("Analgesic");
        entity.setDosageForm("Tablet");
        entity.setStrength("500mg");

        assertThat(entity.getId()).isEqualTo(1L);

        assertThat(entity.getName()).isEqualTo("Paracetamol");
        assertThat(entity.getGenericName()).isEqualTo("Acetaminophen");
        assertThat(entity.getCategory()).isEqualTo("Analgesic");
        assertThat(entity.getDosageForm()).isEqualTo("Tablet");
        assertThat(entity.getStrength()).isEqualTo("500mg");
    }

    @Test
    void supportsStatusTransition() {
        Drug entity = new Drug();

        entity.setStatus(Drug.Status.INACTIVE);

        assertThat(entity.getStatus())
            .isEqualTo(Drug.Status.INACTIVE);
    }

    @Test
    void refreshesTimestampBeforeUpdate() {
        Drug entity = new Drug();

        LocalDateTime previous =
            LocalDateTime.now().minusDays(1);

        entity.setUpdatedAt(previous);
        entity.preUpdate();

        assertThat(entity.getUpdatedAt()).isAfter(previous);
    }

    @Test
    void supportsEnumConversion() {
        assertThat(Drug.Status.valueOf("ACTIVE"))
            .isEqualTo(Drug.Status.ACTIVE);

        assertThat(Drug.Status.values())
            .contains(
                Drug.Status.ACTIVE,
                Drug.Status.INACTIVE
            );
    }


}
