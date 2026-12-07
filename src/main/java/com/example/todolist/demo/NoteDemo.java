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
        noteService.add(new Note(
                "Learn Spring MVC",
                "Complete module 15 homework"
        ));

        noteService.add(new Note(
                "Learn Thymeleaf",
                "Create HTML templates for notes"
        ));

        noteService.add(new Note(
                "GitHub project",
                "Upload the updated Todo List application"
        ));
    }
}