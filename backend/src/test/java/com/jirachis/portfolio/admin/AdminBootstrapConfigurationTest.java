
package com.jirachis.portfolio.admin;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class AdminBootstrapConfigurationTest {

    private final AdminBootstrapConfiguration configuration =
            new AdminBootstrapConfiguration();

    private final AdministratorRepository administrators =
            mock(AdministratorRepository.class);

    private final PasswordEncoder passwordEncoder =
            mock(PasswordEncoder.class);

    @Test
    void createsAdministratorWithHashedPassword() throws Exception {
        when(administrators.findByEmailIgnoreCase("admin@example.com"))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode("secure-password-123"))
                .thenReturn("encoded-password-hash");

        CommandLineRunner runner = configuration.bootstrapAdministrator(
                administrators,
                passwordEncoder,
                " admin@example.com ",
                "secure-password-123",
                " Test Administrator "
        );

        runner.run();

        verify(administrators).save(argThat(admin ->
                admin.getEmail().equals("admin@example.com")
                && admin.getPasswordHash().equals("encoded-password-hash")
                && admin.getDisplayName().equals("Test Administrator")
        ));
    }

    @Test
    void doesNotOverwriteExistingAdministrator() throws Exception {
        when(administrators.findByEmailIgnoreCase("admin@example.com"))
                .thenReturn(Optional.of(
                        new Administrator("admin@example.com", "existing-hash", "Existing Admin")
                ));

        CommandLineRunner runner = configuration.bootstrapAdministrator(
                administrators,
                passwordEncoder,
                "admin@example.com",
                "secure-password-123",
                "New Administrator"
        );

        runner.run();

        verify(administrators, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void skipsBootstrapWhenBothCredentialsAreBlank() throws Exception {
        CommandLineRunner runner = configuration.bootstrapAdministrator(
                administrators,
                passwordEncoder,
                "",
                "",
                "Administrator"
        );

        runner.run();

        verifyNoInteractions(administrators, passwordEncoder);
    }

    @Test
    void rejectsMissingEmail() {
        CommandLineRunner runner = configuration.bootstrapAdministrator(
                administrators,
                passwordEncoder,
                "",
                "secure-password-123",
                "Administrator"
        );

        assertThrows(IllegalStateException.class, runner::run);
    }

    @Test
    void rejectsMissingPassword() {
        CommandLineRunner runner = configuration.bootstrapAdministrator(
                administrators,
                passwordEncoder,
                "admin@example.com",
                "",
                "Administrator"
        );

        assertThrows(IllegalStateException.class, runner::run);
    }

    @Test
    void rejectsPasswordShorterThanTwelveCharacters() {
        CommandLineRunner runner = configuration.bootstrapAdministrator(
                administrators,
                passwordEncoder,
                "admin@example.com",
                "short-pass",
                "Administrator"
        );

        assertThrows(IllegalStateException.class, runner::run);
    }

    @Test
    void rejectsPasswordLongerThanSeventyTwoCharacters() {
        CommandLineRunner runner = configuration.bootstrapAdministrator(
                administrators,
                passwordEncoder,
                "admin@example.com",
                "a".repeat(73),
                "Administrator"
        );

        assertThrows(IllegalStateException.class, runner::run);
    }
}
