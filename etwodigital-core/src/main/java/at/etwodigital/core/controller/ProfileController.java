package at.etwodigital.core.controller;

import at.etwodigital.core.service.ProfileService;
import at.etwodigital.core.service.ProfileService.*;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    private final ProfileService profiles;

    public ProfileController(ProfileService profiles) { this.profiles = profiles; }

    @GetMapping
    public Profile get(Principal user) {
        return profiles.get(user.getName());
    }

    @PutMapping
    public Profile update(Principal user, @Valid @RequestBody Change change) {
        return profiles.update(user.getName(), change);
    }
}
