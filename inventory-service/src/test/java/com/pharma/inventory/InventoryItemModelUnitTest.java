package com.pharma.inventory;

import com.pharma.inventory.model.InventoryItem;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

class InventoryItemModelUnitTest {

    @Test
    void initializesDefaultValues() {
        InventoryItem entity = new InventoryItem();

        assertThat(entity.getStatus())
            .isEqualTo(InventoryItem.Status.ACTIVE);

        assertThat(entity.getCreatedAt()).isNotNull();
        assertThat(entity.getUpdatedAt()).isNotNull();
    }

    @Test
    void storesEntityFields() {
        InventoryItem entity = new InventoryItem();

        entity.setId(1L);

        entity.setItemCode("ITEM-001");
        entity.setItemName("Paracetamol");
        entity.setItemType(InventoryItem.ItemType.FINISHED_GOOD);
        entity.setQuantity(100);
        entity.setUnitOfMeasure("BOX");

        assertThat(entity.getId()).isEqualTo(1L);

        assertThat(entity.getItemCode()).isEqualTo("ITEM-001");
        assertThat(entity.getItemName()).isEqualTo("Paracetamol");
        assertThat(entity.getItemType()).isEqualTo(InventoryItem.ItemType.FINISHED_GOOD);
        assertThat(entity.getQuantity()).isEqualTo(100);
        assertThat(entity.getUnitOfMeasure()).isEqualTo("BOX");
    }

    @Test
    void supportsStatusTransition() {
        InventoryItem entity = new InventoryItem();

        entity.setStatus(InventoryItem.Status.INACTIVE);

        assertThat(entity.getStatus())
            .isEqualTo(InventoryItem.Status.INACTIVE);
    }

    @Test
    void refreshesTimestampBeforeUpdate() {
        InventoryItem entity = new InventoryItem();

        LocalDateTime previous =
            LocalDateTime.now().minusDays(1);

        entity.setUpdatedAt(previous);
        entity.preUpdate();

        assertThat(entity.getUpdatedAt()).isAfter(previous);
    }

    @Test
    void supportsEnumConversion() {
        assertThat(InventoryItem.Status.valueOf("ACTIVE"))
            .isEqualTo(InventoryItem.Status.ACTIVE);

        assertThat(InventoryItem.Status.values())
            .contains(
                InventoryItem.Status.ACTIVE,
                InventoryItem.Status.INACTIVE
            );
    }


    @Test
    void defaultQuantityIsZero() {
        assertThat(new InventoryItem().getQuantity())
            .isZero();
    }

    @Test
    void supportsInventoryItemTypes() {
        assertThat(InventoryItem.ItemType.values())
            .containsExactly(
                InventoryItem.ItemType.FINISHED_GOOD,
                InventoryItem.ItemType.RAW_MATERIAL
            );
    }

}
