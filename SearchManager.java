import java.util.ArrayList;
import java.util.List;

public class SearchManager {
    private final Library library;

    public SearchManager(Library library) {
        this.library = library;
    }

    public String searchBookById(int id) {
        for (Book b : library.getBooks()) {
            if (b.getId() == id) {
                return b.displayInfo();
            }
        }
        return "Book Not Found";
    }

    public String searchBookByTitle(String title) {
        for (Book b : library.getBooks()) {
            if (b.getTitle().equalsIgnoreCase(title)) {
                return b.displayInfo();
            }
        }
        return "Book Not Found";
    }

    public List<Book> searchBooks(String field, String query) {
        if (field == null || query == null) {
            return new ArrayList<>();
        }
        return library.searchBooks(field, query);
    }
}
