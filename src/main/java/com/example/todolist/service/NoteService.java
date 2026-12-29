package com.example.todolist.service;

import com.example.todolist.dto.NoteRequest;
import com.example.todolist.dto.NoteResponseDto;
import com.example.todolist.model.Note;
import com.example.todolist.repository.NoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional(readOnly = true)
public class NoteService {

    private final NoteRepository noteRepository;

    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    public List<NoteResponseDto> listAll() {
        return noteRepository.findAll().stream()
                .map(NoteService::toDto)
                .toList();
    }

    public NoteResponseDto getById(long id) {
        return toDto(findNote(id));
    }

    @Transactional
    public NoteResponseDto add(NoteRequest request) {
        Note note = new Note(request.title(), request.content());
        return toDto(noteRepository.save(note));
    }

    @Transactional
    public void update(long id, NoteRequest request) {
        Note note = findNote(id);
        note.setTitle(request.title());
        note.setContent(request.content());
    }

    @Transactional
    public void deleteById(long id) {
        noteRepository.delete(findNote(id));
    }

    private Note findNote(long id) {
        return noteRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Note not found: " + id));
    }

    private static NoteResponseDto toDto(Note note) {
        return new NoteResponseDto(note.getId(), note.getTitle(), note.getContent());
    }
}
