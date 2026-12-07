package com.example.auth.controller;

import com.example.auth.audit.AuditEvent.Action;
import com.example.auth.audit.AuditService;
import com.example.auth.exception.EmailTakenException;
import com.example.auth.exception.InvalidCredentialsException;
import com.example.auth.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests the API without a database: UserService is replaced by a mock. */
@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private AuditService audit;

    private static MockHttpServletRequestBuilder form(String path, String email, String password) {
        return post(path)
                .header("X-Auth-Request", "1")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("email", email)
                .param("password", password);
    }

    @Test
    void registerStartsSessionAndMeReturnsEmail() throws Exception {
        MockHttpSession session = (MockHttpSession) mvc.perform(form("/api/register", " Ann@Example.com ", "password123"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("ann@example.com"))
                .andExpect(header().string("Cache-Control", "no-store"))
                .andReturn().getRequest().getSession();

        mvc.perform(get("/api/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ann@example.com"));

        verify(userService).register("ann@example.com", "password123");
    }

    @Test
    void registerExistingEmailIsConflict() throws Exception {
        doThrow(new EmailTakenException()).when(userService).register(anyString(), anyString());

        mvc.perform(form("/api/register", "ann@example.com", "password123"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("An account already exists for this email."));
    }

    @Test
    void wrongPasswordIsUnauthorized() throws Exception {
        doThrow(new InvalidCredentialsException()).when(userService).authenticate("ann@example.com", "wrong-pass");

        mvc.perform(form("/api/login", "ann@example.com", "wrong-pass"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Email or password is incorrect."));
    }

    @Test
    void invalidInputIsRejectedBeforeTheDatabase() throws Exception {
        mvc.perform(form("/api/register", "not-an-email", "short"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Enter a valid email and a password of 8 to 128 characters."));

        verify(userService, never()).register(anyString(), anyString());
    }

    @Test
    void postWithoutAuthHeaderIsForbidden() throws Exception {
        mvc.perform(post("/api/logout"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Missing request header."));
    }

    @Test
    void jsonBodyIsUnsupportedMediaType() throws Exception {
        mvc.perform(post("/api/login").header("X-Auth-Request", "1")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.message").value("Send URL-encoded form data."));
    }

    @Test
    void meWithoutSessionIsUnauthorized() throws Exception {
        mvc.perform(get("/api/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logoutEndsSession() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(AuthController.SESSION_EMAIL, "ann@example.com");

        mvc.perform(post("/api/logout").header("X-Auth-Request", "1").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Signed out."));

        org.junit.jupiter.api.Assertions.assertTrue(session.isInvalid());
        verify(audit).record(Action.LOGGED_OUT, "ann@example.com", "ann@example.com");
    }
}
