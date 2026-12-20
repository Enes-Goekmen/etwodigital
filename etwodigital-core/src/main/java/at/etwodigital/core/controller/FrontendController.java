package at.etwodigital.core.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class FrontendController {
    @GetMapping({"/", "/impressum", "/datenschutz", "/login", "/admin", "/admin/{page}"})
    public String index() {
        return "forward:/index.html";
    }
}
