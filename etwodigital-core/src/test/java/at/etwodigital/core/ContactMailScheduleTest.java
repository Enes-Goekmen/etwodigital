package at.etwodigital.core;

import at.etwodigital.core.service.ContactMailSchedule;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.core.env.SystemEnvironmentPropertySource;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ContactMailScheduleTest {
    @Test void intellijEnvironmentVariableOverridesLocalDefault() {
        new ApplicationContextRunner()
            .withPropertyValues("app.contact.mail.worker-enabled=false")
            .withInitializer(context -> context.getEnvironment().getPropertySources().addFirst(
                new SystemEnvironmentPropertySource("testEnv", Map.of("APP_CONTACT_MAIL_WORKER_ENABLED", "true"))))
            .withUserConfiguration(ContactMailSchedule.class)
            .run(context -> assertNotNull(context.getBean(ContactMailSchedule.class)));
    }
}
