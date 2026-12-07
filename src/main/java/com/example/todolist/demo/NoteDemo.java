package com.example.todolist.demo;

import com.example.todolist.model.Note;
import com.example.todolist.service.NoteService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class NoteDemo {

    private final NoteService noteService;

    @Autowired
    public NoteDemo(NoteService noteService) {
        this.noteService = noteService;
    }

    @PostConstruct
    public void init() {

        System.out.println("\n--- Note CRUD Demo ---");

        // CREATE
        Note firstNote = new Note(
                "Learn Spring Boot",
                "Complete module 14 homework"
        );

        Note secondNote = new Note(
                "GitHub",
                "Upload Todo List project"
        );

        noteService.add(firstNote);
        noteService.add(secondNote);

        System.out.println("First note ID: " + firstNote.getId());
        System.out.println("Second note ID: " + secondNote.getId());

        // LIST ALL
        System.out.println("Total notes: " +
                noteService.listAll().size());

        // READ
        Note savedNote = noteService.getById(firstNote.getId());

        System.out.println("Title: " + savedNote.getTitle());
        System.out.println("Content: " + savedNote.getContent());

        // UPDATE
        Note updatedNote = new Note(
                "Spring Boot completed",
                "Module 14 homework is ready"
        );

        updatedNote.setId(firstNote.getId());
        noteService.update(updatedNote);

        System.out.println("Updated title: " +
                noteService.getById(firstNote.getId()).getTitle());

        System.out.println("Updated content: " +
                noteService.getById(firstNote.getId()).getContent());

        // DELETE
        noteService.deleteById(firstNote.getId());

        System.out.println("Notes after deletion: " +
                noteService.listAll().size());

        noteService.deleteById(secondNote.getId());

        System.out.println("Final number of notes: " +
                noteService.listAll().size());

        System.out.println("--- CRUD Demo completed ---\n");
    }
}