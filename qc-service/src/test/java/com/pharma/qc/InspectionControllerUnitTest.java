package com.pharma.qc;

import com.pharma.qc.model.Inspection;
import com.pharma.qc.service.InspectionService;
import com.pharma.qc.controller.InspectionController;
import com.pharma.qc.exception.GlobalExceptionHandler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class InspectionControllerUnitTest {

    private InspectionService service;
    private InspectionController controller;
    private Inspection entity;

    @BeforeEach
    void setUp() {
        service = mock(InspectionService.class);
        controller = new InspectionController(service);
        entity = new Inspection();
    }

    @Test
    void returnsAllRecords() {
        when(service.findAll()).thenReturn(List.of(entity));

        var response = controller.getAll(null, null);

        assertThat(response.getStatusCode())
            .isEqualTo(HttpStatus.OK);

        assertThat(response.getBody())
            .containsExactly(entity);
    }

    @Test
    void returnsRecordById() {
        when(service.findById(1L)).thenReturn(entity);

        var response = controller.getById(1L);

        assertThat(response.getStatusCode())
            .isEqualTo(HttpStatus.OK);

        assertThat(response.getBody()).isSameAs(entity);
    }

    @Test
    void createsRecord() {
        when(service.create(entity)).thenReturn(entity);

        var response = controller.create(entity);

        assertThat(response.getStatusCode())
            .isEqualTo(HttpStatus.CREATED);

        assertThat(response.getBody()).isSameAs(entity);

        verify(service).create(entity);
    }

    @Test
    void updatesRecord() {
        when(service.update(1L, entity)).thenReturn(entity);

        var response = controller.update(1L, entity);

        assertThat(response.getStatusCode())
            .isEqualTo(HttpStatus.OK);

        assertThat(response.getBody()).isSameAs(entity);

        verify(service).update(1L, entity);
    }

    @Test
    void deletesRecord() {
        var response = controller.delete(1L);

        assertThat(response.getStatusCode())
            .isEqualTo(HttpStatus.OK);

        assertThat(response.getBody())
            .containsEntry("message", "Inspection deleted successfully");

        verify(service).delete(1L);
    }

    @Test
    void handlesMissingRecord() {
        var response = new GlobalExceptionHandler()
            .handleRuntimeException(
                new RuntimeException("Record not found"));

        assertThat(response.getStatusCode())
            .isEqualTo(HttpStatus.NOT_FOUND);

        assertThat(response.getBody())
            .containsEntry("error", "Record not found")
            .containsKey("timestamp");
    }

    @Test
    void handlesInvalidArgument() {
        var response = new GlobalExceptionHandler()
            .handleIllegalArgument(
                new IllegalArgumentException("Invalid argument"));

        assertThat(response.getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);

        assertThat(response.getBody())
            .containsEntry("error", "Invalid argument")
            .containsKey("timestamp");
    }


    @Test
    void filtersByResult() {
        when(service.findByResult("PASS"))
            .thenReturn(List.of(entity));

        assertThat(controller.getAll("PASS", null).getBody())
            .containsExactly(entity);
    }

    @Test
    void filtersByBatchNumber() {
        when(service.findByBatchNumber("BATCH-001"))
            .thenReturn(List.of(entity));

        assertThat(controller.getAll(null, "BATCH-001").getBody())
            .containsExactly(entity);
    }

    @Test
    void resultFilterTakesPriority() {
        when(service.findByResult("PASS"))
            .thenReturn(List.of(entity));

        assertThat(controller.getAll("PASS", "BATCH-001").getBody())
            .containsExactly(entity);

        verify(service, never()).findByBatchNumber(anyString());
    }

    @Test
    void handlesValidationFailure() {
        var binding = new BeanPropertyBindingResult(
            entity, "inspection");

        binding.addError(new FieldError(
            "inspection", "batchNumber", "must not be blank"));

        var exception = mock(MethodArgumentNotValidException.class);

        when(exception.getBindingResult()).thenReturn(binding);

        var response = new GlobalExceptionHandler()
            .handleValidation(exception);

        assertThat(response.getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);

        assertThat(response.getBody())
            .containsEntry("error", "batchNumber: must not be blank")
            .containsKey("timestamp");
    }

    @Test
    void handlesEmptyValidationErrors() {
        var binding = new BeanPropertyBindingResult(
            entity, "inspection");

        var exception = mock(MethodArgumentNotValidException.class);

        when(exception.getBindingResult()).thenReturn(binding);

        var response = new GlobalExceptionHandler()
            .handleValidation(exception);

        assertThat(response.getBody())
            .containsEntry("error", "Validation failed");
    }

}
