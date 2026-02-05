package fit.hutech.BichLieu_1711.services;

import fit.hutech.BichLieu_1711.entities.User;
import fit.hutech.BichLieu_1711.repositories.IUserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService implements UserDetailsService {

    private final IUserRepository userRepository;

    public UserService(IUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // ===============================
    // LOAD USER FOR SPRING SECURITY
    // ===============================
    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found: " + username));

        // 👉 MAP ROLE -> GRANTED AUTHORITY
        List<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName()))
                .collect(Collectors.toList());

        // DEBUG (rất nên giữ)
        System.out.println("=== DEBUG LOGIN ===");
        System.out.println("Username: " + user.getUsername());
        System.out.println("Roles from DB: " + user.getRoles());
        System.out.println("Authorities mapped: " + authorities);

        // 👉 TRẢ USERDETAILS CHUẨN CHO SPRING
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.getEnabled(), // enabled
                true,              // accountNonExpired
                true,              // credentialsNonExpired
                true,              // accountNonLocked
                authorities
        );
    }

    // ===============================
    // CRUD + SUPPORT METHODS
    // ===============================
    public User save(User user) {
        return userRepository.save(user);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }

    // ===============================
    // SAVE USER WHEN LOGIN WITH OAUTH
    // ===============================
    public void saveOauthUser(String email, String username) {

        // Nếu đã tồn tại thì bỏ qua
        if (userRepository.findByUsername(username).isPresent()) return;
        if (userRepository.findByEmail(email).isPresent()) return;

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(new BCryptPasswordEncoder().encode(username));
        user.setEnabled(true);

        userRepository.save(user);
    }
}
