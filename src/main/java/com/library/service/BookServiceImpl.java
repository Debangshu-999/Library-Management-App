package com.library.service;

import com.library.exception.*;
import com.library.model.Book;
import com.library.repository.BookRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    public BookServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    @Override
    public Optional<Book> findById(Long id) {
        return bookRepository.findById(id);
    }

    @Override
    public Book save(Book book, MultipartFile image) throws IOException {
        try {
            if (image != null && !image.isEmpty()) {
                book.setImage(image.getBytes());
            }
            return bookRepository.save(book);
        } catch (DataAccessException e) {
            throw new BookCreationException(e.getMessage(), e);
        }
    }

    @Override
    public Book update(Long id, Book updated, MultipartFile image) throws IOException {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
        try {
            book.setTitle(updated.getTitle());
            book.setAuthor(updated.getAuthor());
            book.setIsbn(updated.getIsbn());
            book.setAvailableCopies(updated.getAvailableCopies());
            if (image != null && !image.isEmpty()) {
                book.setImage(image.getBytes());
            }
            return bookRepository.save(book);
        } catch (DataAccessException e) {
            throw new BookUpdateException(e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) {
        bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
        try {
            bookRepository.deleteById(id);
        } catch (DataAccessException e) {
            throw new BookDeletionException(e.getMessage(), e);
        }
    }
}
