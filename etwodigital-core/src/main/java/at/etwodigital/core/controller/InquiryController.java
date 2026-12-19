package at.etwodigital.core.controller;

import at.etwodigital.core.dto.InquiryDto;
import at.etwodigital.core.entity.Inquiry;
import at.etwodigital.core.mapper.InquiryMapper;
import at.etwodigital.core.repository.InquiryRepository;
import at.etwodigital.core.service.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inquiry")
public class InquiryController extends BaseController<Inquiry, InquiryDto> {
    public InquiryController(InquiryRepository repo, InquiryMapper mapper, IntegrityService checks) {
        super(new BaseService<>(repo, mapper, checks));
    }
}
