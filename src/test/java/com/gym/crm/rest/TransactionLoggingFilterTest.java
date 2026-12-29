package com.gym.crm.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class TransactionLoggingFilterTest {

    private final TransactionLoggingFilter filter = new TransactionLoggingFilter();

    @Test
    void generatesAndPropagatesTransactionIdForRequest() throws Exception {
        final var request = new MockHttpServletRequest("GET", "/api/trainees/profile");
        final var response = new MockHttpServletResponse();
        final var transactionIdDuringRequest = new AtomicReference<String>();

        filter.doFilter(request, response, (servletRequest, servletResponse) ->
                transactionIdDuringRequest.set(MDC.get("transactionId")));

        assertNotNull(UUID.fromString(response.getHeader(TransactionLoggingFilter.TRANSACTION_ID_HEADER)));
        assertEquals(response.getHeader(TransactionLoggingFilter.TRANSACTION_ID_HEADER), transactionIdDuringRequest.get());
        assertNull(MDC.get("transactionId"));
    }

    @Test
    void preservesValidIncomingTransactionId() throws Exception {
        final var transactionId = UUID.randomUUID().toString();
        final var request = new MockHttpServletRequest("GET", "/api/training-types");
        request.addHeader(TransactionLoggingFilter.TRANSACTION_ID_HEADER, transactionId);
        final var response = new MockHttpServletResponse();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
        });

        assertEquals(transactionId, response.getHeader(TransactionLoggingFilter.TRANSACTION_ID_HEADER));
    }
}
