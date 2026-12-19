package at.etwodigital.core.controller;

import at.etwodigital.core.service.MonthlyService;
import java.time.YearMonth;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.*;

@RestController
public class DashboardController {
    private final MonthlyService service;
    public DashboardController(MonthlyService service) { this.service = service; }

    @GetMapping("/api/dashboard/{month}")
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Map<Long,MonthlyService.Totals> month(@PathVariable String month) {
        return service.calculate(YearMonth.parse(month));
    }
}
