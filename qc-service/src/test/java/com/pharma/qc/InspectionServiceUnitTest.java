package com.pharma.qc;

import com.pharma.qc.model.Inspection;
import com.pharma.qc.repository.InspectionRepository;
import com.pharma.qc.service.InspectionService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class InspectionServiceUnitTest {

    private InspectionRepository repository;
    private InspectionService service;
    private Inspection entity;

    @BeforeEach
    void setUp() {
        repository = mock(InspectionRepository.class);
        service = new InspectionService(repository);
        entity = mock(Inspection.class);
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
        Inspection existing = mock(Inspection.class);
        Inspection updated = mock(Inspection.class);

        when(repository.findById(1L))
            .thenReturn(Optional.of(existing));

        when(repository.save(existing))
            .thenReturn(existing);

        assertThat(service.update(1L, updated))
            .isSameAs(existing);

        verify(existing).setProductName(updated.getProductName());
        verify(existing).setInspectionType(updated.getInspectionType());
        verify(existing).setResult(updated.getResult());
        verify(existing).setInspectorName(updated.getInspectorName());
        verify(existing).setNotes(updated.getNotes());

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
    void filtersByBatchNumber() {
        when(repository.findByBatchNumber("BATCH-001"))
            .thenReturn(List.of(entity));

        assertThat(service.findByBatchNumber("BATCH-001"))
            .containsExactly(entity);
    }

    @Test
    void filtersByResult() {
        when(repository.findByResult(Inspection.Result.PASS))
            .thenReturn(List.of(entity));

        assertThat(service.findByResult("pass"))
            .containsExactly(entity);
    }

    @Test
    void rejectsInvalidResult() {
        assertThatThrownBy(() -> service.findByResult("INVALID"))
            .isInstanceOf(IllegalArgumentException.class);
    }

}
