package com.todolist.list.controller;

import com.todolist.list.dto.DataAuth;
import com.todolist.list.dto.DataRegister;
import com.todolist.list.dto.DataTokenJWT;
import com.todolist.list.model.Usuario;
import com.todolist.list.repository.UsuarioRepository;
import com.todolist.list.security.TokenService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<DataTokenJWT> efetuarLogin(@RequestBody @Valid DataAuth dados) {
        // Cria o token de autenticação do Spring (email + senha)
        var authenticationToken = new UsernamePasswordAuthenticationToken(dados.email(), dados.senha());

        // O AuthenticationManager valida a senha usando o BCrypt e o AuthenticationService
        var authentication = authenticationManager.authenticate(authenticationToken);

        // Pega o usuário autenticado e gera o JWT
        var usuario = (Usuario) authentication.getPrincipal();
        var tokenJWT = tokenService.gerarToken(usuario);

        return ResponseEntity.ok(new DataTokenJWT(tokenJWT));
    }

    @PostMapping("/registro")
    public ResponseEntity<Void> registrar(@RequestBody @Valid DataRegister dados) {
        // Verifica se o email já existe
        if (usuarioRepository.findByEmail(dados.email()).isPresent()) {
            return ResponseEntity.badRequest().build();
        }

        // Criptografa a senha antes de salvar
        String senhaCriptografada = passwordEncoder.encode(dados.senha());

        // Cria e salva o novo usuário
        Usuario novoUsuario = new Usuario(dados.email(), senhaCriptografada, dados.role());
        usuarioRepository.save(novoUsuario);

        return ResponseEntity.status(201).build();
    }
}