package com.example.firstpractice.service;

import com.example.firstpractice.client.OpenLibraryClient;
import com.example.firstpractice.domain.BookModel;
import com.example.firstpractice.dto.BookInfoResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.ResourceAccessException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookInfoServiceTest {

    @Mock
    private BookService bookService;

    @Mock
    private OpenLibraryClient openLibraryClient;

    @InjectMocks
    private BookInfoService bookInfoService;

    @Test
    void getInfo_whenOpenLibraryUnavailable_returnsFallback() {

        BookModel book = new BookModel(1L, "Clean Code", 464);  // ← подставь свой конструктор
        when(bookService.findById(1L)).thenReturn(book);
        when(openLibraryClient.findByTitle("Clean Code"))
                .thenThrow(new ResourceAccessException("timeout"));

        BookInfoResponse result = bookInfoService.getInfo(1L);

        assertThat(result.title()).isEqualTo("Clean Code");
        assertThat(result.authorName()).isEmpty();
        assertThat(result.firstPublishYear()).isNull();
    }

    @Test
    void getInfo_whenCircuitBreakerOpen_returnsFallback() {
        BookModel book = new BookModel(1L, "Clean Code", 464);
        when(bookService.findById(1L)).thenReturn(book);
        when(openLibraryClient.findByTitle("Clean Code"))
                .thenThrow(CallNotPermittedException.createCallNotPermittedException(
                        CircuitBreaker.ofDefaults("openlibrary")));

        BookInfoResponse result = bookInfoService.getInfo(1L);

        assertThat(result.title()).isEqualTo("Clean Code");
        assertThat(result.authorName()).isEmpty();
        assertThat(result.firstPublishYear()).isNull();
    }
}