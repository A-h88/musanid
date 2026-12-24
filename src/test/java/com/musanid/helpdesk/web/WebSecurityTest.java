package com.musanid.helpdesk.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Role-based access to web pages and the login form. Owner: Ahmed Al-Shareef. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WebSecurityTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void loginWithCorrectPasswordWorks() throws Exception {
        mvc.perform(formLogin().user("employee@musanid.local").password("Employee123"))
                .andExpect(authenticated());
    }

    @Test
    void loginWithWrongPasswordFails() throws Exception {
        mvc.perform(formLogin().user("employee@musanid.local").password("nope"))
                .andExpect(unauthenticated());
    }

    @Test
    void pagesRedirectToLoginWhenNotLoggedIn() throws Exception {
        mvc.perform(get("/tickets")).andExpect(status().is3xxRedirection());
    }

    @Test
    void employeeCannotOpenAdminDashboard() throws Exception {
        mvc.perform(get("/admin/dashboard").with(user("employee@musanid.local").roles("EMPLOYEE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void employeeCannotOpenTechnicianQueue() throws Exception {
        mvc.perform(get("/tech/queue").with(user("employee@musanid.local").roles("EMPLOYEE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanOpenDashboard() throws Exception {
        mvc.perform(get("/admin/dashboard").with(user("admin@musanid.local").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void webFormWithoutCsrfTokenIsRejected() throws Exception {
        mvc.perform(post("/tickets").with(user("employee@musanid.local").roles("EMPLOYEE"))
                        .param("title", "Printer jam").param("description", "Paper jam on floor 2"))
                .andExpect(status().isForbidden());
    }

    @Test
    void invalidWebFormShowsFormAgain() throws Exception {
        mvc.perform(post("/tickets").with(user("employee@musanid.local").roles("EMPLOYEE")).with(csrf())
                        .param("title", "Hi").param("description", "").param("affectedUsers", "1"))
                .andExpect(status().isOk());
    }

    @Test
    void validWebFormCreatesTicketAndRedirects() throws Exception {
        mvc.perform(post("/tickets").with(user("employee@musanid.local").roles("EMPLOYEE")).with(csrf())
                        .param("title", "Printer jam floor 2")
                        .param("description", "The printer has a paper jam and does not print")
                        .param("affectedUsers", "1"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void homeRedirectsTechnicianToQueue() throws Exception {
        mvc.perform(get("/").with(user("tech@musanid.local").roles("TECHNICIAN")))
                .andExpect(redirectedUrl("/tech/queue"));
    }
}
