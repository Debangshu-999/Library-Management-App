package com.library.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.model.Book;
import com.library.service.BookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;
    private final ObjectMapper objectMapper;

    public BookController(BookService bookService, ObjectMapper objectMapper) {
        this.bookService = bookService;
        this.objectMapper = objectMapper;
    }

    @GetMapping
    public List<Book> getAll() {
        return bookService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> getById(@PathVariable Long id) {
        return bookService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<Book> create(
            @RequestParam("book") String bookJson,
            @RequestParam(value = "image", required = false) MultipartFile image) throws IOException {
        Book book = objectMapper.readValue(bookJson, Book.class);
        return ResponseEntity.ok(bookService.save(book, image));
    }

    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public ResponseEntity<Book> update(
            @PathVariable Long id,
            @RequestParam("book") String bookJson,
            @RequestParam(value = "image", required = false) MultipartFile image) throws IOException {
        Book book = objectMapper.readValue(bookJson, Book.class);
        return ResponseEntity.ok(bookService.update(id, book, image));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        bookService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
