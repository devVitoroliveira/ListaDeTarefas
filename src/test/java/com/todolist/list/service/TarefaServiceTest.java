package com.todolist.list.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;

import com.todolist.list.dto.TarefaRecordDto;
import com.todolist.list.exceptions.TarefaNaoEncontradaException;
import com.todolist.list.model.TarefaModel;
import com.todolist.list.model.Usuario;
import com.todolist.list.repository.TarefaRepository;

@ExtendWith(MockitoExtension.class)
public class TarefaServiceTest {

    @Mock
    TarefaRepository tarefaRepository;

    @InjectMocks
    TarefaService tarefaService;

    @Test
    @DisplayName("testSaveTarefaSuccess")
    void testSaveTarefaSuccess() {

        TarefaRecordDto tarefaRecordDto = new TarefaRecordDto("Tarefa 1", "Descrição 1", true, 1);

        Usuario usuario = new Usuario(
                "usuario@gmail.com",
                "senha123",
                "ROLE_USER");
        usuario.setId(UUID.randomUUID());

        TarefaModel tarefaModel = new TarefaModel();
        tarefaModel.setId(UUID.randomUUID());
        tarefaModel.setNome(tarefaRecordDto.nome());
        tarefaModel.setDescricao(tarefaRecordDto.descricao());
        tarefaModel.setRealizado(tarefaRecordDto.realizado());
        tarefaModel.setPrioridade(tarefaRecordDto.prioridade());
        tarefaModel.setUsuario(usuario);

        List<TarefaModel> tarefas = List.of(tarefaModel);

        when(tarefaRepository.save(any(TarefaModel.class))).thenReturn(tarefaModel);
        when(tarefaRepository.findAllByUsuarioId(eq(usuario.getId()), eq(Sort.by(Sort.Direction.ASC, "id"))))
                .thenReturn(tarefas);

        List<TarefaModel> savedTarefas = tarefaService.saveTarefa(tarefaRecordDto, usuario);

        assertThat(savedTarefas).hasSize(1);
        assertThat(savedTarefas.get(0).getNome()).isEqualTo("Tarefa 1");
        assertThat(savedTarefas.get(0).getId()).isEqualTo(tarefaModel.getId());
        assertThat(savedTarefas.get(0).getUsuario()).isNotNull();
        verify(tarefaRepository).save(argThat(tarefa -> tarefa.getUsuario() != null &&
                tarefa.getUsuario().getId().equals(usuario.getId()) &&
                tarefa.getNome().equals(tarefaRecordDto.nome()) &&
                tarefa.getDescricao().equals(tarefaRecordDto.descricao()) &&
                tarefa.isRealizado() == tarefaRecordDto.realizado() &&
                tarefa.getPrioridade() == tarefaRecordDto.prioridade()));
        verify(tarefaRepository).findAllByUsuarioId(eq(usuario.getId()),
                eq(Sort.by(Sort.Direction.ASC, "id")));
        verifyNoMoreInteractions(tarefaRepository);
    }

    @Test
    @DisplayName("testSaveTarfefaDataIntegrityViolationException")
    void testSaveTarefaFailDataIntegrityViolationException() {

        TarefaRecordDto tarefaRecordDto = new TarefaRecordDto("Tarefa 1", "Descrição 1", true, 1);
        Usuario usuario = new Usuario(
                "usuario@gmail.com",
                "senha123",
                "ROLE_USER");
        usuario.setId(UUID.randomUUID());

        when(tarefaRepository.save(any(TarefaModel.class)))
                .thenThrow(new DataIntegrityViolationException("Erro de integridade"));

        assertThrows(DataIntegrityViolationException.class, () -> tarefaService.saveTarefa(tarefaRecordDto, usuario));
        verify(tarefaRepository).save(any(TarefaModel.class));
        verify(tarefaRepository, never()).findAllByUsuarioId(eq(usuario.getId()),
                eq(Sort.by(Sort.Direction.ASC, "id")));

    }

    @Test
    @DisplayName("testGetAllTarefasEmpty")
    void testGetAllTarefasEmpty() {
        List<TarefaModel> tarefas = List.of();
        UUID usuarioId = UUID.randomUUID();
        when(tarefaRepository.findAllByUsuarioId(eq(usuarioId), eq(Sort.by(Sort.Direction.ASC, "id"))))
                .thenReturn(tarefas);
        List<TarefaModel> tarefasResult = tarefaService.getAllTarefas(usuarioId);
        assertThat(tarefasResult).isNotNull();
        assertThat(tarefasResult).isEmpty();
        verify(tarefaRepository).findAllByUsuarioId(eq(usuarioId), eq(Sort.by(Sort.Direction.ASC, "id")));
    }

