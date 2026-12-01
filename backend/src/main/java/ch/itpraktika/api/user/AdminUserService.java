package ch.itpraktika.api.user;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class AdminUserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<AdminUserResponse> listAdmins() {
        return userRepository.findAll().stream()
                .filter(user -> "admin".equals(user.getRole()))
                .map(AdminUserResponse::from)
                .sorted((left, right) -> left.email().compareTo(right.email()))
                .toList();
    }

    @Transactional
    public AdminUserResponse createAdmin(AdminUserRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Das Passwort darf maximal 72 UTF-8-Bytes enthalten."
            );
        }
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Diese E-Mail-Adresse ist bereits registriert."
            );
        }

        User admin = new User(
                UUID.randomUUID().toString(),
                email,
                passwordEncoder.encode(request.password()),
                "admin"
        );
        try {
            return AdminUserResponse.from(userRepository.saveAndFlush(admin));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Diese E-Mail-Adresse ist bereits registriert."
            );
        }
    }
}
