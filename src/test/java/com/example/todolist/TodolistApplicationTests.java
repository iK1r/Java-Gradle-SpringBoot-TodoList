package com.example.todolist;

import com.example.todolist.model.Note;
import com.example.todolist.service.NoteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:todolist_test"
})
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

		int initialCount = noteService.listAll().size();

		// CREATE
		Note firstNote = new Note("First note", "First content");
		Note secondNote = new Note("Second note", "Second content");

		noteService.add(firstNote);
		noteService.add(secondNote);

		assertTrue(firstNote.getId() > 0);
		assertTrue(secondNote.getId() > 0);

		assertNotEquals(firstNote.getId(), secondNote.getId());

		// LIST ALL
		assertEquals(initialCount + 2, noteService.listAll().size());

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

		assertEquals(initialCount + 1, noteService.listAll().size());

		noteService.deleteById(secondNote.getId());

		assertEquals(initialCount, noteService.listAll().size());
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
}