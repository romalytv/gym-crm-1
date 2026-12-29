package com.gym.crm.rest;

import com.gym.crm.exception.AuthenticationException;
import com.gym.crm.exception.InvalidInputException;
import com.gym.crm.facade.GymCrmFacade;
import com.gym.crm.rest.dto.request.ChangeLoginRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/login")
@Tag(name = "Authentication")
public class AuthenticationRestController {

    private final GymCrmFacade facade;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Authenticate a trainee or trainer")
    public void login(
            @Parameter(required = true) @RequestParam final String username,
            @Parameter(required = true) @RequestParam final String password) {
        log.info("REST GET /api/login for username={}", username);
        if (!facade.authenticateTrainee(username, password) && !facade.authenticateTrainer(username, password)) {
            throw new AuthenticationException("Invalid username or password");
        }
    }

    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Change the password for a trainee or trainer")
    public void changeLogin(@RequestBody final ChangeLoginRequest request) {
        if (request == null) {
            throw new InvalidInputException("request body must not be null");
        }
        log.info("REST PUT /api/login password change for username={}", request.username());
        if (facade.authenticateTrainee(request.username(), request.oldPassword())) {
            facade.changeTraineePassword(request.username(), request.oldPassword(), request.newPassword());
            return;
        }
        if (facade.authenticateTrainer(request.username(), request.oldPassword())) {
            facade.changeTrainerPassword(request.username(), request.oldPassword(), request.newPassword());
            return;
        }
        throw new AuthenticationException("Invalid username or password");
    }
}
