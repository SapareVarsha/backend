package com.pharma.gateway;

import com.pharma.gateway.controller.MockDataController;
import com.pharma.gateway.filter.AuthFilter;
import com.pharma.gateway.filter.LoggingFilter;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class GatewayUnitTest {

    private final MockDataController controller =
            new MockDataController();

    @Test
    void returnsDistributionData() {
        var result = controller.getDistribution()
                .block(Duration.ofSeconds(5));

        assertThat(result).hasSize(3);
        assertThat(result.get(0))
                .containsKey("shipmentNumber");
    }

    @Test
    void returnsReportData() {
        var result = controller.getReports()
                .block(Duration.ofSeconds(5));

        assertThat(result).hasSize(4);
        assertThat(result.get(0))
                .containsKey("reportName");
    }

    private AuthFilter authFilter(String response) {
        WebClient.Builder builder = WebClient.builder()
                .exchangeFunction(request ->
                    Mono.just(
                        ClientResponse.create(HttpStatus.OK)
                            .header("Content-Type",
                                MediaType.APPLICATION_JSON_VALUE)
                            .body(response)
                            .build()
                    )
                );

        AuthFilter filter = new AuthFilter(builder);

        ReflectionTestUtils.setField(
            filter,
            "authServiceUrl",
            "http://auth-service:8081"
        );

        return filter;
    }

    @Test
    void rejectsMissingAuthorizationHeader() {
        var exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/drugs").build()
        );

        var chain = mock(GatewayFilterChain.class);

        authFilter("{}").apply(new AuthFilter.Config())
            .filter(exchange, chain)
            .block(Duration.ofSeconds(5));

        assertThat(exchange.getResponse().getStatusCode())
            .isEqualTo(HttpStatus.UNAUTHORIZED);

        verifyNoInteractions(chain);
    }

    @Test
    void rejectsInvalidAuthorizationFormat() {
        var exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/drugs")
                .header("Authorization", "Basic test")
                .build()
        );

        var chain = mock(GatewayFilterChain.class);

        authFilter("{}").apply(new AuthFilter.Config())
            .filter(exchange, chain)
            .block(Duration.ofSeconds(5));

        assertThat(exchange.getResponse().getStatusCode())
            .isEqualTo(HttpStatus.UNAUTHORIZED);

        verifyNoInteractions(chain);
    }

    @Test
    void allowsValidToken() {
        var exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/drugs")
                .header("Authorization", "Bearer test-token")
                .build()
        );

        var chain = mock(GatewayFilterChain.class);

        when(chain.filter(exchange)).thenReturn(Mono.empty());

        authFilter("{\"valid\":true}")
            .apply(new AuthFilter.Config())
            .filter(exchange, chain)
            .block(Duration.ofSeconds(5));

        verify(chain).filter(exchange);
    }

    @Test
    void rejectsInvalidToken() {
        var exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/drugs")
                .header("Authorization", "Bearer invalid-token")
                .build()
        );

        var chain = mock(GatewayFilterChain.class);

        authFilter("{\"valid\":false}")
            .apply(new AuthFilter.Config())
            .filter(exchange, chain)
            .block(Duration.ofSeconds(5));

        assertThat(exchange.getResponse().getStatusCode())
            .isEqualTo(HttpStatus.UNAUTHORIZED);

        verifyNoInteractions(chain);
    }

    @Test
    void generatesRequestIdWhenMissing() {
        var exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/drugs").build()
        );

        exchange.getResponse().setStatusCode(HttpStatus.OK);

        new LoggingFilter().filter(exchange, forwarded -> {
            String requestId = forwarded.getRequest()
                .getHeaders().getFirst("X-Request-ID");

            assertThat(requestId).isNotBlank();
            assertThat(UUID.fromString(requestId)).isNotNull();

            return Mono.empty();
        }).block(Duration.ofSeconds(5));
    }

    @Test
    void preservesExistingRequestId() {
        var exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/drugs")
                .header("X-Request-ID", "request-001")
                .build()
        );

        new LoggingFilter().filter(exchange, forwarded -> {
            assertThat(forwarded.getRequest()
                .getHeaders().getFirst("X-Request-ID"))
                .isEqualTo("request-001");

            return Mono.empty();
        }).block(Duration.ofSeconds(5));
    }

    @Test
    void loggingFilterHasHighestPrecedence() {
        assertThat(new LoggingFilter().getOrder())
            .isEqualTo(Ordered.HIGHEST_PRECEDENCE);
    }
}
