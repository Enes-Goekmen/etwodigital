package at.etwodigital.core.service;

import at.etwodigital.core.entity.Inquiry;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

@Service
public class EmailService {
    private final ObjectProvider<JavaMailSender> sender;
    private final String from;
    private final String office;

    public EmailService(ObjectProvider<JavaMailSender> sender,
                        @Value("${spring.mail.username:}") String from,
                        @Value("${app.contact.mail.office-address:office@etwodigital.at}") String office) {
        this.sender = sender;
        this.from = from;
        this.office = office;
    }

    public boolean configured() {
        return !from.isBlank() && sender.getIfAvailable() != null;
    }

    public static String validateAddress(String value) {
        try {
            if (value == null || value.chars().anyMatch(Character::isISOControl)) throw new IllegalArgumentException();
            var address = new InternetAddress(value.strip(), true);
            address.validate();
            if (address.isGroup() || address.getPersonal() != null || !value.strip().equals(address.getAddress())) throw new IllegalArgumentException();
            return address.getAddress();
        } catch (MessagingException | IllegalArgumentException ex) {
            throw new IllegalArgumentException("Bitte eine gültige E-Mail-Adresse eingeben.");
        }
    }

    public void sendConfirmation(Inquiry inquiry) throws MessagingException, UnsupportedEncodingException {
        String plain = "Hallo!\n\nVielen Dank für deine Anfrage bei E2 Digital. Wir haben deine Nachricht erhalten und melden uns persönlich bei dir, sobald wir sie geprüft haben.\n\nDeine Anfragenummer: #"
            + inquiry.id + "\n\nWenn du noch etwas ergänzen möchtest, antworte einfach auf diese E-Mail.\n\nLiebe Grüße\nDein E2 Digital Team\nhttps://etwodigital.at\n"
            + office + "\n\nDies ist eine automatische Empfangsbestätigung. Falls du keine Anfrage gestellt hast, kannst du diese Nachricht ignorieren.";
        String body = """
            <p style="margin:0 0 16px;color:#40516b;font-size:16px;line-height:1.7">Hallo!</p>
            <p style="margin:0 0 22px;color:#40516b;font-size:16px;line-height:1.7">Vielen Dank für deine Anfrage bei E2 Digital. Wir haben deine Nachricht erhalten und melden uns persönlich bei dir, sobald wir sie geprüft haben.</p>
            <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="background:#eff6ff;border:1px solid #d6e5ff;border-radius:12px">
              <tr><td style="padding:18px 22px"><span style="font-size:12px;color:#526681">DEINE ANFRAGENUMMER</span><br><strong style="font-size:22px;color:#1747b9">#%d</strong></td></tr>
            </table>
            <p style="margin:24px 0;color:#40516b;font-size:16px;line-height:1.7">Du möchtest noch etwas ergänzen? Antworte einfach auf diese E-Mail.</p>
            <p style="margin:0;color:#17233b;font-size:16px;line-height:1.6">Liebe Grüße,<br><strong>Dein E2 Digital Team</strong></p>
            """.formatted(inquiry.id);
        send(inquiry.submissionEmail, office, "Danke für deine Anfrage | E2 Digital", plain,
            layout("Anfrage erhalten", "Danke für dein Vertrauen!", body,
                "Dies ist eine automatische Empfangsbestätigung. Falls du keine Anfrage gestellt hast, kannst du diese Nachricht ignorieren."));
    }

