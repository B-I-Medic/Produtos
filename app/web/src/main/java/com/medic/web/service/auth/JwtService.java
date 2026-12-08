package com.medic.web.service.auth;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.medic.web.model.usuario.UsuarioModel;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class JwtService {

    private final Algorithm algorithm;

    public JwtService() {
        this.algorithm = Algorithm.HMAC256(
            System.getenv("JWT_SECRET")
        );
    }

    public String getSubject(String token) {

        return verify(token).getSubject();
    }

    public List<String> getRoles(String token) {

        String role = verify(token)
                .getClaim("roles")
                .asString();

        if (role == null) {
            return List.of();
        }

        return List.of(role);
    }

    public String generateToken(UsuarioModel user) {

        return JWT.create()
                .withIssuer("produto-auth-api")
                .withSubject(user.getEmail())
                .withClaim("roles", user.getRole().name())
                .withIssuedAt(Instant.now())
                .withExpiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .sign(algorithm);
    }

    public Instant getExpires_in(String token) {

        return JWT.decode(token)
                .getExpiresAtAsInstant();
    }

    public String assinarPosicaoRealocacao(String autor, String posicao) {
        return JWT.create().withIssuer("produto-realocacao").withSubject(autor)
                .withClaim("posicao", posicao).sign(algorithm);
    }

    public String lerPosicaoRealocacao(String autor, String token) {
        return JWT.require(algorithm).withIssuer("produto-realocacao").withSubject(autor)
                .withClaimPresence("posicao").build().verify(token).getClaim("posicao").asString();
    }

    private DecodedJWT verify(String token) {

        return JWT.require(algorithm)
                .withIssuer("produto-auth-api")
                .build()
                .verify(token);
    }
}
