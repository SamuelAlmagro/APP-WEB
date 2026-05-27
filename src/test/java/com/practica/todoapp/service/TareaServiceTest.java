package com.practica.todoapp.service;

import com.practica.todoapp.dto.TareaDTO;
import com.practica.todoapp.exception.GlobalExceptionHandler.TareaNotFoundException;
import com.practica.todoapp.model.Tarea;
import com.practica.todoapp.repository.TareaRepository;
import com.practica.todoapp.service.TareaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TareaServiceTest {

    @Mock
    private TareaRepository tareaRepository;

    @InjectMocks
    private TareaService tareaService;

    private Tarea tarea;
    private TareaDTO dto;

    @BeforeEach
    void setUp() {
        tarea = new Tarea("Estudiar Spring", "Repasar controladores");
        tarea.setId(1L);

        dto = new TareaDTO("Estudiar Spring", "Repasar controladores");
    }

    @Test
    void obtenerTodas_devuelveListaDeTareas() {
        when(tareaRepository.findAll()).thenReturn(List.of(tarea));

        List<Tarea> resultado = tareaService.obtenerTodas();

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getTitulo()).isEqualTo("Estudiar Spring");
    }

    @Test
    void obtenerPorId_existente_devuelveTarea() {
        when(tareaRepository.findById(1L)).thenReturn(Optional.of(tarea));

        Tarea resultado = tareaService.obtenerPorId(1L);

        assertThat(resultado.getTitulo()).isEqualTo("Estudiar Spring");
    }

    @Test
    void obtenerPorId_noExistente_lanzaExcepcion() {
        when(tareaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tareaService.obtenerPorId(99L))
                .isInstanceOf(TareaNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void crear_guardaYDevuelveTarea() {
        when(tareaRepository.save(any(Tarea.class))).thenReturn(tarea);

        Tarea resultado = tareaService.crear(dto);

        assertThat(resultado.getTitulo()).isEqualTo("Estudiar Spring");
        verify(tareaRepository, times(1)).save(any(Tarea.class));
    }

    @Test
    void completar_marcaTareaComoCompletada() {
        when(tareaRepository.findById(1L)).thenReturn(Optional.of(tarea));
        when(tareaRepository.save(any(Tarea.class))).thenReturn(tarea);

        Tarea resultado = tareaService.completar(1L);

        assertThat(resultado.isCompletada()).isTrue();
    }

    @Test
    void completar_noExistente_lanzaExcepcion() {
        when(tareaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tareaService.completar(99L))
                .isInstanceOf(TareaNotFoundException.class);
    }

    @Test
    void eliminar_existente_eliminaCorrectamente() {
        when(tareaRepository.existsById(1L)).thenReturn(true);

        tareaService.eliminar(1L);

        verify(tareaRepository, times(1)).deleteById(1L);
    }

    @Test
    void eliminar_noExistente_lanzaExcepcion() {
        when(tareaRepository.existsById(99L)).thenReturn(false);
        boolean resultado = tareaService.eliminar(99L);
        assertThat(resultado).isFalse();
    }
}