package com.example.firstpractice.controller;

import com.example.firstpractice.domain.BookModel;
import com.example.firstpractice.dto.BookRequest;
import com.example.firstpractice.dto.BookResponse;
import com.example.firstpractice.dto.ErrorResponse;
import com.example.firstpractice.mapper.BookMapper;
import com.example.firstpractice.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.net.URI;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService service;
    private final BookMapper mapper;

    public BookController(BookService service, BookMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @Operation(summary = "Get list of books")
    @ApiResponse(responseCode = "200", description = "Found all books")
    @GetMapping
    public PagedModel<BookResponse> all(@ParameterObject Pageable pageable) {
        return new PagedModel<>(service.findAll(pageable).map(mapper::toResponse));
    }

    @Operation(summary = "Get one book by its ID")
    @ApiResponse(responseCode = "200", description = "Found book")
    @ApiResponse(responseCode = "404", description = "Book not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    public BookResponse one(@PathVariable Long id) {
        return mapper.toResponse(service.findById(id));
    }

    @SecurityRequirement(name = "bearer")
    @ApiResponse(responseCode = "401", description = "Missing or invalid token", content = @Content)
    @Operation(summary = "Create a new book")
    @ApiResponse(responseCode = "201", description = "The book was created")
    @ApiResponse(responseCode = "400", description = "Validation error",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    public ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest req) {
        BookModel created = service.create(mapper.fromRequest(req));
        return ResponseEntity.created(URI.create("/books/" + created.id()))
                .body(mapper.toResponse(created));
    }

    @SecurityRequirement(name = "bearer")
    @ApiResponse(responseCode = "401", description = "Missing or invalid token", content = @Content)
    @Operation(summary = "Update a book")
    @ApiResponse(responseCode = "200", description = "Updated")
    @ApiResponse(responseCode = "400", description = "Validation error",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Book not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping("/{id}")
    public BookResponse update(@PathVariable Long id, @Valid @RequestBody BookRequest req) {
        return mapper.toResponse(service.update(id, mapper.fromRequest(req)));
    }

    @SecurityRequirement(name = "bearer")
    @ApiResponse(responseCode = "401", description = "Missing or invalid token", content = @Content)
    @ApiResponse(responseCode = "403", description = "ADMIN role required", content = @Content)
    @Operation(summary = "Delete a book")
    @ApiResponse(responseCode = "204", description = "Book deleted")
    @ApiResponse(responseCode = "404", description = "Book not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}