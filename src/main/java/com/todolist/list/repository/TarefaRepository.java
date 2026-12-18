package com.todolist.list.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import com.todolist.list.model.TarefaModel;

public interface TarefaRepository extends JpaRepository<TarefaModel, UUID> {
    List<TarefaModel> findByUsuarioId(UUID usuarioId);

    Optional<TarefaModel> findByIdAndUsuarioId(UUID id, UUID usuarioId);

    List<TarefaModel> findAllByUsuarioId(UUID usuarioId, Sort s);
}
