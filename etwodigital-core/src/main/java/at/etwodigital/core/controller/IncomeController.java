package at.etwodigital.core.controller;

import at.etwodigital.core.dto.IncomeDto;
import at.etwodigital.core.entity.Income;
import at.etwodigital.core.mapper.IncomeMapper;
import at.etwodigital.core.repository.IncomeRepository;
import at.etwodigital.core.service.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/income")
public class IncomeController extends BaseController<Income, IncomeDto> {
    public IncomeController(IncomeRepository repo, IncomeMapper mapper, IntegrityService checks) {
        super(new BaseService<>(repo, mapper, checks));
    }
}