    @Test
    @DisplayName("testGetAllTarefasSuccess")
    void testGetAllTarefasSuccess() {
        List<TarefaModel> tarefas = List.of(new TarefaModel());
        UUID usuarioId = UUID.randomUUID();
        when(tarefaRepository.findAllByUsuarioId(eq(usuarioId), eq(Sort.by(Sort.Direction.ASC, "id"))))
                .thenReturn(tarefas);
        List<TarefaModel> tarefasResult = tarefaService.getAllTarefas(usuarioId);
        assertThat(tarefasResult).isNotNull();
        assertThat(tarefasResult).hasSize(1);
        verify(tarefaRepository).findAllByUsuarioId(eq(usuarioId), eq(Sort.by(Sort.Direction.ASC, "id")));
    }

    @Test
    @DisplayName("testGetTarefaByIdSuccess")
    void testGetTarefaByIdSuccess() {
        UUID id = UUID.randomUUID();
        UUID usuarioId = UUID.randomUUID();

        TarefaModel tarefaMock = new TarefaModel();
        tarefaMock.setId(id);
        tarefaMock.setNome("Tarefa Teste");
        tarefaMock.setDescricao("Descrição");
        tarefaMock.setPrioridade(3);
        tarefaMock.setRealizado(true);

        when(tarefaRepository.findByIdAndUsuarioId(id, usuarioId)).thenReturn(Optional.of(tarefaMock));

        // 4. Execução
        List<TarefaModel> resultado = tarefaService.getTarefaById(id, usuarioId);

        assertThat(resultado).isNotNull();
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getId()).isEqualTo(id);
        assertThat(resultado.get(0).getNome()).isEqualTo("Tarefa Teste");
        assertThat(resultado.get(0).getPrioridade()).isEqualTo(3);
        assertThat(resultado.get(0).isRealizado()).isTrue();

