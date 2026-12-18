package com.todolist.list.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.todolist.list.dto.TarefaRecordDto;
import com.todolist.list.exceptions.TarefaNaoEncontradaException;
import com.todolist.list.model.TarefaModel;
import com.todolist.list.model.Usuario;
import com.todolist.list.repository.TarefaRepository;

@Service
public class TarefaService {

    private final TarefaRepository tarefaRepository;

    public TarefaService(TarefaRepository tarefaRepository) {
        this.tarefaRepository = tarefaRepository;
    }

    public List<TarefaModel> saveTarefa(TarefaRecordDto tarefa, Usuario usuario) {
        var tarefaModel = new TarefaModel();
        BeanUtils.copyProperties(tarefa, tarefaModel);
        tarefaModel.setUsuario(usuario);
        tarefaRepository.save(tarefaModel);
        return getAllTarefas(usuario.getId());
    }

    public List<TarefaModel> getAllTarefas(UUID usuarioId) {
        Sort s = Sort.by(Sort.Direction.ASC, "id");
        return tarefaRepository.findAllByUsuarioId(usuarioId, s);
    }

    public List<TarefaModel> getTarefaById(UUID id, UUID usuarioId) {
        Optional<TarefaModel> tarefaOptional = tarefaRepository.findByIdAndUsuarioId(id, usuarioId);
        if (tarefaOptional.isPresent()) {
            TarefaModel tarefa = tarefaOptional.get();
            return List.of(tarefa);
        } else {
            throw new TarefaNaoEncontradaException("Tarefa com ID " + id + " não encontrada.");
        }
    }

    public List<TarefaModel> updateTarefa(UUID id, TarefaRecordDto tarefa, UUID usuarioId) {
        Optional<TarefaModel> tarefaOptional = tarefaRepository.findByIdAndUsuarioId(id, usuarioId);
        if (tarefaOptional.isPresent()) {
            TarefaModel tarefaToUpdate = tarefaOptional.get();
            BeanUtils.copyProperties(tarefa, tarefaToUpdate);
            tarefaRepository.save(tarefaToUpdate);
            return getAllTarefas(usuarioId);
        } else {
            throw new TarefaNaoEncontradaException("Tarefa com ID " + id + " não encontrada.");
        }
    }

    public List<TarefaModel> deleteTarefa(UUID id, UUID usuarioId) {
        Optional<TarefaModel> tarefaOptional = tarefaRepository.findByIdAndUsuarioId(id, usuarioId);
        if (tarefaOptional.isPresent()) {
            TarefaModel tarefaToDelete = tarefaOptional.get();
            tarefaRepository.delete(tarefaToDelete);
            return getAllTarefas(usuarioId);
        } else {
            throw new TarefaNaoEncontradaException("Tarefa com ID " + id + " não encontrada.");
        }
    }
}
