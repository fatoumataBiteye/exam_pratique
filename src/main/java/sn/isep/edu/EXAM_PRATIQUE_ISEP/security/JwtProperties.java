package sn.isep.edu.EXAM_PRATIQUE_ISEP.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Propriétés externalisées pour la signature et la durée de validité des jetons JWT.
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {

    private String secretBase64;
    private long ttlSeconds;
}
