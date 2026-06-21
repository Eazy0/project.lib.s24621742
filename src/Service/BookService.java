package Service;

import Model.Book;
import Repository.BookRepository;
import Util.SearchUtil;

import java.util.Comparator;
import java.util.List;

public class BookService extends BaseService{

    private final BookRepository books;

    public BookService(AuthService auth, BookRepository books) {
        super(auth);
        this.books = books;

    }

    public List<Book> listAll() {
        requireLogin();
        return books.findAll();
    }

    public Book getByID(int id){
        requireLogin();
        return books.findById(id);
    }

    public List<Book> find (String option, String value) {
        requireLogin();
        return SearchUtil.find(books.findAll(), option, value);
    }

    public List<Book> sort (String option, boolean ascending){
        requireLogin();
        Comparator<Book> cmp = comparatorFor(option);
        if (!ascending) cmp = cmp.reversed();
        return Util.SortUtil.sorted(books.findAll(), cmp);
    }

    public int add(String author, String title, String genre, String desc, int year, String keywords, float rating){
        requireAdmin();
        int id = nextId();
        books.add( new Book (author, title, genre, desc, year, keywords, rating, id));
        return id;
    }

    public void remove(int id){
        requireAdmin();
        books.remove(id);
    }

    private int nextId() {
    int max = 0;
    for (Book b : books.findAll()) max = Math.max(max, b.getUniqueId());
    return max + 1;
}

    private Comparator<Book> comparatorFor(String option) {
        switch (option) {
            case "title":  return (a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle());
            case "author": return (a, b) -> a.getAuthor().compareToIgnoreCase(b.getAuthor());
            case "year":   return (a, b) -> Integer.compare(a.getYear(), b.getYear());
            case "rating": return (a, b) -> Float.compare(a.getRating(), b.getRating());
            default: throw new IllegalArgumentException("Unknown sort option: " + option);
        }
    }

}
