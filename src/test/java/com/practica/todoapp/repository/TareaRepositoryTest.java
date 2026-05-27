package com.practica.todoapp.repository;

import com.practica.todoapp.model.Tarea;
import com.practica.todoapp.repository.TareaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TareaRepositoryTest {

    @Autowired
    private TareaRepository tareaRepository;

    private Tarea tarea;

    @BeforeEach
    void setUp() {
        tareaRepository.deleteAll();
        tarea = new Tarea("Estudiar Spring", "Repasar controladores");
        tareaRepository.save(tarea);
    }

    @Test
    void findAll_devuelveTareas() {
        List<Tarea> tareas = tareaRepository.findAll();
        assertThat(tareas).hasSize(1);
    }

    @Test
    void findById_existente_devuelveTarea() {
        Optional<Tarea> resultado = tareaRepository.findById(tarea.getId());
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getTitulo()).isEqualTo("Estudiar Spring");
    }

    @Test
    void findByCompletada_devuelveSoloPendientes() {
        List<Tarea> pendientes = tareaRepository.findByCompletada(false);
        assertThat(pendientes).hasSize(1);
        assertThat(pendientes.get(0).isCompletada()).isFalse();
    }

    @Test
    void findByCompletada_devuelveSoloCompletadas() {
        tarea.setCompletada(true);
        tareaRepository.save(tarea);

        List<Tarea> completadas = tareaRepository.findByCompletada(true);
        assertThat(completadas).hasSize(1);
        assertThat(completadas.get(0).isCompletada()).isTrue();
    }

    @Test
    void findByTituloContainingIgnoreCase_encuentraPorTitulo() {
        List<Tarea> resultado = tareaRepository.findByTituloContainingIgnoreCase("spring");
        assertThat(resultado).hasSize(1);
    }

    @Test
    void delete_eliminaTarea() {
        tareaRepository.deleteById(tarea.getId());
        assertThat(tareaRepository.findById(tarea.getId())).isEmpty();
    }
}