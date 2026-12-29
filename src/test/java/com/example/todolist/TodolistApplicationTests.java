package com.example.todolist;

import com.example.todolist.dto.NoteRequest;
import com.example.todolist.dto.NoteResponseDto;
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

	@Autowired
	private NoteService noteService;

	@Test
	void contextLoads() {
		assertNotNull(noteService);
	}

	@Test
	void testNoteCrud() {

		int initialCount = noteService.listAll().size();

		NoteResponseDto first = noteService.add(new NoteRequest("First note", "First content"));
		NoteResponseDto second = noteService.add(new NoteRequest("Second note", "Second content"));

		assertTrue(first.id() > 0);
		assertTrue(second.id() > 0);
		assertNotEquals(first.id(), second.id());
		assertEquals(initialCount + 2, noteService.listAll().size());
		assertTrue(noteService.listAll().contains(first));

		NoteResponseDto saved = noteService.getById(first.id());
		assertEquals("First note", saved.title());
		assertEquals("First content", saved.content());

		noteService.update(first.id(), new NoteRequest("Updated title", "Updated content"));

		NoteResponseDto updated = noteService.getById(first.id());
		assertEquals(first.id(), updated.id());
		assertEquals("Updated title", updated.title());
		assertEquals("Updated content", updated.content());
		assertEquals(second, noteService.getById(second.id()));

		noteService.deleteById(first.id());
		assertEquals(initialCount + 1, noteService.listAll().size());

		noteService.deleteById(second.id());
		assertEquals(initialCount, noteService.listAll().size());
	}

	@Test
	void testGetNonExistingNote() {

		assertThrows(NoSuchElementException.class,
				() -> noteService.getById(-1L));
	}

	@Test
	void testUpdateNonExistingNote() {

		NoteRequest request = new NoteRequest("Test title", "Test content");
		assertThrows(NoSuchElementException.class,
				() -> noteService.update(-1L, request));
	}

	@Test
	void testDeleteNonExistingNote() {

		assertThrows(NoSuchElementException.class,
				() -> noteService.deleteById(-1L));
	}
}
