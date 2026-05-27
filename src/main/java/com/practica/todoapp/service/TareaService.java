package com.practica.todoapp.service;

import com.practica.todoapp.dto.TareaDTO;
import com.practica.todoapp.exception.GlobalExceptionHandler.TareaNotFoundException;
import com.practica.todoapp.model.Tarea;
import com.practica.todoapp.repository.TareaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TareaService {

    private final TareaRepository tareaRepository;

    public TareaService(TareaRepository tareaRepository) {
        this.tareaRepository = tareaRepository;
    }

    public List<Tarea> obtenerTodas() {
        return tareaRepository.findAll();
    }

    public Tarea obtenerPorId(Long id) {
        return tareaRepository.findById(id)
                .orElseThrow(() -> new TareaNotFoundException(id));
    }

    public Tarea crear(TareaDTO dto) {
        Tarea tarea = new Tarea();
        tarea.setTitulo(dto.getTitulo());
        tarea.setDescripcion(dto.getDescripcion());
        tarea.setCompletada(false);
        return tareaRepository.save(tarea);
    }

    public Tarea actualizar(Long id, TareaDTO dto) {
        return tareaRepository.findById(id).map(tarea -> {
            tarea.setTitulo(dto.getTitulo());
            tarea.setDescripcion(dto.getDescripcion());
            tarea.setCompletada(dto.isCompletada());
            return tareaRepository.save(tarea);
        }).orElseThrow(() -> new TareaNotFoundException(id));
    }

    public Tarea completar(Long id) {
        return tareaRepository.findById(id).map(tarea -> {
            tarea.setCompletada(true);
            return tareaRepository.save(tarea);
        }).orElseThrow(() -> new TareaNotFoundException(id));
    }

    public boolean eliminar(Long id) {
        if (tareaRepository.existsById(id)) {
            tareaRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public List<Tarea> obtenerPorEstado(boolean completada) {
        return tareaRepository.findByCompletada(completada);
    }
}