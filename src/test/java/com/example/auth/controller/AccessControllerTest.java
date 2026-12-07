package com.example.auth.controller;

import com.example.auth.audit.AuditRepository;
import com.example.auth.audit.AuditService;
import com.example.auth.authorization.AuthorizationService;
import com.example.auth.authorization.Role;
import com.example.auth.authorization.RoleService;
import com.example.auth.model.User;
import com.example.auth.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccessController.class)
@Import({AuthorizationService.class, RoleService.class, AuditService.class})
class AccessControllerTest {
    private static final String EMAIL = "ann@example.com";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private UserRepository users;

    @MockitoBean
    private AuditRepository events;

    @Test
    void auditRequiresAnAuthenticatedAccountWithPermission() throws Exception {
        mvc.perform(get("/api/audit")).andExpect(status().isUnauthorized());
        account(Role.USER);
        mvc.perform(get("/api/audit").session(session())).andExpect(status().isForbidden());
        verifyNoInteractions(events);
    }

    @Test
    void permissionChangesTakeEffectInTheExistingSession() throws Exception {
        MockHttpSession session = session();
        User user = account(Role.AUDITOR);
        mvc.perform(get("/api/access").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.permissions[0]").value("READ_AUDIT"));

        user.setRole(Role.USER);
        mvc.perform(get("/api/audit").session(session)).andExpect(status().isForbidden());
        verifyNoInteractions(events);
    }

    @Test
    void adminRoleCannotBeGrantedThroughTheApi() throws Exception {
        account(Role.ADMIN);
        mvc.perform(post("/api/admin/roles")
                        .session(session())
                        .header("X-Auth-Request", "1")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("email", "target@example.com")
                        .param("role", "ADMIN"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(events);
    }

    private User account(Role role) {
        User user = new User(EMAIL, new byte[16], new byte[32]);
        user.setRole(role);
        when(users.findById(EMAIL)).thenReturn(Optional.of(user));
        return user;
    }

    private static MockHttpSession session() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(AuthController.SESSION_EMAIL, EMAIL);
        return session;
    }
}
