package com.pharma.supplier;

import com.pharma.supplier.model.Supplier;
import com.pharma.supplier.service.SupplierService;
import com.pharma.supplier.controller.SupplierController;
import com.pharma.supplier.exception.GlobalExceptionHandler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class SupplierControllerUnitTest {

    private SupplierService service;
    private SupplierController controller;
    private Supplier entity;

    @BeforeEach
    void setUp() {
        service = mock(SupplierService.class);
        controller = new SupplierController(service);
        entity = new Supplier();
    }

    @Test
    void returnsAllRecords() {
        when(service.findAll()).thenReturn(List.of(entity));

        var response = controller.getAll();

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
            .isEqualTo(HttpStatus.OK);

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
            .containsEntry("message", "Supplier deleted successfully");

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
    void healthReturnsUp() {
        var response = controller.health();

        assertThat(response.getStatusCode())
            .isEqualTo(HttpStatus.OK);

        assertThat(response.getBody())
            .containsEntry("status", "UP")
            .containsEntry("service", "supplier-service");
    }

}
