package at.etwodigital.core.service;

import at.etwodigital.core.repository.*;
import at.etwodigital.core.dto.Options.*;
import java.time.*;
import java.math.*;
import java.util.*;
import org.springframework.stereotype.Service;
import static at.etwodigital.core.service.IntegrityService.active;

@Service
public record MonthlyService(CustomerRepository customers, ContractRepository contracts, IncomeRepository income,
        ExpenseRepository expenses, InfrastructureRepository resources, AssignmentRepository links) {
    public record CostLine(String source, Long id, String title, long cents, String reason) {}
    public static class Totals {
        public List<CostLine> items = new ArrayList<>();
        void add(CostLine line) {
            if (line.cents() == 0) return;
            items.add(line);
            costs += line.cents();
        }
        public long recurring, once, paid, costs;
        public Map<Long,Long> shares = new TreeMap<>();
    }

    // Amounts in cents. Customer 0 holds unallocated agency costs.
    public Map<Long,Totals> calculate(YearMonth month) {
        Map<Long,Totals> result = new TreeMap<>();
        result.put(0L,new Totals());
        customers.findAll().forEach(c -> result.put(c.id,new Totals()));
        for (var c : contracts.findAll()) {
            var totals = result.get(c.customerId);
            long value = monthly(month,c.amount,c.cycle,c.startDate,c.endDate);
            if (c.cycle == Cycle.Einmalig) totals.once += value;
            else totals.recurring += value;
        }
        for (var entry : income.findAll())
            if (month.equals(YearMonth.from(entry.startDate)))
                result.get(entry.customerId).paid += entry.amount.movePointRight(2).longValueExact();
        for (var e : expenses.findAll()) {
            long cents = monthly(month,e.amount,e.cycle,e.startDate,e.endDate);
            result.get(e.customerId == null ? 0L : e.customerId).add(new CostLine(
                "expense", e.id, e.title, cents, e.customerId == null ? "Ohne Kundenzuordnung" : "Direkte Ausgabe"));
        }

        var assignments = links.findAll();
        for (var r : resources.findAll()) {
            long cost = monthly(month,r.amount,r.cycle,r.startDate,r.endDate);
            if (cost == 0) continue;
            var rows = assignments.stream().filter(a -> a.infrastructureId.equals(r.id)).toList();
            var weights = new TreeMap<Long,BigDecimal>();
            int uncovered = 0, partial = 0;
            for (int day=1;day<=month.lengthOfMonth();day++) {
                var date = month.atDay(day);
                if (!active(r.startDate,r.endDate,date) || r.cycle == Cycle.Einmalig && !date.equals(r.startDate)) continue;
                var users = rows.stream().filter(a -> active(a.startDate,a.endDate,date)).toList();
                if (users.isEmpty()) uncovered++;
                BigDecimal rest = BigDecimal.ONE;
                for (var a : users) {
                    var weight = r.mode == Mode.Prozentual ? a.percent.movePointLeft(2)
                        : BigDecimal.ONE.divide(BigDecimal.valueOf(users.size()),20,RoundingMode.DOWN);
                    weights.merge(a.customerId,weight,BigDecimal::add);
                    rest = rest.subtract(weight);
                }
                if (users.isEmpty() || r.mode == Mode.Prozentual) {
                    if (!users.isEmpty() && rest.signum() > 0) partial++;
                    weights.merge(0L,rest,BigDecimal::add);
                }
            }
            // Round cumulative shares so the final sum equals the invoice.
            var sum = weights.values().stream().reduce(BigDecimal.ZERO,BigDecimal::add);
            var cumulative = BigDecimal.ZERO;
            long allocated = 0;
            for (var entry : weights.entrySet()) {
                cumulative = cumulative.add(entry.getValue());
                long target = cumulative.multiply(BigDecimal.valueOf(cost)).divide(sum,0,RoundingMode.HALF_UP).longValueExact();
                var totals = result.get(entry.getKey());
                var reasons = new ArrayList<String>();
                if (entry.getKey() != 0L) reasons.add("Verteilung · " + r.mode);
                else {
                    if (uncovered > 0) reasons.add(uncovered + (uncovered == 1 ? " Tag" : " Tage") + " ohne Zuordnung");
                    if (partial > 0) reasons.add("Prozentanteile unter 100 %");
                }
                totals.add(new CostLine("infrastructure", r.id, r.title, target - allocated, String.join(" · ", reasons)));
                totals.shares.put(r.id,target - allocated);
                allocated = target;
            }
        }
        return result;
    }

    private long monthly(YearMonth month, BigDecimal amount, Cycle cycle, LocalDate start, LocalDate end) {
        if (cycle == Cycle.Einmalig) return month.equals(YearMonth.from(start)) ? amount.movePointRight(2).longValueExact() : 0;
        long days = month.atDay(1).datesUntil(month.plusMonths(1).atDay(1)).filter(d -> active(start,end,d)).count();
        return amount.movePointRight(2).multiply(BigDecimal.valueOf(days))
            .divide(BigDecimal.valueOf(cycle.months * month.lengthOfMonth()),0,RoundingMode.HALF_UP).longValueExact();
    }
}
