package com.bookstore.controller;
import com.bookstore.dto.BookDTO;
import com.bookstore.service.BookService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/books") @RequiredArgsConstructor @Tag(name = "Books")
public class BookController {
    private final BookService bookService;
    @GetMapping public ResponseEntity<Page<BookDTO>> getBooks(@RequestParam(required = false) String search, @RequestParam(required = false) Long categoryId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(defaultValue = "id") String sortBy, @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(bookService.getBooks(search, categoryId, page, size, sortBy, sortDir));
    }
    @GetMapping("/{id}") public ResponseEntity<BookDTO> getBookById(@PathVariable Long id) { return ResponseEntity.ok(bookService.getBookById(id)); }
    @PostMapping public ResponseEntity<BookDTO> addBook(@Valid @RequestBody BookDTO dto) { return new ResponseEntity<>(bookService.addBook(dto), HttpStatus.CREATED); }
    @PutMapping("/{id}") public ResponseEntity<BookDTO> updateBook(@PathVariable Long id, @Valid @RequestBody BookDTO dto) { return ResponseEntity.ok(bookService.updateBook(id, dto)); }
    @DeleteMapping("/{id}") public ResponseEntity<String> deleteBook(@PathVariable Long id) { bookService.deleteBook(id); return ResponseEntity.ok("Book deleted"); }
}