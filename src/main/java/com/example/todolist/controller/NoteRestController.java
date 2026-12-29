package com.example.todolist.controller;

import com.example.todolist.dto.NoteRequest;
import com.example.todolist.dto.NoteResponseDto;
import com.example.todolist.service.NoteService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/notes")
public class NoteRestController {

    private final NoteService noteService;

    public NoteRestController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    public ResponseEntity<List<NoteResponseDto>> list() {
        return ResponseEntity.ok(noteService.listAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<NoteResponseDto> get(
            @PathVariable("id") @Positive(message = "ID must be greater than 0") long id) {
        return ResponseEntity.ok(noteService.getById(id));
    }

    @PostMapping
    public ResponseEntity<NoteResponseDto> create(@Valid @RequestBody NoteRequest request) {
        NoteResponseDto saved = noteService.add(request);
        URI location = URI.create("/api/notes/" + saved.id());
        return ResponseEntity.created(location).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @PathVariable("id") @Positive(message = "ID must be greater than 0") long id,
            @Valid @RequestBody NoteRequest request) {
        noteService.update(id, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable("id") @Positive(message = "ID must be greater than 0") long id) {
        noteService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
