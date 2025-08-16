package com.example.bookmanager;

import com.example.bookmanager.model.Book;
import com.example.bookmanager.repository.BookRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for BookController
 * 
 * @SpringBootTest: Loads full application context
 * @AutoConfigureWebMvc: Configures MockMvc
 */
@SpringBootTest
@AutoConfigureWebMvc
class BookControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private BookRepository bookRepository;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        objectMapper = new ObjectMapper();
        
        // Clean database before each test
        bookRepository.deleteAll();
    }

    @Test
    void testGetAllBooks() throws Exception {
        // Given
        Book book1 = new Book("Test Book 1", "Test Author 1", "123456789");
        Book book2 = new Book("Test Book 2", "Test Author 2", "987654321");
        bookRepository.save(book1);
        bookRepository.save(book2);

        // When & Then
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Test Book 1"))
                .andExpect(jsonPath("$[1].title").value("Test Book 2"));
    }

    @Test
    void testGetBookById() throws Exception {
        // Given
        Book book = new Book("Test Book", "Test Author", "123456789");
        Book savedBook = bookRepository.save(book);

        // When & Then
        mockMvc.perform(get("/api/books/" + savedBook.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title").value("Test Book"))
                .andExpect(jsonPath("$.author").value("Test Author"))
                .andExpect(jsonPath("$.isbn").value("123456789"));
    }

    @Test
    void testCreateBook() throws Exception {
        // Given
        Book newBook = new Book("New Book", "New Author", "111111111");
        String bookJson = objectMapper.writeValueAsString(newBook);

        // When & Then
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title").value("New Book"))
                .andExpect(jsonPath("$.author").value("New Author"))
                .andExpect(jsonPath("$.isbn").value("111111111"));
    }

    @Test
    void testUpdateBook() throws Exception {
        // Given
        Book originalBook = new Book("Original Title", "Original Author", "123456789");
        Book savedBook = bookRepository.save(originalBook);
        
        Book updatedBook = new Book("Updated Title", "Updated Author", "123456789");
        String bookJson = objectMapper.writeValueAsString(updatedBook);

        // When & Then
        mockMvc.perform(put("/api/books/" + savedBook.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title").value("Updated Title"))
                .andExpect(jsonPath("$.author").value("Updated Author"));
    }

    @Test
    void testDeleteBook() throws Exception {
        // Given
        Book book = new Book("Book to Delete", "Author", "123456789");
        Book savedBook = bookRepository.save(book);

        // When & Then
        mockMvc.perform(delete("/api/books/" + savedBook.getId()))
                .andExpect(status().isNoContent());

        // Verify book is deleted
        mockMvc.perform(get("/api/books/" + savedBook.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void testHealthCheck() throws Exception {
        mockMvc.perform(get("/api/books/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("Book Manager API is running!"));
    }
}