package io.github.kleilsonsantos.security.vaultspring;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guards the container entrypoint against an unexpanded profile placeholder.
 * Docker exec-form {@code ENTRYPOINT} does not substitute environment variables,
 * and a literal {@code -Dspring.profiles.active=${SPRING_PROFILES_ACTIVE}} would
 * override {@code SPRING_PROFILES_ACTIVE} and skip {@code prod} / {@code prod-vault}.
 */
class DockerfileEntrypointTest {

    @Test
    void entrypointLetsSpringBootReadSpringProfilesActiveFromTheEnvironment() throws Exception {
        String dockerfile = Files.readString(Path.of("Dockerfile"));

        assertThat(dockerfile)
                .as("exec-form ENTRYPOINT must not pass an unexpanded profile placeholder")
                .doesNotContain("-Dspring.profiles.active=${SPRING_PROFILES_ACTIVE}");
        assertThat(dockerfile)
                .contains("ENV SPRING_PROFILES_ACTIVE=prod")
                .contains("ENTRYPOINT [\"java\", \"-jar\", \"app.jar\"]");
    }
}
