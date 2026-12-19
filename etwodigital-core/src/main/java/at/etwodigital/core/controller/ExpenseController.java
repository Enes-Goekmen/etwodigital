package at.etwodigital.core.controller;

import at.etwodigital.core.dto.ExpenseDto;
import at.etwodigital.core.entity.Expense;
import at.etwodigital.core.mapper.ExpenseMapper;
import at.etwodigital.core.repository.ExpenseRepository;
import at.etwodigital.core.service.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/expense")
public class ExpenseController extends BaseController<Expense, ExpenseDto> {
    public ExpenseController(ExpenseRepository repo, ExpenseMapper mapper, IntegrityService checks) {
        super(new BaseService<>(repo, mapper, checks));
    }
}
