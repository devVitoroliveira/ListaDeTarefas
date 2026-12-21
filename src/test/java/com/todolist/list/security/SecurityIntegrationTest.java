package com.todolist.list.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.todolist.list.configuration.SecurityConfig;
import com.todolist.list.controller.TarefaController;
import com.todolist.list.model.TarefaModelAssembler;
import com.todolist.list.repository.UsuarioRepository;
import com.todolist.list.service.TarefaService;

import org.springframework.http.MediaType;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@WebMvcTest(TarefaController.class)
@Import(SecurityConfig.class)
@AutoConfigureMockMvc
public class SecurityIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TarefaService tarefaService;
    @MockitoBean
    private TarefaModelAssembler tarefaModelAssembler;
    @MockitoBean
    private TokenService tokenService;
    @MockitoBean
    private UsuarioRepository usuarioRepository;
    @MockitoBean
    private AuthenticationEntryPoint authenticationEntryPoint;
    @MockitoBean
    private AccessDeniedHandler accessDeniedHandler;

    @Test
    void deveRetornar403_QuandoUsuarioSemRoleUserTentaCriarTarefa() throws Exception {
        mockMvc.perform(post("/tarefa")
                .with(user("admin@email.com").roles("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"Teste\",\"descricao\":\"Teste\",\"realizado\":false,\"prioridade\":1}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Acesso negado"));
    }

    @Test
    void deveRetornar401_QuandoSemToken() throws Exception {
        mockMvc.perform(get("/tarefa"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Não autenticado"));
    }
}
