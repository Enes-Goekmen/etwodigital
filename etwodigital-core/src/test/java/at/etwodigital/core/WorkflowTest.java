package at.etwodigital.core;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import at.etwodigital.core.service.MonthlyService;
import java.time.YearMonth;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1", "spring.mail.host=smtp.world4you.com", "spring.mail.port=587", "spring.mail.username=office@etwodigital.at", "spring.mail.password=test-only"})
@ActiveProfiles("local")
@AutoConfigureMockMvc
class WorkflowTest {
    @Autowired MockMvc api;
    @Autowired MonthlyService monthly;
    @Autowired JavaMailSenderImpl smtp;
    MockHttpSession session = new MockHttpSession();

    @Test void smtpSettings() {
        assertEquals("smtp.world4you.com", smtp.getHost());
        assertEquals(587, smtp.getPort());
        assertEquals("office@etwodigital.at", smtp.getUsername());
        assertEquals("true", smtp.getJavaMailProperties().getProperty("mail.smtp.auth"));
        assertEquals("true", smtp.getJavaMailProperties().getProperty("mail.smtp.starttls.enable"));
        assertEquals("true", smtp.getJavaMailProperties().getProperty("mail.smtp.starttls.required"));
        assertEquals("true", smtp.getJavaMailProperties().getProperty("mail.smtp.ssl.checkserveridentity"));
        assertEquals("5000", smtp.getJavaMailProperties().getProperty("mail.smtp.connectiontimeout"));
    }

    void create(String path, String json) throws Exception {
        api.perform(post("/api/"+path).session(session).with(csrf()).contentType("application/json").content(json))
           .andExpect(status().isOk());
    }

    @Test void frontendRoutes() throws Exception {
        for (String path : new String[]{"/", "/impressum", "/datenschutz", "/login", "/admin/dashboard"}) {
            api.perform(get(path)).andExpect(status().isOk()).andExpect(forwardedUrl("/index.html"));
        }
        api.perform(get("/api/inquiry")).andExpect(status().isUnauthorized());
    }

    @Test void profile() throws Exception {
        api.perform(post("/api/login").session(session).with(csrf()).param("username","ERaY").param("password","test1234"))
            .andExpect(status().isNoContent());
        api.perform(get("/api/profile").session(session)).andExpect(jsonPath("$.firstName").value("Eray"))
            .andExpect(jsonPath("$.lastName").value("Öztürk"));
        String change = """
            {"firstName":"E.","lastName":"Öztürk","currentPassword":"%s","newPassword":"Neu1234!"}
            """;
        api.perform(put("/api/profile").session(session).with(csrf()).contentType("application/json")
            .content(change.formatted("falsch"))).andExpect(status().isBadRequest());
        api.perform(put("/api/profile").session(session).with(csrf()).contentType("application/json")
            .content(change.formatted("test1234").replace("Neu1234!", "Neu1234"))).andExpect(status().isBadRequest());
        api.perform(put("/api/profile").session(session).with(csrf()).contentType("application/json")
            .content(change.formatted("test1234"))).andExpect(status().isOk()).andExpect(jsonPath("$.firstName").value("E."));
        api.perform(post("/api/login").with(csrf()).param("username","eray").param("password","test1234"))
            .andExpect(status().isUnauthorized());
        api.perform(post("/api/login").with(csrf()).param("username","eray").param("password","Neu1234!"))
            .andExpect(status().isNoContent());
    }

    @Test void workflow() throws Exception {
        api.perform(get("/api/customer")).andExpect(status().isUnauthorized());
        create("contact","""
          {"contact":"Test","email":"a@example.org","notes":"Website","consent":true}
          """);
        api.perform(post("/api/login").session(session).with(csrf()).param("username","Enes").param("password","test1234"))
           .andExpect(status().isNoContent());
        api.perform(get("/api/profile").session(session)).andExpect(jsonPath("$.lastName").value("Gökmen"));
        create("inquiry/1/convert","{}");
        create("inquiry/1/convert","{}");
        api.perform(get("/api/customer").session(session)).andExpect(jsonPath("$.length()").value(1));
        create("infrastructure","""
          {"title":"Hetzner","amount":40,"cycle":"Monatlich","mode":"Gleichmäßig","startDate":"2026-01-01"}
          """);
        for (int i=1;i<=6;i++) {
            if (i>1) create("customer","""
              {"company":"Test %d","status":"Aktiv"}
              """.formatted(i));
            create("assignment","""
              {"infrastructureId":1,"customerId":%d,"startDate":"2026-0%d-01"}
              """.formatted(i,i==6?2:1));
        }
        create("contract","""
          {"customerId":1,"title":"Domain","amount":24,"category":"Domain","cycle":"Jährlich","startDate":"2026-01-01"}
          """);
        api.perform(get("/api/dashboard/2026-01").session(session)).andExpect(status().isOk())
            .andExpect(jsonPath("$['1'].costs").value(800)).andExpect(jsonPath("$['1'].recurring").value(200));
        var feb = monthly.calculate(YearMonth.of(2026,2));
        assertEquals(4000,feb.values().stream().mapToLong(t -> t.costs).sum());
        assertEquals(667,feb.get(1L).costs);
        create("expense","""
          {"title":"Agenturabo","category":"Software","amount":10,"cycle":"Monatlich","startDate":"2026-03-01"}
          """);
        create("infrastructure","""
          {"title":"Server","amount":30,"cycle":"Monatlich","mode":"Gleichmäßig","startDate":"2026-04-01"}
          """);
        create("assignment","""
          {"infrastructureId":2,"customerId":1,"startDate":"2026-04-11"}
          """);
        api.perform(get("/api/dashboard/2026-03").session(session)).andExpect(status().isOk())
            .andExpect(jsonPath("$['0'].costs").value(1000))
            .andExpect(jsonPath("$['0'].items[0].title").value("Agenturabo"));
        var agency = monthly.calculate(YearMonth.of(2026,4)).get(0L);
        assertEquals(2000,agency.costs);
        assertEquals("10 Tage ohne Zuordnung",agency.items.get(1).reason());
        assertEquals(1000,agency.items.get(1).cents());
    }
}
