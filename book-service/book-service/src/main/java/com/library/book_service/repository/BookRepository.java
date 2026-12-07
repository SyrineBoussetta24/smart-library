
package com.library.book_service.repository;

import com.library.book_service.entity.Book;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface BookRepository extends ReactiveCrudRepository<Book, Long> {

    Mono<Book> findByIsbn(String isbn);

    Mono<Boolean> existsByIsbn(String isbn);
}
