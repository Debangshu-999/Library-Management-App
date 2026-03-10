package com.library.service;

import com.library.model.Book;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface BookService {
    List<Book> findAll();
    Optional<Book> findById(Long id);
    Book save(Book book, MultipartFile image) throws IOException;
    Book update(Long id, Book book, MultipartFile image) throws IOException;
    void deleteById(Long id);
}
