package com.example.todolist.service;

import com.example.todolist.model.Note;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Random;

@Service
public class NoteService {

    private final Map<Long, Note> notes = new HashMap<>();
    private final Random random = new Random();

    public synchronized List<Note> listAll() {
        List<Note> result = new ArrayList<>();

        for (Note note : notes.values()) {
            result.add(copyNote(note));
        }

        return result;
    }

    public synchronized Note add(Note note) {
        long id;

        do {
            id = random.nextLong(Long.MAX_VALUE) + 1;
        } while (notes.containsKey(id));

        note.setId(id);
        notes.put(id, copyNote(note));

        return note;
    }

    public synchronized void deleteById(long id) {
        if (!notes.containsKey(id)) {
            throw new NoSuchElementException(
                    "Note not found: " + id);
        }

        notes.remove(id);
    }

    public synchronized void update(Note note) {
        Note existingNote = notes.get(note.getId());

        if (existingNote == null) {
            throw new NoSuchElementException(
                    "Note not found: " + note.getId());
        }

        existingNote.setTitle(note.getTitle());
        existingNote.setContent(note.getContent());
    }

    public synchronized Note getById(long id) {
        Note note = notes.get(id);

        if (note == null) {
            throw new NoSuchElementException(
                    "Note not found: " + id);
        }

        return copyNote(note);
    }

    private Note copyNote(Note note) {
        Note copy = new Note(
                note.getTitle(),
                note.getContent()
        );

        copy.setId(note.getId());

        return copy;
    }
}