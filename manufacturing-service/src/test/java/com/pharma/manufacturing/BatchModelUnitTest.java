package com.pharma.manufacturing;

import com.pharma.manufacturing.model.Batch;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

class BatchModelUnitTest {

    @Test
    void initializesDefaultValues() {
        Batch entity = new Batch();

        assertThat(entity.getStatus())
            .isEqualTo(Batch.Status.SCHEDULED);

        assertThat(entity.getCreatedAt()).isNotNull();
        assertThat(entity.getUpdatedAt()).isNotNull();
    }

    @Test
    void storesEntityFields() {
        Batch entity = new Batch();

        entity.setId(1L);

        entity.setBatchNumber("BATCH-001");
        entity.setProductName("Paracetamol");
        entity.setQuantity(500);
        entity.setScheduledDate(LocalDate.of(2026, 12, 23));
        entity.setAssignedLine("LINE-01");

        assertThat(entity.getId()).isEqualTo(1L);

        assertThat(entity.getBatchNumber()).isEqualTo("BATCH-001");
        assertThat(entity.getProductName()).isEqualTo("Paracetamol");
        assertThat(entity.getQuantity()).isEqualTo(500);
        assertThat(entity.getScheduledDate()).isEqualTo(LocalDate.of(2026, 12, 23));
        assertThat(entity.getAssignedLine()).isEqualTo("LINE-01");
    }

    @Test
    void supportsStatusTransition() {
        Batch entity = new Batch();

        entity.setStatus(Batch.Status.COMPLETED);

        assertThat(entity.getStatus())
            .isEqualTo(Batch.Status.COMPLETED);
    }

    @Test
    void refreshesTimestampBeforeUpdate() {
        Batch entity = new Batch();

        LocalDateTime previous =
            LocalDateTime.now().minusDays(1);

        entity.setUpdatedAt(previous);
        entity.preUpdate();

        assertThat(entity.getUpdatedAt()).isAfter(previous);
    }

    @Test
    void supportsEnumConversion() {
        assertThat(Batch.Status.valueOf("SCHEDULED"))
            .isEqualTo(Batch.Status.SCHEDULED);

        assertThat(Batch.Status.values())
            .contains(
                Batch.Status.SCHEDULED,
                Batch.Status.COMPLETED
            );
    }


}
