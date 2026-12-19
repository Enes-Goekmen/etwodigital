package at.etwodigital.core.service;

import at.etwodigital.core.entity.*;
import at.etwodigital.core.repository.*;
import at.etwodigital.core.dto.Options.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public record IntegrityService(AssignmentRepository links, InfrastructureRepository resources) {
    public void validate(BaseEntity row) {
        switch (row) {
            case Contract c -> dates(c.startDate,c.endDate);
            case Expense e -> dates(e.startDate,e.endDate);
            case Infrastructure i -> {
                dates(i.startDate,i.endDate);
                if (i.id != null) distribution(i, null);
            }
            case Assignment a -> {
                dates(a.startDate,a.endDate);
                distribution(resources.findById(a.infrastructureId).orElseThrow(IllegalArgumentException::new), a);
            }
            default -> {}
        }
    }

    private void dates(LocalDate start, LocalDate end) {
        if (end != null && end.isBefore(start)) throw new IllegalArgumentException("Ende vor Beginn");
    }

    static boolean active(LocalDate from, LocalDate to, LocalDate date) {
        return !from.isAfter(date) && (to == null || !to.isBefore(date));
    }

    private void distribution(Infrastructure resource, Assignment edit) {
        var rows = links.findAll();
        rows.removeIf(a -> !a.infrastructureId.equals(resource.id) || edit != null && a.id.equals(edit.id));
        if (edit != null) rows.add(edit);
        for (var start : rows) {
            var customers = new HashSet<Long>();
            int points = 0;
            for (var a : rows) {
                if (!active(a.startDate,a.endDate,start.startDate)) continue;
                if (!customers.add(a.customerId) || resource.mode == Mode.Direkt && customers.size()>1)
                    throw new IllegalArgumentException("Überlappende Zuordnung");
                if (resource.mode == Mode.Prozentual) {
                    if (a.percent == null) throw new IllegalArgumentException("Prozentanteil fehlt");
                    points += a.percent.movePointRight(2).intValueExact();
                }
            }
            if (points > 10000) throw new IllegalArgumentException("Summe über 100 %");
        }
    }
}
