package at.etwodigital.core.service;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@ConditionalOnProperty(name="app.contact.mail.worker-enabled", havingValue="true", matchIfMissing=true)
public class ContactMailSchedule {}
