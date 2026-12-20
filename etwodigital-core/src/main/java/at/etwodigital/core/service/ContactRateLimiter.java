package at.etwodigital.core.service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/** Limits accepted submissions, including automatic replies to third parties. */
@Component
public class ContactRateLimiter {
    private static final Duration WINDOW = Duration.ofHours(1);
    private final Deque<Instant> global = new ArrayDeque<>();
    private final Map<String, Deque<Instant>> recipients = new HashMap<>();
    private final Map<String, Deque<Instant>> clients = new HashMap<>();

    public synchronized void accept(String email, String remoteAddress) {
        Instant now = Instant.now();
        Instant cutoff = now.minus(WINDOW);
        prune(global, cutoff);
        prune(recipients, cutoff);
        prune(clients, cutoff);
        String key = email.strip().toLowerCase(Locale.ROOT);
        var recipient = recipients.get(key);
        var client = clients.get(remoteAddress);
        if (global.size() >= 60 || (recipient != null && recipient.size() >= 3)
                || (client != null && client.size() >= 20)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Zu viele Anfragen. Bitte versuche es später erneut.");
        }
        global.addLast(now);
        recipients.computeIfAbsent(key, k -> new ArrayDeque<>()).addLast(now);
        clients.computeIfAbsent(remoteAddress, k -> new ArrayDeque<>()).addLast(now);
    }

    private static void prune(Deque<Instant> entries, Instant cutoff) {
        while (!entries.isEmpty() && !entries.getFirst().isAfter(cutoff)) entries.removeFirst();
    }

    private static void prune(Map<String, Deque<Instant>> entries, Instant cutoff) {
        entries.values().forEach(queue -> prune(queue, cutoff));
        entries.values().removeIf(Deque::isEmpty);
    }
}
