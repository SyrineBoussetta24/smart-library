
package com.library.loan_service.client;

import com.library.loan_service.dto.BookResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "book-service")
public interface BookClient {

    @GetMapping("/api/books/{id}")
    BookResponse getBookById(@PathVariable("id") Long id);

    @PatchMapping("/api/books/{id}/availability")
    BookResponse updateAvailability(
            @PathVariable("id") Long id,
            @RequestParam("available") Boolean available
    );
}
