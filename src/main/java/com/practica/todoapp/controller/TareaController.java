    package com.practica.todoapp.controller;

    import com.practica.todoapp.dto.TareaDTO;
    import com.practica.todoapp.exception.GlobalExceptionHandler;
    import com.practica.todoapp.model.Tarea;
    import com.practica.todoapp.service.TareaService;
    import jakarta.validation.Valid;
    import org.springframework.http.HttpStatus;
    import org.springframework.http.ResponseEntity;
    import org.springframework.web.bind.annotation.*;

    import java.util.List;

    @RestController
    @RequestMapping("/api/tareas")
    @CrossOrigin(origins = "*")
    public class TareaController {

        private final TareaService tareaService;

        public TareaController(TareaService tareaService) {
            this.tareaService = tareaService;
        }

        @GetMapping
        public ResponseEntity<List<Tarea>> obtenerTodas(
                @RequestParam(required = false) Boolean completada) {
            List<Tarea> tareas = (completada != null)
                    ? tareaService.obtenerPorEstado(completada)
                    : tareaService.obtenerTodas();
            return ResponseEntity.ok(tareas);
        }

        @GetMapping("/{id}")
        public ResponseEntity<Tarea> obtenerPorId(@PathVariable Long id) {
            return ResponseEntity.ok(tareaService.obtenerPorId(id));
        }

        @PostMapping
        public ResponseEntity<Tarea> crear(@Valid @RequestBody TareaDTO dto) {
            return ResponseEntity.status(HttpStatus.CREATED).body(tareaService.crear(dto));
        }

        @PutMapping("/{id}")
        public ResponseEntity<Tarea> actualizar(
                @PathVariable Long id,
                @Valid @RequestBody TareaDTO dto) {
            return ResponseEntity.ok(tareaService.actualizar(id, dto));
        }

        @PatchMapping("/{id}/completar")
        public ResponseEntity<Tarea> completar(@PathVariable Long id) {
            return ResponseEntity.ok(tareaService.completar(id));
        }

        @DeleteMapping("/{id}")
        public ResponseEntity<Void> eliminar(@PathVariable Long id) {
            boolean eliminado = tareaService.eliminar(id);
            if (!eliminado) {
                throw new GlobalExceptionHandler.TareaNotFoundException(id);
            }
            return ResponseEntity.noContent().build();
        }
    }