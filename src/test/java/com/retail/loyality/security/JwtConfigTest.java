package com.retail.loyality.security;

import com.retail.loyality.security.config.JwtConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class JwtConfigTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(JwtConfig.class, JwtTokenService.class);

    @Test
    void issuedTokenIsAccepted() {
        runner.withPropertyValues("jwt.secret=" + "s".repeat(64)).run(context -> {
            var token = context.getBean(JwtTokenService.class).generateToken("someone");
            assertThat(context.getBean(JwtDecoder.class).decode(token).getSubject()).isEqualTo("someone");
        });
    }

    @Test
    void expiredTokenIsRejected() {
        runner.run(context -> {
            var issued = Instant.now().minus(Duration.ofHours(6));
            var claims = JwtClaimsSet.builder().subject("someone").issuedAt(issued)
                    .expiresAt(issued.plus(Duration.ofHours(5))).build();
            var token = context.getBean(JwtEncoder.class).encode(JwtEncoderParameters.from(
                    JwsHeader.with(MacAlgorithm.HS512).build(), claims)).getTokenValue();
            var decoder = context.getBean(JwtDecoder.class);

            assertThatExceptionOfType(JwtException.class).isThrownBy(() -> decoder.decode(token))
                    .withMessageContaining("expired");
        });
    }

    @Test
    void tokenSignedWithAnotherSecretIsRejected() {
        runner.run(first -> runner.run(second -> {
            var token = first.getBean(JwtTokenService.class).generateToken("someone");
            var decoder = second.getBean(JwtDecoder.class);
            assertThatExceptionOfType(JwtException.class).isThrownBy(() -> decoder.decode(token));
        }));
    }

    @Test
    void shortSecretStopsStartup() {
        runner.withPropertyValues("jwt.secret=clubcardAdminUser").run(context ->
                assertThat(context).getFailure().rootCause().hasMessageContaining("at least 64 bytes"));
    }
}
