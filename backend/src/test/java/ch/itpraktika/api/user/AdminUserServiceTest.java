package ch.itpraktika.api.user;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    void shouldCreateAdminWithEncodedPassword() {
        AdminUserService service = new AdminUserService(userRepository, passwordEncoder);
        when(userRepository.existsByEmail("new.admin@example.com")).thenReturn(false);
        when(passwordEncoder.encode("a-long-safe-password")).thenReturn("bcrypt-hash");
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AdminUserResponse response = service.createAdmin(
                new AdminUserRequest(" NEW.ADMIN@example.com ", "a-long-safe-password")
        );

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).saveAndFlush(captor.capture());
        assertThat(captor.getValue().getRole()).isEqualTo("admin");
        assertThat(captor.getValue().getPasswordHash()).isEqualTo("bcrypt-hash");
        assertThat(response.email()).isEqualTo("new.admin@example.com");
        assertThat(response.role()).isEqualTo("admin");
    }

    @Test
    void shouldRejectExistingEmail() {
        AdminUserService service = new AdminUserService(userRepository, passwordEncoder);
        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.createAdmin(
                new AdminUserRequest("existing@example.com", "a-long-safe-password")
        )).isInstanceOf(ResponseStatusException.class);

        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).saveAndFlush(any());
    }
}
