package fit.hutech.BichLieu_1711.controllers;
import fit.hutech.BichLieu_1711.entities.User;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/")
public class HomeController {
    @GetMapping
    public String home() {
        return "home/index";
    }
    
    @GetMapping("/check-roles")
    @ResponseBody
    public String checkRoles(Authentication authentication) {
        if (authentication == null) {
            return "<h2>NOT AUTHENTICATED</h2>";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("<h2>Authentication Debug</h2>");
        sb.append("<p><strong>Username:</strong> ").append(authentication.getName()).append("</p>");
        sb.append("<p><strong>Principal Type:</strong> ").append(authentication.getPrincipal().getClass().getName()).append("</p>");
        sb.append("<p><strong>Authorities:</strong></p><ul>");
        
        authentication.getAuthorities().forEach(auth -> {
            sb.append("<li>").append(auth.getAuthority()).append(" (").append(auth.getClass().getName()).append(")</li>");
        });
        sb.append("</ul>");
        
        if (authentication.getPrincipal() instanceof User) {
            User user = (User) authentication.getPrincipal();
            sb.append("<p><strong>User ID:</strong> ").append(user.getId()).append("</p>");
            sb.append("<p><strong>Roles from User object:</strong></p><ul>");
            user.getRoles().forEach(role -> {
                sb.append("<li>ID: ").append(role.getId()).append(", Name: ").append(role.getName()).append("</li>");
            });
            sb.append("</ul>");
        }
        
        return sb.toString();
    }
}