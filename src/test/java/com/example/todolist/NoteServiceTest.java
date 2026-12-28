package com.example.todolist;

import com.example.todolist.model.Note;
import com.example.todolist.service.NoteService;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NoteServiceTest {

    @Test
    void deletingOneNoteKeepsTheOtherAvailable() {
        NoteService service = new NoteService();
        Note first = service.add(new Note("First", "Keep this note"));
        Note second = service.add(new Note("Second", "Delete this note"));

        service.deleteById(second.getId());

        assertThrows(NoSuchElementException.class, () -> service.getById(second.getId()));
        assertEquals(1, service.listAll().size());

        Note remaining = service.getById(first.getId());
        assertEquals("First", remaining.getTitle());
        assertEquals("Keep this note", remaining.getContent());
    }
}
