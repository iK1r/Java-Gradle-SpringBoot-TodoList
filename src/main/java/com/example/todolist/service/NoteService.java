package com.example.todolist.service;

import com.example.todolist.model.Note;
import com.example.todolist.repository.NoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class NoteService {

    private final NoteRepository noteRepository;

    @Autowired
    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    public List<Note> listAll() {
        return noteRepository.findAll();
    }

    public Note add(Note note) {
        return noteRepository.save(note);
    }

    public Note getById(long id) {
        return noteRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Note not found: " + id));
    }

    @Transactional
    public void update(Note note) {
        Note existingNote = getById(note.getId());

        existingNote.setTitle(note.getTitle());
        existingNote.setContent(note.getContent());
    }

    @Transactional
    public void deleteById(long id) {
        Note note = getById(id);
        noteRepository.delete(note);
    }
}