package org.example.commonwealth.controller;

import org.example.commonwealth.config.AuthConfig;
import org.example.commonwealth.config.JwtAuthenticationFilter;
import org.example.commonwealth.config.SecurityConfig;
import org.example.commonwealth.repository.UserRepository;
import org.example.commonwealth.service.ApartmentService;
import org.example.commonwealth.service.PaymentService;
import org.example.commonwealth.service.UserService;
import org.example.commonwealth.service.auth.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// uprawnienia i walidacja na poziomie endpointów, bez bazy
@WebMvcTest({ApartmentController.class, PaymentController.class, UserController.class})
@Import({SecurityConfig.class, AuthConfig.class, JwtAuthenticationFilter.class})
class AccessTest {

    @Autowired private MockMvc mockMvc;

    @MockitoBean private ApartmentService apartmentService;
    @MockitoBean private PaymentService paymentService;
    @MockitoBean private UserService userService;
    @MockitoBean private JwtService jwtService;
    @MockitoBean private UserRepository userRepository;

    @Test
    void notLoggedInUserGets401() throws Exception {
        mockMvc.perform(get("/apartments")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void tenantCannotChangeApartmentOwner() throws Exception {
        mockMvc.perform(patch("/apartments/1/owner").param("ownerId", "2")).andExpect(status().isForbidden());
        verifyNoInteractions(apartmentService);
    }

    @Test
    @WithMockUser(roles = "USER")
    void tenantCannotCreatePayment() throws Exception {
        mockMvc.perform(post("/payments").contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isForbidden());
        verifyNoInteractions(paymentService);
    }

    @Test
    @WithMockUser(roles = {"USER", "ADMIN"})
    void invalidPasswordReturnsMessageForField() throws Exception {
        String user = """
                {"name": "Jan", "surname": "Nowak", "email": "jan@example.com", "phone": "500100200", "password": "abc"}
                """;

        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(user))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").value("Hasło musi mieć od 8 do 20 znaków."));
        verifyNoInteractions(userService);
    }
}
