package com.example.bookstore.service;

import com.example.bookstore.dto.BookDto;
import com.example.bookstore.exception.ApiException;
import com.example.bookstore.exception.ResourceNotFoundException;
import com.example.bookstore.model.Book;
import com.example.bookstore.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    public Page<BookDto> getAllBooks(int page, int size, String search) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Book> books;
        
        if (search != null && !search.isEmpty()) {
            books = bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(search, search, pageable);
        } else {
            books = bookRepository.findAll(pageable);
        }
        
        return books.map(this::mapToDto);
    }

    public BookDto getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        return mapToDto(book);
    }

    public BookDto createBook(BookDto bookDto) {
        if (bookRepository.existsByIsbn(bookDto.getIsbn())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Book with ISBN already exists");
        }
        Book book = mapToEntity(bookDto);
        Book savedBook = bookRepository.save(book);
        return mapToDto(savedBook);
    }

    public BookDto updateBook(Long id, BookDto bookDto) {
        Book existingBook = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));

        existingBook.setTitle(bookDto.getTitle());
        existingBook.setAuthor(bookDto.getAuthor());
        existingBook.setGenre(bookDto.getGenre());
        
        // Only update ISBN if it has changed and is not taken
        if (!existingBook.getIsbn().equals(bookDto.getIsbn())) {
            if (bookRepository.existsByIsbn(bookDto.getIsbn())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Book with ISBN already exists");
            }
            existingBook.setIsbn(bookDto.getIsbn());
        }
        
        existingBook.setPrice(bookDto.getPrice());
        existingBook.setDescription(bookDto.getDescription());
        existingBook.setStockQuantity(bookDto.getStockQuantity());
        existingBook.setImageUrl(bookDto.getImageUrl());

        Book updatedBook = bookRepository.save(existingBook);
        return mapToDto(updatedBook);
    }

    public void deleteBook(Long id) {
        Book existingBook = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        bookRepository.delete(existingBook);
    }

    // Helper mapping methods
    private BookDto mapToDto(Book book) {
        return BookDto.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .genre(book.getGenre())
                .isbn(book.getIsbn())
                .price(book.getPrice())
                .description(book.getDescription())
                .stockQuantity(book.getStockQuantity())
                .imageUrl(book.getImageUrl())
                .build();
    }

    private Book mapToEntity(BookDto dto) {
        return Book.builder()
                .title(dto.getTitle())
                .author(dto.getAuthor())
                .genre(dto.getGenre())
                .isbn(dto.getIsbn())
                .price(dto.getPrice())
                .description(dto.getDescription())
                .stockQuantity(dto.getStockQuantity())
                .imageUrl(dto.getImageUrl())
                .build();
    }
}
