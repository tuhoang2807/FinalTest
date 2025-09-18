package Repository;

import model.Book;
import java.util.List;

public interface BookRepository {
    void save(Book book);
    Book findById(int id);
    List<Book> findAll();
    void deleteById(int id);
    void update(Book book);
}
