package com.pharma.manufacturing;

import com.pharma.manufacturing.model.Batch;
import com.pharma.manufacturing.repository.BatchRepository;
import com.pharma.manufacturing.service.BatchService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class BatchServiceUnitTest {

    private BatchRepository repository;
    private BatchService service;
    private Batch entity;

    @BeforeEach
    void setUp() {
        repository = mock(BatchRepository.class);
        service = new BatchService(repository);
        entity = mock(Batch.class);
    }

    @Test
    void returnsAllRecords() {
        when(repository.findAll())
            .thenReturn(List.of(entity));

        assertThat(service.findAll())
            .containsExactly(entity);
    }

    @Test
    void returnsRecordById() {
        when(repository.findById(1L))
            .thenReturn(Optional.of(entity));

        assertThat(service.findById(1L))
            .isSameAs(entity);
    }

    @Test
    void rejectsMissingRecord() {
        when(repository.findById(99L))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("99");
    }

    @Test
    void createsRecord() {
        when(repository.save(entity))
            .thenReturn(entity);

        assertThat(service.create(entity))
            .isSameAs(entity);

        verify(repository).save(entity);
    }

    @Test
    void updatesRecord() {
        Batch existing = mock(Batch.class);
        Batch updated = mock(Batch.class);

        when(repository.findById(1L))
            .thenReturn(Optional.of(existing));

        when(repository.save(existing))
            .thenReturn(existing);

        assertThat(service.update(1L, updated))
            .isSameAs(existing);

        verify(existing).setProductName(updated.getProductName());
        verify(existing).setQuantity(updated.getQuantity());
        verify(existing).setScheduledDate(updated.getScheduledDate());
        verify(existing).setAssignedLine(updated.getAssignedLine());
        verify(existing).setStatus(updated.getStatus());

        verify(repository).save(existing);
    }

    @Test
    void rejectsUpdateForMissingRecord() {
        when(repository.findById(99L))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(99L, entity))
            .isInstanceOf(RuntimeException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void deletesRecord() {
        service.delete(1L);

        verify(repository).deleteById(1L);
    }


    @Test
    void returnsActiveRecords() {
        when(repository.findAllActive())
            .thenReturn(List.of(entity));

        assertThat(service.findActive())
            .containsExactly(entity);
    }

}
