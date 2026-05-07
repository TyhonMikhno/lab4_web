package org.example.lab2;

import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.proc.ConfigurableJWTProcessor;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import com.nimbusds.jose.proc.JWSKeySelector;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.RemoteJWKSet;
import com.nimbusds.jose.util.DefaultResourceRetriever;

import java.net.URL;

import java.util.*;

public class validateToken {
    public static JWTClaimsSet validateToken(String token) throws Exception {

        // URL JWKS
        URL jwksUrl = new URL("http://localhost:8000/.well-known/jwks");

        JWKSource<com.nimbusds.jose.proc.SecurityContext> keySource =
                new RemoteJWKSet<>(jwksUrl, new DefaultResourceRetriever());

        ConfigurableJWTProcessor<com.nimbusds.jose.proc.SecurityContext> jwtProcessor =
                new DefaultJWTProcessor<>();

        JWSAlgorithm expectedAlg = JWSAlgorithm.RS256;

        JWSKeySelector<com.nimbusds.jose.proc.SecurityContext> keySelector =
                new JWSVerificationKeySelector<>(expectedAlg, keySource);

        jwtProcessor.setJWSKeySelector(keySelector);

        SecurityContext ctx = null;

        JWTClaimsSet claims = jwtProcessor.process(token, ctx);

        if (claims.getExpirationTime().before(new java.util.Date())) {
            throw new RuntimeException("Token expired");
        }

        return claims;
    }
}
