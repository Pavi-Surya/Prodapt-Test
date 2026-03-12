package com.example.demo;

import com.example.demo.db.Book;
import com.example.demo.db.BookRepository;
import com.example.demo.google.GoogleBook;
import com.example.demo.google.GoogleBookService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;

@RestController
public class BookController {
    private final BookRepository bookRepository;
    private final GoogleBookService googleBookService;

    @Autowired
    public BookController(BookRepository bookRepository, GoogleBookService googleBookService) {
        this.bookRepository = bookRepository;
        this.googleBookService = googleBookService;
    }

    @GetMapping("/books")
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @PostMapping("/books/{googleId}")
    public ResponseEntity<Book> saveBook(@PathVariable String googleId) {
        GoogleBook googleBook = googleBookService.searchBooks(googleId, 1, 0);
        if (googleBook == null || googleBook.items() == null || googleBook.items().isEmpty())
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        GoogleBook.Item item = googleBook.items().get(0);
        if (item == null || item.volumeInfo() == null)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        String title = item.volumeInfo().title();
        Integer pageCount = item.volumeInfo().pageCount();
        String author = (item.volumeInfo().authors() != null && !item.volumeInfo().authors().isEmpty()) ? item.volumeInfo().authors().get(0) : null;
        Book book = new Book(item.id(), title, author, pageCount);
        Book savedBook = bookRepository.save(book);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedBook);
    }
    @GetMapping("/google")
    public GoogleBook searchGoogleBooks(@RequestParam("q") String query,
                                        @RequestParam(value = "maxResults", required = false) Integer maxResults,
                                        @RequestParam(value = "startIndex", required = false) Integer startIndex) {
        return googleBookService.searchBooks(query, maxResults, startIndex);
    }
}