        verify(tarefaRepository).findByIdAndUsuarioId(id, usuarioId);
    }

    @Test
    @DisplayName("testGetTarefaByIdNotFound")
    void testGetTarefaByIdNotFound() {
        UUID id = UUID.randomUUID();
        UUID usuarioId = UUID.randomUUID();
        when(tarefaRepository.findByIdAndUsuarioId(id, usuarioId))
                .thenThrow(new TarefaNaoEncontradaException("Tarefa não encontrada"));
        assertThrows(TarefaNaoEncontradaException.class, () -> tarefaService.getTarefaById(id, usuarioId));
        verify(tarefaRepository).findByIdAndUsuarioId(id, usuarioId);
    }

    @Test
    @DisplayName("testUpdateTarefaSucess")
    void testUpdateTarefaSucess() {
        UUID id = UUID.randomUUID();
        UUID usuarioId = UUID.randomUUID();
        TarefaRecordDto tarefaRecordDto = new TarefaRecordDto("Tarefa 1", "Descrição 1", true, 1);

        TarefaModel tarefaModel2 = new TarefaModel();
        tarefaModel2.setId(id);
        tarefaModel2.setNome("Tarefa 2");
        tarefaModel2.setDescricao("Descrição 2");
        tarefaModel2.setRealizado(false);
        tarefaModel2.setPrioridade(2);

        TarefaModel tarefaModel = new TarefaModel();
        tarefaModel.setId(id);
        tarefaModel.setNome(tarefaRecordDto.nome());
        tarefaModel.setDescricao(tarefaRecordDto.descricao());
        tarefaModel.setRealizado(tarefaRecordDto.realizado());
        tarefaModel.setPrioridade(tarefaRecordDto.prioridade());

        List<TarefaModel> tarefas = List.of(tarefaModel);
        when(tarefaRepository.findByIdAndUsuarioId(id, usuarioId)).thenReturn(Optional.of(tarefaModel2));
        when(tarefaRepository.save(any(TarefaModel.class))).thenReturn(tarefaModel);
        when(tarefaRepository.findAllByUsuarioId(eq(usuarioId), eq(Sort.by(Sort.Direction.ASC, "id"))))
                .thenReturn(tarefas);
        List<TarefaModel> tarefasResult = tarefaService.updateTarefa(id, tarefaRecordDto, usuarioId);
        assertThat(tarefasResult).isNotNull();
        assertThat(tarefasResult).hasSize(1);
        assertThat(tarefasResult.get(0).getNome()).isEqualTo("Tarefa 1");
        assertThat(tarefasResult.get(0).getDescricao()).isEqualTo("Descrição 1");
        assertThat(tarefasResult.get(0).isRealizado()).isEqualTo(true);
        assertThat(tarefasResult.get(0).getPrioridade()).isEqualTo(1);
        verify(tarefaRepository).findByIdAndUsuarioId(id, usuarioId);
        verify(tarefaRepository).save(any(TarefaModel.class));
        verify(tarefaRepository).findAllByUsuarioId(eq(usuarioId), eq(Sort.by(Sort.Direction.ASC, "id")));
        verifyNoMoreInteractions(tarefaRepository);
    }

    @Test
    @DisplayName("testUpdateTarefaNotFound")
    void testUpdateTarefaNotFound() {
        UUID id = UUID.randomUUID();
        UUID usuarioId = UUID.randomUUID();
        TarefaRecordDto tarefaRecordDto = new TarefaRecordDto("Tarefa 1", "Descrição 1", true, 1);
        when(tarefaRepository.findByIdAndUsuarioId(id, usuarioId))
                .thenThrow(new TarefaNaoEncontradaException("Tarefa não encontrada"));
        assertThrows(TarefaNaoEncontradaException.class,
                () -> tarefaService.updateTarefa(id, tarefaRecordDto, usuarioId));
        verify(tarefaRepository).findByIdAndUsuarioId(id, usuarioId);
        verify(tarefaRepository, never()).save(any(TarefaModel.class));
        verify(tarefaRepository, never()).findAllByUsuarioId(eq(usuarioId), eq(Sort.by(Sort.Direction.ASC, "id")));
        verifyNoMoreInteractions(tarefaRepository);
    }

    @Test
    @DisplayName("testUpdateTarefaDataIntegrityViolationException")
    void testUpdateTarefaDataIntegrityViolationException() {
        UUID id = UUID.randomUUID();
        UUID usuarioId = UUID.randomUUID();
        TarefaRecordDto tarefaRecordDto = new TarefaRecordDto("Tarefa 1", "Descrição 1", true, 1);
        when(tarefaRepository.findByIdAndUsuarioId(id, usuarioId))
                .thenReturn(Optional.of(new TarefaModel()));
        when(tarefaRepository.save(any(TarefaModel.class)))
                .thenThrow(new DataIntegrityViolationException("Erro ao salvar"));
        assertThrows(DataIntegrityViolationException.class,
                () -> tarefaService.updateTarefa(id, tarefaRecordDto, usuarioId));
        verify(tarefaRepository).findByIdAndUsuarioId(id, usuarioId);
        verify(tarefaRepository).save(any(TarefaModel.class));
        verifyNoMoreInteractions(tarefaRepository);
    }

    @Test
    @DisplayName("testDeleteTarefaSucess")
    void testDeleteTarefaSucess() {
        UUID id = UUID.randomUUID();
        UUID usuarioId = UUID.randomUUID();
        TarefaModel tarefaModel = new TarefaModel();
        tarefaModel.setId(id);
        tarefaModel.setNome("Tarefa 1");
        tarefaModel.setDescricao("Descrição 1");
        tarefaModel.setRealizado(false);
        tarefaModel.setPrioridade(2);
        List<TarefaModel> tarefas = List.of();
        when(tarefaRepository.findByIdAndUsuarioId(id, usuarioId)).thenReturn(Optional.of(tarefaModel));
        when(tarefaRepository.findAllByUsuarioId(eq(usuarioId), eq(Sort.by(Sort.Direction.ASC, "id"))))
                .thenReturn(tarefas);

        List<TarefaModel> tarefasResult = tarefaService.deleteTarefa(id, usuarioId);
        assertThat(tarefasResult).isNotNull();
        assertThat(tarefasResult).isEmpty();
        verify(tarefaRepository).findByIdAndUsuarioId(id, usuarioId);
        verify(tarefaRepository).delete(any(TarefaModel.class));
        verify(tarefaRepository).findAllByUsuarioId(eq(usuarioId), eq(Sort.by(Sort.Direction.ASC, "id")));
    }

    @Test
    @DisplayName("testDeleteTarefaIdNotFound")
    void testDeleteTarefaIdNotFound() {
        UUID id = UUID.randomUUID();
        UUID usuarioId = UUID.randomUUID();
        when(tarefaRepository.findByIdAndUsuarioId(id, usuarioId))
                .thenThrow(new TarefaNaoEncontradaException("Tarefa não encontrada"));
        assertThrows(TarefaNaoEncontradaException.class, () -> tarefaService.deleteTarefa(id, usuarioId));
        verify(tarefaRepository).findByIdAndUsuarioId(id, usuarioId);
        verify(tarefaRepository, never()).delete(any(TarefaModel.class));
        verify(tarefaRepository, never()).findAllByUsuarioId(eq(usuarioId), eq(Sort.by(Sort.Direction.ASC, "id")));
    }
}
