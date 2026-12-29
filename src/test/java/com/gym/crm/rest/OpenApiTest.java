package com.gym.crm.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.crm.config.rest.RestWebConfig;
import com.gym.crm.facade.GymCrmFacade;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.mock.web.MockServletContext;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;

class OpenApiTest {

    @Test
    void servesApiDocumentationAndSwaggerUiWithBasicAuth() throws Exception {
        try (final var context = new AnnotationConfigWebApplicationContext()) {
            context.setServletContext(new MockServletContext());
            context.register(RestWebConfig.class, ControllerConfig.class);
            context.refresh();
            final var mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

            final var response = mockMvc.perform(get("/v3/api-docs"))
                    .andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString();
            final var document = new ObjectMapper().readTree(response);
            assertTrue(document.path("paths").has("/api/trainees"));
            assertTrue(document.path("paths").has("/api/trainers"));
            assertTrue(document.path("paths").has("/api/trainings"));
            assertEquals("basic", document.at("/components/securitySchemes/basicAuth/scheme").asText());
            assertTrue(document.at("/paths/~1api~1training-types/get/security/0").has("basicAuth"));
            assertFalse(document.at("/paths/~1api~1trainees/post").has("security"));
            assertFalse(document.at("/paths/~1api~1login/get").has("security"));

            mockMvc.perform(get("/swagger-ui.html")).andExpect(status().is3xxRedirection());
            mockMvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
            mockMvc.perform(get("/swagger-ui/swagger-ui-bundle.js")).andExpect(status().isOk());
            mockMvc.perform(get("/v3/api-docs/swagger-config")).andExpect(status().isOk());
        }
    }

    @Configuration
    @ComponentScan(basePackageClasses = TraineeRestController.class)
    static class ControllerConfig {

        @Bean
        GymCrmFacade facade() {
            return mock(GymCrmFacade.class);
        }
    }
}
