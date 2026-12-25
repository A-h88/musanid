package com.musanid.helpdesk.web.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests: REST API + security + service + H2 database together.
 * Uses the demo users created by DataSeeder.
 * Owner: Osama Al-Harbi (testing).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TicketApiIntegrationTest {

    private static final String EMPLOYEE = "employee@musanid.local";
    private static final String TECH = "tech@musanid.local";

    @Autowired
    private MockMvc mvc;

    private Long createTicket(String json) throws Exception {
        MvcResult r = mvc.perform(post("/api/tickets").with(httpBasic(EMPLOYEE, "Employee123"))
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn();
        String body = r.getResponse().getContentAsString();
        return Long.valueOf(body.replaceAll(".*?\"id\":(\\d+).*", "$1"));
    }

    @Test
    void createTicketIsClassifiedAndSaved() throws Exception {
        mvc.perform(post("/api/tickets").with(httpBasic(EMPLOYEE, "Employee123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Printer paper jam\",\"description\":\"The printer on floor 2 has a paper jam\",\"affectedUsers\":1}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/tickets/")))
                .andExpect(jsonPath("$.category", is("PRINTER")))
                .andExpect(jsonPath("$.status", is("OPEN")));
    }

    @Test
    void invalidTicketReturns400WithFieldErrors() throws Exception {
        mvc.perform(post("/api/tickets").with(httpBasic(EMPLOYEE, "Employee123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Hi\",\"description\":\"\",\"affectedUsers\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title").exists())
                .andExpect(jsonPath("$.fieldErrors.description").exists())
                .andExpect(jsonPath("$.fieldErrors.affectedUsers").exists());
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        mvc.perform(post("/api/tickets").with(httpBasic(EMPLOYEE, "Employee123"))
                        .contentType(MediaType.APPLICATION_JSON).content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Malformed JSON request")));
    }

    @Test
    void anonymousUserGets401() throws Exception {
        mvc.perform(get("/api/tickets")).andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordGets401() throws Exception {
        mvc.perform(get("/api/tickets").with(httpBasic(EMPLOYEE, "wrong")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void employeeCannotReadStats() throws Exception {
        mvc.perform(get("/api/stats").with(httpBasic(EMPLOYEE, "Employee123")))
                .andExpect(status().isForbidden());
    }

    @Test
    void unknownTicketReturns404() throws Exception {
        mvc.perform(get("/api/tickets/999999").with(httpBasic(TECH, "Tech12345")))
                .andExpect(status().isNotFound());
    }

    @Test
    void illegalStatusChangeReturns409() throws Exception {
        Long id = createTicket("{\"title\":\"Monitor no signal\",\"description\":\"My monitor shows no signal\",\"affectedUsers\":1}");
        mvc.perform(patch("/api/tickets/" + id + "/status").with(httpBasic(TECH, "Tech12345"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"RESOLVED\",\"note\":\"fixed\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void classifyPreviewReturnsCategoryAndPriority() throws Exception {
        mvc.perform(post("/api/classify").with(httpBasic(EMPLOYEE, "Employee123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"I forgot my password\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category", is("ACCOUNT")))
                .andExpect(jsonPath("$.suggestedArticles[0]", is("Reset your password")));
    }
}
