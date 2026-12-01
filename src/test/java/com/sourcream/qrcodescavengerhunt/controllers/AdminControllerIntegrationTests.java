package com.sourcream.qrcodescavengerhunt.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sourcream.qrcodescavengerhunt.TestDataUtil;
import com.sourcream.qrcodescavengerhunt.domain.entities.EventEntity;
import com.sourcream.qrcodescavengerhunt.domain.entities.Role;
import com.sourcream.qrcodescavengerhunt.domain.entities.UserEntity;
import com.sourcream.qrcodescavengerhunt.security.WithMockOidcUser;
import com.sourcream.qrcodescavengerhunt.security.config.TestSecurityConfig;
import com.sourcream.qrcodescavengerhunt.services.EventService;
import com.sourcream.qrcodescavengerhunt.services.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.time.LocalDateTime;

@SpringBootTest
@ExtendWith(SpringExtension.class)
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@AutoConfigureMockMvc
@Import(TestSecurityConfig.class)
public class AdminControllerIntegrationTests {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private final UserService userService;
    private final EventService eventService;

    @Autowired
    public AdminControllerIntegrationTests(MockMvc mockMvc, ObjectMapper objectMapper, UserService userService, EventService eventService) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
        this.userService = userService;
        this.eventService = eventService;
    }

    @Test
    @WithMockOidcUser(email = "john.doe@example.com", name = "John Doe", roles = "ADMIN")
    public void testThatGetDashboardStatsReturnsHttpStatus200() throws Exception {
        UserEntity admin = userService.saveUser(TestDataUtil.createTestUserA());
        userService.saveUser(TestDataUtil.createTestUserB());

        EventEntity activeEvent = TestDataUtil.createTestEventA(admin);
        activeEvent.setStartTime(LocalDateTime.now().minusHours(1).toString());
        activeEvent.setEndTime(LocalDateTime.now().plusHours(1).toString());
        eventService.saveEvent(activeEvent);

        mockMvc.perform(
                MockMvcRequestBuilders.get("/admin/dashboard/stats")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(
                MockMvcResultMatchers.status().isOk()
        );
    }

    @Test
    @WithMockOidcUser(email = "john.doe@example.com", name = "John Doe", roles = "ADMIN")
    public void testThatGetDashboardStatsReturnsCorrectCounts() throws Exception {
        UserEntity admin = userService.saveUser(TestDataUtil.createTestUserA());
        userService.saveUser(TestDataUtil.createTestUserB());

        EventEntity activeEvent = TestDataUtil.createTestEventA(admin);
        activeEvent.setStartTime(LocalDateTime.now().minusHours(1).toString());
        activeEvent.setEndTime(LocalDateTime.now().plusHours(1).toString());
        eventService.saveEvent(activeEvent);

        EventEntity pastEvent = TestDataUtil.createTestEventB(admin);
        pastEvent.setStartTime(LocalDateTime.now().minusHours(3).toString());
        pastEvent.setEndTime(LocalDateTime.now().minusHours(1).toString());
        eventService.saveEvent(pastEvent);

        EventEntity upComingEvent = TestDataUtil.createTestEventC(admin);
        upComingEvent.setStartTime(LocalDateTime.now().plusHours(1).toString());
        upComingEvent.setEndTime(LocalDateTime.now().plusHours(3).toString());
        eventService.saveEvent(upComingEvent);

        mockMvc.perform(
                MockMvcRequestBuilders.get("/admin/dashboard/stats")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.activeEvents").value(1)
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.pastEvents").value(1)
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.registeredUsers").value(2)
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.totalEvents").value(3)
        );
    }

    @Test
    @WithMockOidcUser(email = "john.doe@example.com", name = "John Doe", roles = "ADMIN")
    public void testThatSearchEventsReturnsEvents() throws Exception {
        UserEntity admin = userService.saveUser(TestDataUtil.createTestUserA());
        eventService.saveEvent(TestDataUtil.createTestEventA(admin));

        mockMvc.perform(
                MockMvcRequestBuilders.get("/admin/events")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(
                MockMvcResultMatchers.status().isOk()
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.content").isArray()
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.content.length()").value(1)
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.content[0].eventName").value("Summer Scavenger Hunt")
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.content[0].status").value("ACTIVE")
        );
    }

    @Test
    @WithMockOidcUser(email = "john.doe@example.com", name = "John Doe", roles = "ADMIN")
    public void testThatSearchEventsReturnsMatchingEvents() throws Exception {
        UserEntity admin = userService.saveUser(TestDataUtil.createTestUserA());

        eventService.saveEvent(TestDataUtil.createTestEventA(admin));
        eventService.saveEvent(TestDataUtil.createTestEventB(admin));

        mockMvc.perform(
                MockMvcRequestBuilders.get("/admin/events")
                        .param("search", "Summer")
                        .param("page", "0")
                        .param("size","10")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(
                MockMvcResultMatchers.status().isOk()
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.content.length()").value(1)
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.content[0].eventName").value("Summer Scavenger Hunt")
        );
    }

    @Test
    @WithMockOidcUser(email = "john.doe@example.com", name = "John Doe", roles = "ADMIN")
    public void testThatSearchUsersReturnsUsers() throws Exception {
        userService.saveUser(TestDataUtil.createTestUserA());
        userService.saveUser(TestDataUtil.createTestUserB());

        mockMvc.perform(
                MockMvcRequestBuilders.get("/admin/users")
                        .param("page", "0")
                        .param("size","10")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(
                MockMvcResultMatchers.status().isOk()
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.content").isArray()
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.content.length()").value(2)
        );
    }

    @Test
    @WithMockOidcUser(email = "john.doe@example.com", name = "John Doe", roles = "ADMIN")
    public void testThatSearchUsersReturnsMatchingUsers() throws Exception {
        userService.saveUser(TestDataUtil.createTestUserA());
        userService.saveUser(TestDataUtil.createTestUserB());

        mockMvc.perform(
                MockMvcRequestBuilders.get("/admin/users")
                        .param("search", "jane.smith@example.com")
                        .param("page", "0")
                        .param("size","10")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(
                MockMvcResultMatchers.status().isOk()
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.content").isArray()
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.content.length()").value(1)
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.content[0].fullname").value("Jane Smith")
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.content[0].role").value("ADMIN")
        );
    }

    @Test
    @WithMockOidcUser(email = "john.doe@example.com", name = "John Doe", roles = "ADMIN")
    public void testThatUpdateUserRoleReturnsUpdatedUsers() throws Exception {
        userService.saveUser(TestDataUtil.createTestUserA());
        UserEntity user = userService.saveUser(TestDataUtil.createTestUserB());

        String requestJson = """
                {
                    "role": "CREATOR"
                }
                """;

        mockMvc.perform(
                MockMvcRequestBuilders.patch("/admin/users/" + user.getId() + "/role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
        ).andExpect(
                MockMvcResultMatchers.status().isOk()
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.id").value(user.getId())
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.fullname").value("Jane Smith")
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.role").value("CREATOR")
        );
    }

    @Test
    @WithMockOidcUser(email = "john.doe@example.com", name = "John Doe", roles = "ADMIN")
    public void testThatAdminCannotRemoveOwnAdministratorRole() throws Exception {
        UserEntity admin = TestDataUtil.createTestUserA();
        admin.setRole(Role.ADMIN);
        admin = userService.saveUser(admin);

        String requestJson = """
                {
                    "role": "USER"
                }
                """;

        mockMvc.perform(
                MockMvcRequestBuilders.patch("/admin/users/" + admin.getId() + "/role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
        ).andExpect(
                MockMvcResultMatchers.status().isConflict()
        );
    }

    @Test
    @WithMockOidcUser(email = "john.doe@example.com", name = "John Doe", roles = "USER")
    public void testThatNonAdminCannotAccessDashboardStats() throws Exception {

        mockMvc.perform(
                MockMvcRequestBuilders.get("/admin/dashboard/stats")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(
                MockMvcResultMatchers.status().isForbidden()
        );
    }

    @Test
    @WithMockOidcUser(email = "john.doe@example.com", name = "John Doe", roles = "ADMIN")
    public void testThatUpdateUserRoleReturnsBadRequestWhenRoleIsNull() throws Exception {
        UserEntity admin = userService.saveUser(TestDataUtil.createTestUserA());

        String requestJson = """
                {
                    "role": null
                }
                """;

        mockMvc.perform(
                MockMvcRequestBuilders.patch("/admin/users/" + admin.getId() + "/role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
        ).andExpect(
                MockMvcResultMatchers.status().isBadRequest()
        );
    }
}
