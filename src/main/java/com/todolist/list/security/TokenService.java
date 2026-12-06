package com.todolist.list.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.todolist.list.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
public class TokenService {

    // Lê a chave que está no application.properties
    @Value("${api.security.token.secret}")
    private String secret;

    // Gera o token no momento do Login
    public String gerarToken(Usuario usuario) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            return JWT.create()
                    .withIssuer("todo-list-api") // Quem está emitindo o token
                    .withSubject(usuario.getEmail()) // O dono do token (vamos usar o email)
                    .withExpiresAt(gerarDataExpiracao()) // Validade de 2 horas
                    .sign(algorithm);
        } catch (JWTCreationException exception) {
            throw new RuntimeException("Erro ao gerar token JWT", exception);
        }
    }

    // Valida o token recebido nas requisições
    public String validarToken(String token) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            return JWT.require(algorithm)
                    .withIssuer("todo-list-api")
                    .build()
                    .verify(token)
                    .getSubject(); // Retorna o email se o token for válido
        } catch (JWTVerificationException exception) {
            return ""; // Retorna vazio se o token for inválido ou expirado
        }
    }

    // Regra de negócio: o token expira em 2 horas (Fuso horário de Brasília)
    private Instant gerarDataExpiracao() {
        return LocalDateTime.now().plusHours(2).toInstant(ZoneOffset.of("-03:00"));
    }
}
