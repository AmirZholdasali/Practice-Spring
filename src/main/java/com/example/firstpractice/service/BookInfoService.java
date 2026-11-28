package com.example.firstpractice.service;

import com.example.firstpractice.client.OpenLibraryClient;
import com.example.firstpractice.client.OpenLibraryDoc;
import com.example.firstpractice.dto.BookInfoResponse;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class BookInfoService {

    private final BookService bookService;
    private final OpenLibraryClient openLibraryClient;

    private static final Logger log = LoggerFactory.getLogger(BookInfoService.class);

    public BookInfoService(BookService bookService, OpenLibraryClient openLibraryClient) {
        this.bookService = bookService;
        this.openLibraryClient = openLibraryClient;
    }

    public BookInfoResponse getInfo(Long id) {
        var book = bookService.findById(id);

        try {
            Optional<OpenLibraryDoc> found = openLibraryClient.findByTitle(book.title());

            if (found.isPresent()) {
                var doc = found.get();
                return new BookInfoResponse(doc.title(), doc.authorName(), doc.firstPublishYear());
            } else {
                return new BookInfoResponse(book.title(), List.of(), null);
            }
        } catch (RestClientException | CallNotPermittedException e) {
            log.warn("Open Library request failed for book '{}': {}", book.title(), e.getMessage());
            return new BookInfoResponse(book.title(), List.of(), null);
        }
    }
}
