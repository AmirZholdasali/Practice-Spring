package com.example.firstpractice.controller;

import com.example.firstpractice.dto.BookInfoResponse;
import com.example.firstpractice.dto.BookResponse;
import com.example.firstpractice.dto.ErrorResponse;
import com.example.firstpractice.service.BookInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/books")
public class BookInfoController {

    private final BookInfoService service;

    public BookInfoController(BookInfoService service){
        this.service = service;
    }

    @Operation(summary = "Find Book")
    @ApiResponse(responseCode = "200", description = "Found Book")
    @ApiResponse(responseCode = "404", description = "Book not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}/info")
    public BookInfoResponse one(@PathVariable Long id) {return service.getInfo(id);}
}
