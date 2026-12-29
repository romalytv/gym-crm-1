package com.gym.crm.rest;

import com.gym.crm.facade.GymCrmFacade;
import com.gym.crm.rest.dto.response.TrainingTypeResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/training-types")
@Tag(name = "Training types")
public class TrainingTypeRestController {

    private final GymCrmFacade facade;

    @GetMapping
    @Operation(summary = "Get all training types")
    public List<TrainingTypeResponse> getTrainingTypes(
            @Parameter(description = "HTTP Basic credentials")
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) final String authorization) {
        final var credentials = BasicAuthCredentials.fromAuthorizationHeader(authorization);
        log.info("REST GET /api/training-types username={}", credentials.username());
        return facade.getTrainingTypes(credentials.username(), credentials.password()).stream()
                .map(type -> new TrainingTypeResponse(type.getTrainingTypeName(), type.getId()))
                .toList();
    }
}
