package com.bookstore.service;
import com.bookstore.dto.BookDTO;
import com.bookstore.entity.Book;
import com.bookstore.entity.Category;
import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor
public class BookService {
    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    public Page<BookDTO> getBooks(String keyword, Long categoryId, int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return bookRepository.searchBooks(keyword, categoryId, pageable).map(this::mapToDTO);
    }
    public BookDTO getBookById(Long id) {
        Book book = bookRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Book not found"));
        return mapToDTO(book);
    }
    public BookDTO addBook(BookDTO dto) {
        Category category = categoryRepository.findById(dto.getCategoryId()).orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        Book book = Book.builder().title(dto.getTitle()).author(dto.getAuthor()).price(dto.getPrice()).stock(dto.getStock()).imageUrl(dto.getImageUrl()).category(category).build();
        return mapToDTO(bookRepository.save(book));
    }
    public BookDTO updateBook(Long id, BookDTO dto) {
        Book book = bookRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Book not found"));
        Category category = categoryRepository.findById(dto.getCategoryId()).orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        book.setTitle(dto.getTitle()); book.setAuthor(dto.getAuthor()); book.setPrice(dto.getPrice()); book.setStock(dto.getStock()); book.setImageUrl(dto.getImageUrl()); book.setCategory(category);
        return mapToDTO(bookRepository.save(book));
    }
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Book not found"));
        bookRepository.delete(book);
    }
    private BookDTO mapToDTO(Book book) {
        return BookDTO.builder().id(book.getId()).title(book.getTitle()).author(book.getAuthor()).price(book.getPrice()).stock(book.getStock()).imageUrl(book.getImageUrl()).categoryId(book.getCategory().getId()).categoryName(book.getCategory().getName()).build();
    }
}