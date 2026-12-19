package at.etwodigital.core.service;

import jakarta.validation.constraints.*;
import java.nio.charset.StandardCharsets;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {
    public record Profile(String firstName, String lastName) {}
    public record Change(@NotBlank @Size(max=100) String firstName,
                         @NotBlank @Size(max=100) String lastName,
                         @Size(max=72) String currentPassword, @Size(max=72) String newPassword) {}

    private final JdbcTemplate db;
    private final BCryptPasswordEncoder encoder;

    public ProfileService(JdbcTemplate db, BCryptPasswordEncoder encoder) {
        this.db = db;
        this.encoder = encoder;
    }

    public Profile get(String username) {
        return db.queryForObject("select first_name,last_name from public.staff where username=?",
                (rs,i) -> new Profile(rs.getString(1), rs.getString(2)), username);
    }

    @Transactional
    public Profile update(String username, Change change) {
        if (change.newPassword() != null && !change.newPassword().isEmpty()) {
            String next = change.newPassword();
            if (next.isBlank() || next.length() < 12 || next.getBytes(StandardCharsets.UTF_8).length > 72)
                throw new IllegalArgumentException("Neues Passwort muss mindestens 12 Zeichen und maximal 72 Bytes haben.");
            String hash = db.queryForObject("select password_hash from public.staff where username=? for update",
                    String.class, username);
            if (change.currentPassword() == null || !encoder.matches(change.currentPassword(), hash))
                throw new IllegalArgumentException("Das aktuelle Passwort stimmt nicht.");
            db.update("update public.staff set password_hash=? where username=?", encoder.encode(next), username);
        }
        db.update("update public.staff set first_name=?,last_name=? where username=?",
                change.firstName().strip(), change.lastName().strip(), username);
        return get(username);
    }
}
