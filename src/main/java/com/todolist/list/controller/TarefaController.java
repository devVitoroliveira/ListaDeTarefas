package com.todolist.list.controller;

import java.util.List;
import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.todolist.list.configuration.ApiStandardErrors;
import com.todolist.list.dto.TarefaCollectionResponseDto;
import com.todolist.list.dto.TarefaRecordDto;
import com.todolist.list.dto.TarefaResponseDto;
import com.todolist.list.exceptions.StandardError;
import com.todolist.list.model.TarefaModel;
import com.todolist.list.model.TarefaModelAssembler;
import com.todolist.list.model.Usuario;
import com.todolist.list.service.TarefaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/tarefa")
@Tag(name = "Tarefa", description = "API para gerenciamento de tarefas")
public class TarefaController {

    private final TarefaService tarefaService;
    private final TarefaModelAssembler assembler;

    public TarefaController(TarefaService tarefaService, TarefaModelAssembler tarefaModelAssembler) {
        this.tarefaService = tarefaService;
        this.assembler = tarefaModelAssembler;
    }

    @Operation(summary = "Cria uma nova tarefa", description = "Cria uma nova tarefa com base nos dados fornecidos no corpo da requisição")
    @ApiResponse(responseCode = "201", description = "Tarefa criada com sucesso", content = @Content(mediaType = "application/json", schema = @Schema(implementation = TarefaCollectionResponseDto.class)))
    @ApiStandardErrors
    @PostMapping
    public ResponseEntity<CollectionModel<EntityModel<TarefaModel>>> createTarefa(
            @RequestBody @Valid TarefaRecordDto tarefaRecordDto, @AuthenticationPrincipal Usuario usuario) {
        List<TarefaModel> savedTarefas = tarefaService.saveTarefa(tarefaRecordDto, usuario);
        CollectionModel<EntityModel<TarefaModel>> entityModel = assembler.toCollectionModel(savedTarefas);
        entityModel.add(linkTo(methodOn(TarefaController.class).getAllTarefas(usuario)).withRel("all-tarefas"));
        return ResponseEntity.status(HttpStatus.CREATED).body(entityModel);
    }

    @Operation(summary = "Busca todas as tarefas", description = "Retorna uma lista de todas as tarefas cadastradas")
    @ApiResponse(responseCode = "200", description = "Lista de tarefas retornada com sucesso", content = @Content(mediaType = "application/json", schema = @Schema(implementation = TarefaCollectionResponseDto.class)))
    @ApiResponse(responseCode = "404", description = "Nenhuma tarefa encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = StandardError.class)))
    @ApiResponse(responseCode = "405", description = "Método HTTP não permitido para o recurso solicitado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = StandardError.class)))
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = StandardError.class)))
    @ApiResponse(responseCode = "401", description = "Token ausente ou inválido", content = @Content(mediaType = "application/json", schema = @Schema(implementation = StandardError.class)))
    @ApiResponse(responseCode = "403", description = "Acesso negado. O usuário não tem permissão para acessar o recurso solicitado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = StandardError.class)))
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<TarefaModel>>> getAllTarefas(
            @AuthenticationPrincipal Usuario usuario) {
        List<TarefaModel> tarefas = tarefaService.getAllTarefas(usuario.getId());
        CollectionModel<EntityModel<TarefaModel>> collection = assembler.toCollectionModel(tarefas);
        collection.add(linkTo(methodOn(TarefaController.class).getAllTarefas(usuario)).withSelfRel());
        collection.add(linkTo(methodOn(TarefaController.class).createTarefa(null, usuario)).withRel("create-tarefa"));
        return ResponseEntity.ok(collection);
    }

    @Operation(summary = "Busca uma tarefa pelo ID", description = "Retorna os detalhes de uma tarefa específica com base no ID fornecido")
    @ApiResponse(responseCode = "200", description = "Tarefa encontrada com sucesso", content = @Content(mediaType = "application/json", schema = @Schema(implementation = TarefaResponseDto.class)))
    @ApiStandardErrors
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<TarefaModel>> getTarefaById(@PathVariable UUID id,
            @AuthenticationPrincipal Usuario usuario) {
        List<TarefaModel> tarefa = tarefaService.getTarefaById(id, usuario.getId());
        if (tarefa.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        EntityModel<TarefaModel> entityModel = assembler.toModel(tarefa.get(0));
        entityModel.add(linkTo(methodOn(TarefaController.class).getAllTarefas(usuario)).withRel("all-tarefas"));
        return ResponseEntity.ok(entityModel);
    }

    @Operation(summary = "Atualiza uma tarefa pelo ID", description = "Atualiza os detalhes de uma tarefa específica com base no ID fornecido e nos dados fornecidos no corpo da requisição")
    @ApiResponse(responseCode = "200", description = "Tarefa Atualizada com sucesso", content = @Content(mediaType = "application/json", schema = @Schema(implementation = TarefaCollectionResponseDto.class)))
    @ApiStandardErrors
    @PutMapping("/{id}")
    public ResponseEntity<CollectionModel<EntityModel<TarefaModel>>> updateTarefa(@PathVariable UUID id,
            @RequestBody @Valid TarefaRecordDto tarefaRecordDto, @AuthenticationPrincipal Usuario usuario) {
        List<TarefaModel> updatedTarefa = tarefaService.updateTarefa(id, tarefaRecordDto, usuario.getId());
        if (updatedTarefa.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        CollectionModel<EntityModel<TarefaModel>> entityModel = assembler.toCollectionModel(updatedTarefa);
        entityModel.add(linkTo(methodOn(TarefaController.class).getAllTarefas(usuario)).withRel("all-tarefas"));
        return ResponseEntity.ok(entityModel);
    }

    @Operation(summary = "Deleta uma tarefa pelo ID", description = "Deleta uma tarefa específica com base no ID fornecido")
    @ApiResponse(responseCode = "200", description = "Tarefa deletada com sucesso", content = @Content(mediaType = "application/json", schema = @Schema(implementation = TarefaCollectionResponseDto.class)))
    @ApiStandardErrors
    @DeleteMapping("/{id}")
    public ResponseEntity<CollectionModel<EntityModel<TarefaModel>>> deleteTarefa(@PathVariable UUID id,
            @AuthenticationPrincipal Usuario usuario) {
        List<TarefaModel> deletedTarefa = tarefaService.deleteTarefa(id, usuario.getId());
        CollectionModel<EntityModel<TarefaModel>> entityModel = assembler.toCollectionModel(deletedTarefa);
        entityModel.add(linkTo(methodOn(TarefaController.class).getAllTarefas(usuario)).withRel("all-tarefas"));
        return ResponseEntity.ok(entityModel);
    }
}
