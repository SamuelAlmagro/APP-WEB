package com.practica.todoapp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.practica.todoapp.dto.TareaDTO;
import com.practica.todoapp.exception.GlobalExceptionHandler.TareaNotFoundException;
import com.practica.todoapp.model.Tarea;
import com.practica.todoapp.service.TareaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TareaController.class)
class TareaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TareaService tareaService;

    private Tarea tarea;

    @BeforeEach
    void setUp() {
        tarea = new Tarea("Estudiar Spring", "Repasar controladores");
        tarea.setId(1L);
    }

    @Test
    @WithMockUser
    void obtenerTodas_devuelveListaOk() throws Exception {
        when(tareaService.obtenerTodas()).thenReturn(List.of(tarea));

        mockMvc.perform(get("/api/tareas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Estudiar Spring"));
    }

    @Test
    @WithMockUser
    void obtenerPorId_existente_devuelveOk() throws Exception {
        when(tareaService.obtenerPorId(1L)).thenReturn(tarea);

        mockMvc.perform(get("/api/tareas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Estudiar Spring"));
    }

    @Test
    @WithMockUser
    void obtenerPorId_noExistente_devuelve404() throws Exception {
        when(tareaService.obtenerPorId(99L)).thenThrow(new TareaNotFoundException(99L));

        mockMvc.perform(get("/api/tareas/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("No se encontró la tarea con id: 99"));
    }

    @Test
    @WithMockUser
    void crear_valido_devuelve201() throws Exception {
        TareaDTO dto = new TareaDTO("Estudiar Spring", "Repasar controladores");
        when(tareaService.crear(any(TareaDTO.class))).thenReturn(tarea);

        mockMvc.perform(post("/api/tareas")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Estudiar Spring"));
    }

    @Test
    @WithMockUser
    void crear_sinTitulo_devuelve400() throws Exception {
        TareaDTO dto = new TareaDTO("", "Sin título");

        mockMvc.perform(post("/api/tareas")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    @WithMockUser
    void completar_existente_devuelveOk() throws Exception {
        tarea.setCompletada(true);
        when(tareaService.completar(1L)).thenReturn(tarea);

        mockMvc.perform(patch("/api/tareas/1/completar")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completada").value(true));
    }

    @Test
    @WithMockUser
    void eliminar_existente_devuelve204() throws Exception {
        when(tareaService.eliminar(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/tareas/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void eliminar_noExistente_devuelve404() throws Exception {
        when(tareaService.eliminar(99L)).thenReturn(false);

        mockMvc.perform(delete("/api/tareas/99")
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }
}