package fit.hutech.BichLieu_1711.controllers;

import fit.hutech.BichLieu_1711.entities.User;
import fit.hutech.BichLieu_1711.services.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public AdminController(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/create-test-user")
    @ResponseBody
    public String createTestUser() {
        // Check if test user exists
        if (userService.findByUsername("test").isPresent()) {
            return "Test user already exists!";
        }

        User user = new User();
        user.setUsername("test");
        user.setPassword(passwordEncoder.encode("123456"));
        user.setEmail("test@example.com");
        user.setPhone("0123456789");
        user.setEnabled(true);

        userService.save(user);
        return "Test user created! Username: test, Password: 123456";
    }
}
