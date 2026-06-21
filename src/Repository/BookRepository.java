package Repository;

import Exception.BookNotFoundException;
import Model.Book;

import java.util.ArrayList;
import java.util.List;

public class BookRepository implements Repository<Book, Integer>{

    private final List<Book> books = new ArrayList<>();

    public BookRepository() {
    }

    @Override

    public void add(Book item) {
        books.add(item);
    }

    @Override

    public void remove(Integer id) {
        Book book = findById(id);
        books.remove(book);
        }

    @Override

    public void clear() {
        books.clear();
    }

    @Override

    public Book findById(Integer id) {
        for (Book book : books) {
            if (book.getUniqueId() == id) {
                return book;
            }
        } throw new BookNotFoundException("No book found with ID " + id);
    }

    @Override

    public List<Book> findAll() {
        return new ArrayList<>(books);
    }
}
