
package com.library.book_service.service;

import com.library.book_service.entity.Book;
import com.library.book_service.repository.BookRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public Flux<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public Mono<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    public Mono<Book> addBook(Book book) {
        return bookRepository.existsByIsbn(book.getIsbn())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(
                                new IllegalArgumentException("ISBN already exists")
                        );
                    }
                    book.setAvailable(true);
                    return bookRepository.save(book);
                });
    }

    public Mono<Book> updateBook(Long id, Book updatedBook) {
        return bookRepository.findById(id)
                .switchIfEmpty(Mono.error(
                        new IllegalArgumentException("Book not found")
                ))
                .flatMap(book -> {
                    book.setTitle(updatedBook.getTitle());
                    book.setAuthor(updatedBook.getAuthor());
                    book.setIsbn(updatedBook.getIsbn());
                    book.setDescription(updatedBook.getDescription());
                    return bookRepository.save(book);
                });
    }

    public Mono<Void> deleteBook(Long id) {
        return bookRepository.deleteById(id);
    }

    public Mono<Book> updateAvailability(Long id, Boolean available) {
        return bookRepository.findById(id)
                .switchIfEmpty(Mono.error(
                        new IllegalArgumentException("Book not found")
                ))
                .flatMap(book -> {
                    book.setAvailable(available);
                    return bookRepository.save(book);
                });
    }
}
