package service;

import Repository.BookRepository;
import model.Book;
import java.util.List;

public class BookService {
    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public void addBook(Book book) {
        bookRepository.save(book);
    }

    public Book getBookById(int id) {
        return bookRepository.findById(id);
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public void removeBook(int id) {
        bookRepository.deleteById(id);
    }

    public void updateBook(Book book) {
        bookRepository.update(book);
    }
}
