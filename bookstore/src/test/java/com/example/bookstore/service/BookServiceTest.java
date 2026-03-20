package com.example.bookstore.service;

import com.example.bookstore.dto.BookDto;
import com.example.bookstore.exception.ApiException;
import com.example.bookstore.exception.ResourceNotFoundException;
import com.example.bookstore.model.Book;
import com.example.bookstore.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    private Book book;
    private BookDto bookDto;

    @BeforeEach
    void setUp() {
        book = Book.builder()
                .id(1L)
                .title("Effective Java")
                .author("Joshua Bloch")
                .genre("Programming")
                .isbn("978-0134685991")
                .price(new BigDecimal("45.00"))
                .stockQuantity(100)
                .build();

        bookDto = BookDto.builder()
                .title("Effective Java")
                .author("Joshua Bloch")
                .genre("Programming")
                .isbn("978-0134685991")
                .price(new BigDecimal("45.00"))
                .stockQuantity(100)
                .build();
    }

    @Test
    void getAllBooks_WithoutSearch_ShouldReturnPagedBooks() {
        Page<Book> bookPage = new PageImpl<>(List.of(book));
        when(bookRepository.findAll(any(PageRequest.class))).thenReturn(bookPage);

        Page<BookDto> result = bookService.getAllBooks(0, 10, null);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Effective Java", result.getContent().get(0).getTitle());
    }

    @Test
    void getBookById_WhenBookExists_ShouldReturnBookDto() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        BookDto result = bookService.getBookById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Effective Java", result.getTitle());
    }

    @Test
    void getBookById_WhenBookDoesNotExist_ShouldThrowException() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookService.getBookById(1L));
    }

    @Test
    void createBook_WhenIsbnIsUnique_ShouldReturnSavedBook() {
        when(bookRepository.existsByIsbn(bookDto.getIsbn())).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenReturn(book);

        BookDto result = bookService.createBook(bookDto);

        assertNotNull(result);
        assertEquals("Effective Java", result.getTitle());
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void createBook_WhenIsbnExists_ShouldThrowException() {
        when(bookRepository.existsByIsbn(bookDto.getIsbn())).thenReturn(true);

        assertThrows(ApiException.class, () -> bookService.createBook(bookDto));
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void updateBook_WhenBookExists_ShouldReturnUpdatedBook() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(any(Book.class))).thenReturn(book);

        bookDto.setTitle("Updated Title");
        BookDto result = bookService.updateBook(1L, bookDto);

        assertNotNull(result);
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void deleteBook_WhenBookExists_ShouldDeleteBook() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        bookService.deleteBook(1L);

        verify(bookRepository).delete(book);
    }
}
