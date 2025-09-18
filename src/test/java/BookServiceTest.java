import Repository.BookRepository;
import model.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import service.BookService;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class BookServiceTest {

    private BookRepository bookRepository;
    private BookService bookService;

    @BeforeEach
    void setUp() {
        bookRepository = Mockito.mock(BookRepository.class);
        bookService = new BookService(bookRepository);
    }

    @Test
    void testAddBook() {
        Book book = Book.builder()
                .id(1L)
                .title("Tu Hoang Lai")
                .author("Lee Hong Tuu")
                .price(100.0)
                .stockQuantity(10)
                .build();

        bookService.addBook(book);

        verify(bookRepository, times(1)).save(book);
    }

    @Test
    void testGetBookById() {
        Book book = Book.builder()
                .id(1L)
                .title("Tu Hoang Lai")
                .author("Lee Hong Tuu")
                .price(100.0)
                .stockQuantity(10)
                .build();

        when(bookRepository.findById(1)).thenReturn(book);

        Book found = bookService.getBookById(1);

        assertNotNull(found);
        assertEquals("Tu Hoang Lai", found.getTitle());
    }

    @Test
    void testGetAllBooks() {
        Book book1 = Book.builder().id(1L).title("Java").build();
        Book book2 = Book.builder().id(2L).title("Spring").build();

        when(bookRepository.findAll()).thenReturn(Arrays.asList(book1, book2));

        List<Book> books = bookService.getAllBooks();

        assertEquals(2, books.size());
        assertEquals("Java", books.get(0).getTitle());
        assertEquals("Spring", books.get(1).getTitle());
    }

    @Test
    void testRemoveBook() {
        bookService.removeBook(1);
        verify(bookRepository, times(1)).deleteById(1);
    }

    @Test
    void testUpdateBook() {
        Book book = Book.builder().id(1L).title("New Java").build();

        bookService.updateBook(book);
        verify(bookRepository, times(1)).update(book);
    }
}
