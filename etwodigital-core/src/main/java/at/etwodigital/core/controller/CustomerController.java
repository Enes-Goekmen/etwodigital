package at.etwodigital.core.controller;

import at.etwodigital.core.dto.CustomerDto;
import at.etwodigital.core.entity.Customer;
import at.etwodigital.core.mapper.CustomerMapper;
import at.etwodigital.core.repository.CustomerRepository;
import at.etwodigital.core.service.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer")
public class CustomerController extends BaseController<Customer, CustomerDto> {
    public CustomerController(CustomerRepository repo, CustomerMapper mapper, IntegrityService checks) {
        super(new BaseService<>(repo, mapper, checks));
    }
}
