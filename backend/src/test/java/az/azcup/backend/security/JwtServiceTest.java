package az.azcup.backend.security;

import az.azcup.backend.entity.Role;
import az.azcup.backend.entity.User;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// İmza açarının başlanğıc qaydaları: repo açıqdır, ona görə heç bir standart açar qəbul edilmir.
class JwtServiceTest {

    private static User user() {
        User user = new User();
        user.setEmail("a@example.com");
        user.setRole(Role.STUDENT);
        user.setPasswordHash("hash-1");
        return user;
    }

    @Test
    void productionRefusesToStartWithoutASecret() {
        assertThatThrownBy(() -> new JwtService("", 60, true)).isInstanceOf(IllegalStateException.class).hasMessageContaining("JWT_SECRET");
        assertThatThrownBy(() -> new JwtService(null, 60, true)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void placeholderAndShortSecretsAreRejectedEverywhere() {
        String oldPlaceholder = "CHANGE-ME-set-JWT_SECRET-env-var-to-a-real-256-bit-random-value";
        assertThatThrownBy(() -> new JwtService(oldPlaceholder, 60, false)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> new JwtService("qısa", 60, false)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void localRunWithoutSecretGetsADifferentRandomKeyEachTime() {
        JwtService first = new JwtService("", 60, false);
        JwtService second = new JwtService("", 60, false);
        String token = first.generateToken(user());

        assertThat(first.isValid(token)).isTrue();
        assertThat(second.isValid(token)).isFalse();
    }

    @Test
    void tokenMatchesOnlyThePasswordItWasIssuedFor() {
        JwtService service = new JwtService("", 60, false);
        User user = user();
        String token = service.generateToken(user);
        assertThat(service.matchesCurrentPassword(token, user)).isTrue();

        user.setPasswordHash("hash-2");
        assertThat(service.matchesCurrentPassword(token, user)).isFalse();
    }
}
