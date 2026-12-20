package at.etwodigital.core.service;

import at.etwodigital.core.entity.Inquiry;
import at.etwodigital.core.entity.MailStatus;
import at.etwodigital.core.repository.InquiryRepository;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/** Durable pending states are saved with the inquiry before it is acknowledged. */
@Service
public class ContactMailDelivery {
    private static final Logger LOG = LoggerFactory.getLogger(ContactMailDelivery.class);
    private final InquiryRepository inquiries;
    private final JdbcTemplate db;
    private final EmailService emails;
    private boolean configurationWarningLogged;

    public ContactMailDelivery(InquiryRepository inquiries, JdbcTemplate db, EmailService emails) {
        this.inquiries = inquiries;
        this.db = db;
        this.emails = emails;
    }

    @Scheduled(fixedDelayString="${app.contact.mail.poll-interval-ms:5000}", initialDelay=2000)
    public void deliverPending() {
        if (!emails.configured()) {
            if (!configurationWarningLogged) {
                LOG.warn("Contact mail is not configured; website inquiries will remain queued until SMTP is configured.");
                configurationWarningLogged = true;
            }
            return;
        }
        for (Inquiry row : inquiries.findTop10ByOfficeMailStatusOrConfirmationMailStatusOrderByIdAsc(MailStatus.PENDING, MailStatus.PENDING)) {
            if (row.officeMailStatus == MailStatus.PENDING) deliver(row, true);
            if (row.confirmationMailStatus == MailStatus.PENDING) deliver(row, false);
        }
    }

    @Scheduled(fixedDelay=60000, initialDelay=60000)
    public void recoverInterrupted() {
        // A crash during SMTP leaves the outcome uncertain; do not blindly send twice.
        for (String column : new String[]{"office_mail", "confirmation_mail"}) {
            db.update("update public.inquiry set " + column + "_status='FAILED' where " + column
                + "_status='SENDING' and " + column + "_started_at < ?", OffsetDateTime.now(ZoneOffset.UTC).minusMinutes(15));
        }
    }

    private void deliver(Inquiry row, boolean office) {
        String column = office ? "office_mail" : "confirmation_mail";
        if (db.update("update public.inquiry set " + column + "_status='SENDING', " + column
                + "_started_at=? where id=? and " + column + "_status='PENDING'", OffsetDateTime.now(ZoneOffset.UTC), row.id) != 1) return;
        MailStatus result;
        try {
            if (office) emails.sendOffice(row); else emails.sendConfirmation(row);
            result = MailStatus.SENT;
        } catch (Exception ex) {
            // Do not log addresses, message bodies, SMTP credentials or provider replies.
            LOG.warn("Contact mail delivery failed for inquiry #{} ({}): {}", row.id, column, ex.getClass().getSimpleName());
            result = MailStatus.FAILED;
        }
        db.update("update public.inquiry set " + column + "_status=? where id=? and " + column + "_status='SENDING'", result.name(), row.id);
    }
}