    public void sendOffice(Inquiry inquiry) throws MessagingException, UnsupportedEncodingException {
        String[][] fields = {
            {"Name", inquiry.contact}, {"Unternehmen", inquiry.company}, {"E-Mail", inquiry.submissionEmail},
            {"Telefon", inquiry.phone}, {"Leistungen", inquiry.interests}, {"Budget", inquiry.budget}, {"Nachricht", inquiry.notes}
        };
        StringBuilder plain = new StringBuilder("Neue Kontaktanfrage #" + inquiry.id + "\n\n");
        StringBuilder body = new StringBuilder("<table role=\"presentation\" width=\"100%\" cellspacing=\"0\" cellpadding=\"0\">");
        for (String[] field : fields) {
            String value = field[1] == null || field[1].isBlank() ? "–" : field[1];
            plain.append(field[0]).append(": ").append(value).append("\n\n");
            body.append("<tr><td style=\"padding:12px 0;border-bottom:1px solid #e1e9f4;color:#536783;font-size:13px;font-weight:bold\">")
                .append(field[0]).append("<br><span style=\"display:block;margin-top:5px;font-weight:normal;color:#17233b;font-size:15px;line-height:1.6;overflow-wrap:anywhere;word-break:break-word\">")
                .append(escape(value).replace("\r\n", "\n").replace("\r", "\n").replace("\n", "<br>"))
                .append("</span></td></tr>");
        }
        body.append("</table><p style=\"margin:24px 0 0\"><a href=\"https://etwodigital.at/admin/inquiry\" style=\"display:inline-block;background:#2458df;color:#fff;text-decoration:none;padding:14px 22px;border-radius:8px;font-weight:bold\">Anfragen im CRM öffnen</a></p>");
        plain.append("Im CRM öffnen: https://etwodigital.at/admin/inquiry\nAntworten geht direkt an die angegebene E-Mail-Adresse.");
        send(office, inquiry.submissionEmail, "Neue Kontaktanfrage #" + inquiry.id + " | E2 Digital", plain.toString(),
            layout("Website-Kontakt", "Neue Anfrage #" + inquiry.id, body.toString(), "Du kannst direkt auf diese E-Mail antworten."));
    }

    private void send(String to, String replyTo, String subject, String plain, String html)
            throws MessagingException, UnsupportedEncodingException {
        var mailSender = sender.getObject();
        var message = mailSender.createMimeMessage();
        var helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
        helper.setFrom(validateAddress(from), "E2 Digital");
        helper.setTo(validateAddress(to));
        helper.setReplyTo(validateAddress(replyTo));
        helper.setSubject(subject);
        helper.setText(plain, html);
        message.setHeader("Auto-Submitted", "auto-generated");
        message.setHeader("X-Auto-Response-Suppress", "All");
        mailSender.send(message);
    }

    private static String escape(String value) { return HtmlUtils.htmlEscape(value); }

    private String layout(String eyebrow, String heading, String body, String footer) {
        return """
            <!doctype html><html lang="de"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"></head>
            <body style="margin:0;padding:0;background:#edf2f8;font-family:Arial,Helvetica,sans-serif">
            <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="background:#edf2f8"><tr><td align="center" style="padding:28px 12px">
              <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="max-width:600px;background:#fff;border-radius:16px;overflow:hidden;border:1px solid #dce5f0">
                <tr><td style="background:#080e1b;padding:30px 32px;border-top:5px solid #438cff;color:#fff">
                  <div style="font-size:22px;font-weight:bold;letter-spacing:-1px"><span style="color:#67d8ff">E2</span> DIGITAL</div>
                  <div style="font-size:13px;color:#a9d8ff;margin-top:32px">%s</div>
                  <h1 style="font-size:30px;letter-spacing:-1px;line-height:1.15;margin:8px 0 0;color:#fff">%s</h1>
                </td></tr>
                <tr><td style="padding:30px 32px">%s</td></tr>
                <tr><td style="background:#f5f8fc;border-top:1px solid #e0e8f4;padding:22px 32px;color:#536783;font-size:13px;line-height:1.6">
                  <strong style="color:#17233b">E2 Digital · Wien</strong><br>
                  <a href="https://etwodigital.at" style="color:#2458df">etwodigital.at</a> &nbsp;·&nbsp; <a href="mailto:%s" style="color:#2458df">%s</a>
                  <p style="margin:12px 0 0">%s</p>
                </td></tr>
              </table>
            </td></tr></table></body></html>
            """.formatted(escape(eyebrow), escape(heading), body, escape(office), escape(office), escape(footer));
    }
}
