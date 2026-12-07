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

    public List<Note> listAll() {
        return new ArrayList<>(notes.values());
    }

    public Note add(Note note) {
        long id;

        do {
            id = random.nextLong(Long.MAX_VALUE) + 1;
        } while (notes.containsKey(id));

        note.setId(id);
        notes.put(id, note);

        return note;
    }

    public void deleteById(long id) {
        if (!notes.containsKey(id)) {
            throw new NoSuchElementException(
                    "Note not found: " + id);
        }

        notes.remove(id);
    }

    public void update(Note note) {
        Note existingNote = getById(note.getId());

        existingNote.setTitle(note.getTitle());
        existingNote.setContent(note.getContent());
    }

    public Note getById(long id) {
        Note note = notes.get(id);

        if (note == null) {
            throw new NoSuchElementException(
                    "Note not found: " + id);
        }

        return note;
    }
}