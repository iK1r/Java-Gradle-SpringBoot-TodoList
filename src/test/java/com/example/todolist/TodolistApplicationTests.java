package com.example.todolist;

import com.example.todolist.model.Note;
import com.example.todolist.service.NoteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TodolistApplicationTests {

	private final NoteService noteService;

	@Autowired
	public TodolistApplicationTests(NoteService noteService) {
		this.noteService = noteService;
	}

	@Test
	void contextLoads() {
		assertNotNull(noteService);
	}

	@Test
	void testNoteCrud() {

		// CREATE
		Note firstNote = new Note("First note", "First content");
		Note secondNote = new Note("Second note", "Second content");

		noteService.add(firstNote);
		noteService.add(secondNote);

		assertTrue(firstNote.getId() > 0);
		assertTrue(secondNote.getId() > 0);

		assertNotEquals(firstNote.getId(), secondNote.getId());

		// LIST ALL
		assertEquals(2, noteService.listAll().size());

		// READ
		Note savedNote = noteService.getById(firstNote.getId());

		assertEquals("First note", savedNote.getTitle());
		assertEquals("First content", savedNote.getContent());

		// UPDATE
		Note updatedNote = new Note(
				"Updated title",
				"Updated content"
		);

		updatedNote.setId(firstNote.getId());
		noteService.update(updatedNote);

		assertEquals("Updated title",
				noteService.getById(firstNote.getId()).getTitle());

		assertEquals("Updated content",
				noteService.getById(firstNote.getId()).getContent());

		// DELETE
		noteService.deleteById(firstNote.getId());

		assertEquals(1, noteService.listAll().size());

		noteService.deleteById(secondNote.getId());

		assertTrue(noteService.listAll().isEmpty());
	}

	@Test
	void testGetNonExistingNote() {

		assertThrows(NoSuchElementException.class,
				() -> noteService.getById(-1L));
	}

	@Test
	void testUpdateNonExistingNote() {

		Note note = new Note("Test title", "Test content");
		note.setId(-1L);

		assertThrows(NoSuchElementException.class,
				() -> noteService.update(note));
	}

	@Test
	void testDeleteNonExistingNote() {

		assertThrows(NoSuchElementException.class,
				() -> noteService.deleteById(-1L));
	}

	@Test
	void testGeneratedIdsAreSequential() {
		NoteService service = new NoteService();

		Note firstNote = service.add(
				new Note("First note", "First content")
		);

		Note secondNote = service.add(
				new Note("Second note", "Second content")
		);

		assertEquals(1L, firstNote.getId());
		assertEquals(2L, secondNote.getId());

		service.deleteById(secondNote.getId());

		Note thirdNote = service.add(
				new Note("Third note", "Third content")
		);

		assertEquals(3L, thirdNote.getId());
	}
}