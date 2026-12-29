package com.gym.crm.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.crm.facade.GymCrmFacade;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.Training;
import com.gym.crm.model.TrainingType;
import com.gym.crm.model.User;
import com.gym.crm.rest.dto.request.ActivationRequest;
import com.gym.crm.rest.dto.request.ChangeLoginRequest;
import com.gym.crm.rest.dto.request.TraineeProfileUpdateRequest;
import com.gym.crm.rest.dto.request.TraineeRegistrationRequest;
import com.gym.crm.rest.dto.request.TrainerUsernameRequest;
import com.gym.crm.rest.dto.request.TrainingCreationRequest;
import com.gym.crm.rest.dto.request.TrainerProfileUpdateRequest;
import com.gym.crm.rest.dto.request.TrainerRegistrationRequest;
import com.gym.crm.rest.dto.request.UpdateTraineeTrainersRequest;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class RestControllersTest {

    private final GymCrmFacade facade = org.mockito.Mockito.mock(GymCrmFacade.class);
    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(
                        new TraineeRestController(facade),
                        new TrainerRestController(facade),
                        new AuthenticationRestController(facade),
                        new TrainingRestController(facade),
                        new TrainingTypeRestController(facade))
                .setControllerAdvice(new RestExceptionHandler())
                .build();
    }

    @Test
    void traineeRegistrationReturnsGeneratedCredentials() throws Exception {
        final var trainee = new Trainee();
        final var user = new User();
        user.setUsername("john.smith");
        user.setInitialPassword("generated-password");
        trainee.setUser(user);
        when(facade.createTrainee(eq("John"), eq("Smith"), eq(LocalDate.of(2000, 1, 1)), eq("Kyiv")))
                .thenReturn(trainee);

        final var response = mockMvc.perform(post("/api/trainees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TraineeRegistrationRequest(
                                "John", "Smith", LocalDate.of(2000, 1, 1), "Kyiv"))))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        final var body = objectMapper.readTree(response);
        assertEquals("john.smith", body.get("username").asText());
        assertEquals("generated-password", body.get("password").asText());
    }

    @Test
    void trainerRegistrationResolvesSpecializationName() throws Exception {
        final var trainer = new Trainer();
        final var user = new User();
        user.setUsername("anna.brown");
        user.setInitialPassword("generated-password");
        trainer.setUser(user);
        when(facade.createTrainer(eq("Anna"), eq("Brown"), any(TrainingType.class))).thenReturn(trainer);

        final var response = mockMvc.perform(post("/api/trainers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new TrainerRegistrationRequest("Anna", "Brown", "Fitness"))))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        final var body = objectMapper.readTree(response);
        assertEquals("anna.brown", body.get("username").asText());
        assertEquals("generated-password", body.get("password").asText());
        verify(facade).createTrainer(eq("Anna"), eq("Brown"), any(TrainingType.class));
    }

    @Test
    void loginAcceptsTrainerCredentials() throws Exception {
        when(facade.authenticateTrainee("anna.brown", "secret")).thenReturn(false);
        when(facade.authenticateTrainer("anna.brown", "secret")).thenReturn(true);

        mockMvc.perform(get("/api/login").param("username", "anna.brown").param("password", "secret"))
                .andExpect(status().isOk());
    }

    @Test
    void passwordChangeUsesAuthenticatedTraineeAccount() throws Exception {
        when(facade.authenticateTrainee("john.smith", "old")).thenReturn(true);

        mockMvc.perform(put("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ChangeLoginRequest("john.smith", "old", "new"))))
                .andExpect(status().isOk());

        verify(facade).changeTraineePassword("john.smith", "old", "new");
    }

    @Test
    void loginRejectsInvalidCredentials() throws Exception {
        when(facade.authenticateTrainee("john.smith", "bad")).thenReturn(false);
        when(facade.authenticateTrainer("john.smith", "bad")).thenReturn(false);

        final var response = mockMvc.perform(get("/api/login").param("username", "john.smith").param("password", "bad"))
                .andExpect(status().isUnauthorized())
                .andReturn()
                .getResponse()
                .getContentAsString();
        assertEquals("Invalid username or password", objectMapper.readTree(response).get("message").asText());
    }

    @Test
    void loginRequiresUsernameAndPassword() throws Exception {
        mockMvc.perform(get("/api/login").param("username", "john.smith"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void traineeProfileReturnsTrainerSummary() throws Exception {
        final var trainee = trainee("john.smith", "John", "Smith");
        trainee.getTrainers().add(trainer("anna.brown", "Anna", "Brown", "Yoga"));
        when(facade.getTrainee("john.smith", "secret")).thenReturn(trainee);

        final var response = mockMvc.perform(get("/api/trainees/profile")
                        .param("username", "john.smith")
                        .header(HttpHeaders.AUTHORIZATION, basic("john.smith", "secret")))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        final var body = objectMapper.readTree(response);
        assertEquals("John", body.get("firstName").asText());
        assertEquals("Yoga", body.get("trainers").get(0).get("specialization").asText());
    }

    @Test
    void protectedProfileRejectsMissingBasicCredentials() throws Exception {
        final var response = mockMvc.perform(get("/api/trainees/profile").param("username", "john.smith"))
                .andExpect(status().isUnauthorized())
                .andReturn()
                .getResponse();
        assertEquals("Basic realm=\"Gym CRM\"", response.getHeader(HttpHeaders.WWW_AUTHENTICATE));
    }

    @Test
    void traineeProfileUpdateAppliesActiveState() throws Exception {
        final var trainee = trainee("john.smith", "John", "Smith");
        trainee.getUser().setActive(false);
        when(facade.updateTraineeProfile(
                "john.smith", "secret", "John", "Smith", null, "Kyiv", false))
                .thenReturn(trainee);

        final var request = new TraineeProfileUpdateRequest("john.smith", "John", "Smith", null, "Kyiv", false);
        final var response = mockMvc.perform(put("/api/trainees/profile")
                        .header(HttpHeaders.AUTHORIZATION, basic("john.smith", "secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        final var body = objectMapper.readTree(response);
        assertEquals("john.smith", body.get("username").asText());
        assertEquals(false, body.get("isActive").asBoolean());
    }

    @Test
    void traineeProfileCanBeDeleted() throws Exception {
        mockMvc.perform(delete("/api/trainees/profile")
                        .param("username", "john.smith")
                        .header(HttpHeaders.AUTHORIZATION, basic("john.smith", "secret")))
                .andExpect(status().isOk());

        verify(facade).deleteTrainee("john.smith", "secret");
    }

    @Test
    void trainerProfileReturnsAssignedTrainees() throws Exception {
        final var trainer = trainer("anna.brown", "Anna", "Brown", "Yoga");
        trainer.getTrainees().add(trainee("john.smith", "John", "Smith"));
        when(facade.getTrainer("anna.brown", "secret")).thenReturn(trainer);

        final var response = mockMvc.perform(get("/api/trainers/profile")
                        .param("username", "anna.brown")
                        .header(HttpHeaders.AUTHORIZATION, basic("anna.brown", "secret")))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        final var body = objectMapper.readTree(response);
        assertEquals("Yoga", body.get("specialization").asText());
        assertEquals("john.smith", body.get("trainees").get(0).get("username").asText());
    }

    @Test
    void trainerProfileUpdateChangesActiveStateWithoutChangingSpecialization() throws Exception {
        final var trainer = trainer("anna.brown", "Anna", "Brown", "Yoga");
        trainer.getUser().setActive(false);
        when(facade.updateTrainerProfile("anna.brown", "secret", "Anna", "Brown", false)).thenReturn(trainer);

        final var response = mockMvc.perform(put("/api/trainers/profile")
                        .header(HttpHeaders.AUTHORIZATION, basic("anna.brown", "secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new TrainerProfileUpdateRequest("anna.brown", "Anna", "Brown", "Yoga", false))))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        final var body = objectMapper.readTree(response);
        assertEquals("Yoga", body.get("specialization").asText());
        assertEquals(false, body.get("isActive").asBoolean());
    }

    @Test
    void notAssignedTrainerResponseIncludesSpecialization() throws Exception {
        when(facade.getNotAssignedTrainers("john.smith", "secret"))
                .thenReturn(List.of(trainer("anna.brown", "Anna", "Brown", "Yoga")));

        final var response = mockMvc.perform(get("/api/trainees/not-assigned-trainers")
                        .param("username", "john.smith")
                        .header(HttpHeaders.AUTHORIZATION, basic("john.smith", "secret")))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        assertEquals("Yoga", objectMapper.readTree(response).get(0).get("specialization").asText());
    }

    @Test
    void updateTraineeTrainerListReturnsTrainerDetails() throws Exception {
        final var trainee = trainee("john.smith", "John", "Smith");
        trainee.getTrainers().add(trainer("anna.brown", "Anna", "Brown", "Yoga"));
        when(facade.updateTraineeTrainers("john.smith", "secret", List.of("anna.brown"))).thenReturn(trainee);

        final var request = new UpdateTraineeTrainersRequest(
                "john.smith", List.of(new TrainerUsernameRequest("anna.brown")));
        final var response = mockMvc.perform(put("/api/trainees/trainers")
                        .header(HttpHeaders.AUTHORIZATION, basic("john.smith", "secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        assertEquals(
                "anna.brown",
                objectMapper.readTree(response).get("trainers").get(0).get("username").asText());
    }

    @Test
    void traineeTrainingsListIncludesTrainerAndType() throws Exception {
        final var training = training(
                "Morning Yoga", LocalDate.of(2025, 2, 1), 45,
                trainer("anna.brown", "Anna", "Brown", "Yoga"), trainee("john.smith", "John", "Smith"));
        when(facade.getTraineeTrainings(
                        "john.smith", "secret", LocalDate.of(2025, 1, 1), LocalDate.of(2025, 3, 1), "Anna", "Yoga"))
                .thenReturn(List.of(training));

        final var response = mockMvc.perform(get("/api/trainees/trainings")
                        .param("username", "john.smith")
                        .param("periodFrom", "2025-01-01")
                        .param("periodTo", "2025-03-01")
                        .param("trainerName", "Anna")
                        .param("trainingType", "Yoga")
                        .header(HttpHeaders.AUTHORIZATION, basic("john.smith", "secret")))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        final var body = objectMapper.readTree(response).get(0);
        assertEquals("Morning Yoga", body.get("trainingName").asText());
        assertEquals("2025-02-01", body.get("trainingDate").asText());
        assertEquals("Anna Brown", body.get("trainerName").asText());
    }

    @Test
    void trainerTrainingsListIncludesTraineeName() throws Exception {
        final var training = training(
                "Morning Yoga", LocalDate.of(2025, 2, 1), 45,
                trainer("anna.brown", "Anna", "Brown", "Yoga"), trainee("john.smith", "John", "Smith"));
        when(facade.getTrainerTrainings(
                        "anna.brown", "secret", null, null, "John"))
                .thenReturn(List.of(training));

        final var response = mockMvc.perform(get("/api/trainers/trainings")
                        .param("username", "anna.brown")
                        .param("traineeName", "John")
                        .header(HttpHeaders.AUTHORIZATION, basic("anna.brown", "secret")))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        assertEquals("John Smith", objectMapper.readTree(response).get(0).get("traineeName").asText());
    }

    @Test
    void addTrainingUsesAuthenticatedTrainerAndReturnsOk() throws Exception {
        final var date = LocalDate.of(2025, 2, 1);
        when(facade.createTraining("anna.brown", "secret", "john.smith", "Morning Yoga", date, 45))
                .thenReturn(new Training());

        mockMvc.perform(post("/api/trainings")
                        .header(HttpHeaders.AUTHORIZATION, basic("anna.brown", "secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new TrainingCreationRequest("john.smith", "anna.brown", "Morning Yoga", date, 45))))
                .andExpect(status().isOk());

        verify(facade).createTraining("anna.brown", "secret", "john.smith", "Morning Yoga", date, 45);
    }

    @Test
    void patchEndpointsDispatchActivationState() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(
                                "/api/trainees/activation")
                        .header(HttpHeaders.AUTHORIZATION, basic("john.smith", "secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ActivationRequest("john.smith", false))))
                .andExpect(status().isOk());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(
                                "/api/trainers/activation")
                        .header(HttpHeaders.AUTHORIZATION, basic("anna.brown", "secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ActivationRequest("anna.brown", true))))
                .andExpect(status().isOk());

        verify(facade).deactivateTrainee("john.smith", "secret");
        verify(facade).activateTrainer("anna.brown", "secret");
    }

    @Test
    void trainingTypesRequiresValidCredentialsAndReturnsIds() throws Exception {
        when(facade.getTrainingTypes("john.smith", "secret"))
                .thenReturn(List.of(new TrainingType(3L, "Yoga")));

        final var response = mockMvc.perform(get("/api/training-types")
                        .header(HttpHeaders.AUTHORIZATION, basic("john.smith", "secret")))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        final var type = objectMapper.readTree(response).get(0);
        assertEquals("Yoga", type.get("trainingType").asText());
        assertEquals(3L, type.get("trainingTypeId").asLong());
    }

    private static Trainee trainee(final String username, final String firstName, final String lastName) {
        final var trainee = new Trainee();
        trainee.setUser(user(username, firstName, lastName));
        return trainee;
    }

    private static Trainer trainer(
            final String username, final String firstName, final String lastName, final String specialization) {
        final var trainer = new Trainer();
        trainer.setUser(user(username, firstName, lastName));
        trainer.setSpecialization(new TrainingType(specialization));
        return trainer;
    }

    private static User user(final String username, final String firstName, final String lastName) {
        final var user = new User();
        user.setUsername(username);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setActive(true);
        return user;
    }

    private static Training training(
            final String name,
            final LocalDate date,
            final int duration,
            final Trainer trainer,
            final Trainee trainee) {
        final var training = new Training();
        training.setTrainingName(name);
        training.setTrainingDate(date);
        training.setTrainingDuration(duration);
        training.setTrainingType(new TrainingType("Yoga"));
        training.setTrainer(trainer);
        training.setTrainee(trainee);
        return training;
    }

    private static String basic(final String username, final String password) {
        final var encoded = Base64.getEncoder()
                .encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));
        return "Basic " + encoded;
    }
}
