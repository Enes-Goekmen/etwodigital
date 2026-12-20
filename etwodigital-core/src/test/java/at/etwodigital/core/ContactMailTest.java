package at.etwodigital.core;

import at.etwodigital.core.entity.MailStatus;
import at.etwodigital.core.repository.InquiryRepository;
import at.etwodigital.core.service.ContactMailDelivery;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:contactmail;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1", "spring.mail.username=office@etwodigital.at"})
@ActiveProfiles("local")
@AutoConfigureMockMvc
class ContactMailTest {
    @Autowired MockMvc api;
    @Autowired InquiryRepository inquiries;
    @Autowired ContactMailDelivery delivery;
    @MockitoBean JavaMailSender mailSender;
    final List<MimeMessage> sent = new ArrayList<>();

    @BeforeEach void setup() {
        inquiries.deleteAll();
        sent.clear();
        when(mailSender.createMimeMessage()).thenAnswer(call -> new MimeMessage(Session.getInstance(new Properties())));
        doAnswer(call -> { MimeMessage message = call.getArgument(0); message.saveChanges(); sent.add(message); return null; }).when(mailSender).send(any(MimeMessage.class));
    }

    private void submit(String email) throws Exception {
        api.perform(post("/api/contact").with(csrf()).contentType("application/json").content("""
            {"contact":"Test <b>Name</b>","email":"%s","notes":"<script>unsafe</script>\\nProjekt","consent":true}
            """.formatted(email)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.id").isNumber());
    }

    @Test void savesBeforeSendingAndSendsBothMessagesExactlyOnce() throws Exception {
        submit("customer@example.org");
        var saved = inquiries.findAll().getFirst();
        assertEquals(MailStatus.PENDING, saved.officeMailStatus);
        assertEquals(MailStatus.PENDING, saved.confirmationMailStatus);
        verify(mailSender, never()).send(any(MimeMessage.class));
        delivery.deliverPending();
        delivery.deliverPending();
        assertEquals(2, sent.size());
        var office = sent.getFirst();
        var confirmation = sent.getLast();
        assertEquals("office@etwodigital.at", ((InternetAddress) office.getFrom()[0]).getAddress());
        assertEquals("office@etwodigital.at", ((InternetAddress) office.getAllRecipients()[0]).getAddress());
        assertEquals("customer@example.org", ((InternetAddress) office.getReplyTo()[0]).getAddress());
        assertEquals("customer@example.org", ((InternetAddress) confirmation.getAllRecipients()[0]).getAddress());
        assertEquals("office@etwodigital.at", ((InternetAddress) confirmation.getReplyTo()[0]).getAddress());
        assertTrue(text(office, "text/html").contains("&lt;script&gt;unsafe&lt;/script&gt;"));
        assertFalse(text(office, "text/html").contains("<script>"));
        assertTrue(org.springframework.web.util.HtmlUtils.htmlUnescape(text(confirmation, "text/html")).contains("Danke für dein Vertrauen!"));
        assertTrue(text(confirmation, "text/plain").contains("Deine Anfragenummer"));
        assertFalse(text(confirmation, "text/plain").contains("unsafe"));
        api.perform(get("/api/inquiry")).andExpect(status().isUnauthorized());
        api.perform(get("/api/inquiry").with(user("staff").roles("ADMIN")))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].officeMailStatus").value("SENT"))
            .andExpect(jsonPath("$[0].confirmationMailStatus").value("SENT"));
        api.perform(put("/api/inquiry/"+saved.id).with(user("staff").roles("ADMIN")).with(csrf())
            .contentType("application/json").content("""
            {"contact":"Test","email":"changed@example.org","notes":"Projekt","status":"Kontaktiert","officeMailStatus":"FAILED"}
            """)) .andExpect(status().isOk());
        var edited = inquiries.findById(saved.id).orElseThrow();
        assertEquals(MailStatus.SENT, edited.officeMailStatus);
        assertEquals(MailStatus.SENT, edited.confirmationMailStatus);
        assertEquals("customer@example.org", edited.submissionEmail);
    }

    @Test void failureDoesNotLoseInquiryOrBlockOtherEmail() throws Exception {
        submit("failure@example.org");
        doAnswer(call -> {
            MimeMessage message = call.getArgument(0);
            if (message.getSubject().startsWith("Neue Kontaktanfrage")) throw new MailSendException("test failure");
            message.saveChanges();
            sent.add(message);
            return null;
        }).when(mailSender).send(any(MimeMessage.class));
        delivery.deliverPending();
        delivery.deliverPending();
        var saved = inquiries.findAll().getFirst();
        assertEquals(MailStatus.FAILED, saved.officeMailStatus);
        assertEquals(MailStatus.SENT, saved.confirmationMailStatus);
        assertEquals(1, sent.size());
    }

    @Test void rejectsSpamAndLimitsRecipient() throws Exception {
        api.perform(post("/api/contact").with(csrf()).contentType("application/json").content("""
            {"contact":"Bot","email":"spam@example.org","notes":"Test","consent":true,"websiteUrl":"spam"}
            """)).andExpect(status().isBadRequest());
        api.perform(post("/api/contact").with(csrf()).contentType("application/json").content("""
            {"contact":"Test","email":"spam@example.org","notes":"Test","consent":false}
            """)).andExpect(status().isBadRequest());
        assertEquals(0, inquiries.count());
        for (int i=0;i<3;i++) submit("limited@example.org");
        api.perform(post("/api/contact").with(csrf()).contentType("application/json").content("""
            {"contact":"Test","email":"LIMITED@example.org","notes":"Test","consent":true}
            """)).andExpect(status().isTooManyRequests());
        assertEquals(3, inquiries.count());
    }

    private static String text(Part part, String type) throws Exception {
        if (part.isMimeType(type)) return (String) part.getContent();
        if (part.getContent() instanceof Multipart multipart) {
            for (int i=0;i<multipart.getCount();i++) {
                String found = text(multipart.getBodyPart(i), type);
                if (!found.isEmpty()) return found;
            }
        }
        return "";
    }
}
