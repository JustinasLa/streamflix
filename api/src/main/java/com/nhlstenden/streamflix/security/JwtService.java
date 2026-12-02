package com.nhlstenden.streamflix.security;

import java.time.Instant;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class JwtService
{
    public static final long TOKEN_LIFETIME_SECONDS = 3600L;

    private static final String ROLE_CLAIM_NAME = "role";

    private final JwtEncoder jwtEncoder;

    public JwtService(JwtEncoder jwtEncoder)
    {
        this.jwtEncoder = jwtEncoder;
    }

    public String createToken(int accountId, String role)
    {
        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plusSeconds(TOKEN_LIFETIME_SECONDS);

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .subject(Integer.toString(accountId))
            .claim(ROLE_CLAIM_NAME, role)
            .issuedAt(issuedAt)
            .expiresAt(expiresAt)
            .build();

        return this.jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public long getTokenLifetimeSeconds()
    {
        return TOKEN_LIFETIME_SECONDS;
    }
}
