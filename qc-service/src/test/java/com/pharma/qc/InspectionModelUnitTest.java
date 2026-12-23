package com.pharma.qc;

import com.pharma.qc.model.Inspection;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import jakarta.validation.Validation;

import static org.assertj.core.api.Assertions.*;

class InspectionModelUnitTest {

    @Test
    void initializesDefaultValues() {
        Inspection entity = new Inspection();

        assertThat(entity.getResult())
            .isEqualTo(Inspection.Result.PENDING);

        assertThat(entity.getInspectedAt()).isNotNull();
        assertThat(entity.getUpdatedAt()).isNotNull();
    }

    @Test
    void storesEntityFields() {
        Inspection entity = new Inspection();

        entity.setId(1L);

        entity.setBatchNumber("BATCH-001");
        entity.setProductName("Paracetamol");
        entity.setInspectionType("Visual");
        entity.setInspectorName("Test Inspector");
        entity.setNotes("Inspection completed");

        assertThat(entity.getId()).isEqualTo(1L);

        assertThat(entity.getBatchNumber()).isEqualTo("BATCH-001");
        assertThat(entity.getProductName()).isEqualTo("Paracetamol");
        assertThat(entity.getInspectionType()).isEqualTo("Visual");
        assertThat(entity.getInspectorName()).isEqualTo("Test Inspector");
        assertThat(entity.getNotes()).isEqualTo("Inspection completed");
    }

    @Test
    void supportsStatusTransition() {
        Inspection entity = new Inspection();

        entity.setResult(Inspection.Result.PASS);

        assertThat(entity.getResult())
            .isEqualTo(Inspection.Result.PASS);
    }

    @Test
    void refreshesTimestampBeforeUpdate() {
        Inspection entity = new Inspection();

        LocalDateTime previous =
            LocalDateTime.now().minusDays(1);

        entity.setUpdatedAt(previous);
        entity.preUpdate();

        assertThat(entity.getUpdatedAt()).isAfter(previous);
    }

    @Test
    void supportsEnumConversion() {
        assertThat(Inspection.Result.valueOf("PENDING"))
            .isEqualTo(Inspection.Result.PENDING);

        assertThat(Inspection.Result.values())
            .contains(
                Inspection.Result.PENDING,
                Inspection.Result.PASS
            );
    }


    @Test
    void rejectsMissingMandatoryFields() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            var violations = validator.validate(new Inspection());

            assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains(
                    "batchNumber",
                    "productName",
                    "inspectionType",
                    "inspectorName"
                );
        }
    }

    @Test
    void acceptsValidInspection() {
        Inspection entity = new Inspection();

        entity.setBatchNumber("BATCH-001");
        entity.setProductName("Paracetamol");
        entity.setInspectionType("Visual");
        entity.setInspectorName("Test Inspector");

        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertThat(factory.getValidator().validate(entity))
                .isEmpty();
        }
    }

}
