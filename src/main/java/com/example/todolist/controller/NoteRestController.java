package com.example.todolist.controller;

import com.example.todolist.dto.NoteRequest;
import com.example.todolist.model.Note;
import com.example.todolist.service.NoteService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/notes")
public class NoteRestController {

    private final NoteService noteService;

    public NoteRestController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    public List<Note> list() {
        return noteService.listAll();
    }

    @GetMapping("/{id}")
    public Note get(@PathVariable("id")
                    @Positive(message = "ID must be greater than 0") long id) {
        return noteService.getById(id);
    }

    @PostMapping
    public ResponseEntity<Note> create(@Valid @RequestBody NoteRequest request) {
        Note note = new Note(request.title(), request.content());
        Note saved = noteService.add(note);
        URI location = URI.create("/api/notes/" + saved.getId());

        return ResponseEntity.created(location).body(saved);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable("id")
                       @Positive(message = "ID must be greater than 0") long id,
                       @Valid @RequestBody NoteRequest request) {

        Note note = new Note(request.title(), request.content());
        note.setId(id);

        noteService.update(note);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id")
                       @Positive(message = "ID must be greater than 0") long id) {
        noteService.deleteById(id);
    }

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> notFound(NoSuchElementException ex) {
        return Map.of("error", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> invalidBody(MethodArgumentNotValidException ex) {
        return Map.of("error", ex.getAllErrors().getFirst().getDefaultMessage());
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> invalidParameter(HandlerMethodValidationException ex) {
        return Map.of("error", ex.getAllErrors().getFirst().getDefaultMessage());
    }
}