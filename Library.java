import java.util.ArrayList;

public class Library {

    ArrayList<Book> books = new ArrayList<>();
    ArrayList<Student> students = new ArrayList<>();
    ArrayList<String> issueRecords = new ArrayList<>();

    public void addBook(Book b) {
        books.add(b);
    }

    public void registerStudent(Student s) {
        students.add(s);
    }

    // Find Student
    public Student findStudentById(int id) {

        for (Student s : students) {

            if (s.getId() == id) {
                return s;
            }
        }

        return null;
    }

    public int getBookCount() {
        return books.size();
    }

    // Total Students
    public int getStudentCount() {
        return students.size();
    }

    // pura book list return kore
    public ArrayList<Book> getBooks() {
        return books;
    }

    public Book findBookById(int id) {
        for (Book b : books) {
            if (b.getId() == id) {
                return b;
            }
        }
        return null;
    }

    public Book findBookByTitle(String title) {
        for (Book b : books) {
            if (b.getTitle().equalsIgnoreCase(title)) {
                return b;
            }
        }
        return null;
    }

    public ArrayList<Book> searchBooks(String field, String query) {
        ArrayList<Book> results = new ArrayList<>();
        if (query == null || query.isBlank()) {
            return results;
        }
        switch (field) {
            case "ID" -> {
                try {
                    int id = Integer.parseInt(query.trim());
                    Book book = findBookById(id);
                    if (book != null) {
                        results.add(book);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            case "Title" -> {
                for (Book b : books) {
                    if (b.getTitle().toLowerCase().contains(query.toLowerCase())) {
                        results.add(b);
                    }
                }
            }
            case "Author" -> {
                for (Book b : books) {
                    if (b.getAuthor().toLowerCase().contains(query.toLowerCase())) {
                        results.add(b);
                    }
                }
            }
            case "Category" -> {
                for (Book b : books) {
                    if (b.getCategory().toLowerCase().contains(query.toLowerCase())) {
                        results.add(b);
                    }
                }
            }
            default -> {
                for (Book b : books) {
                    if (b.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                            b.getAuthor().toLowerCase().contains(query.toLowerCase()) ||
                            b.getCategory().toLowerCase().contains(query.toLowerCase())) {
                        results.add(b);
                    }
                }
            }
        }
        return results;
    }

    public ArrayList<Student> getStudents() {
        return students;
    }

    public ArrayList<String> getIssueRecords() {
        return issueRecords;
    }

    // issue Record add korse
    public void addIssueRecord(String r) {
        issueRecords.add(r);
    }

    // Show issue Record part
    public String showIssueRecords() {

        if (issueRecords.size() == 0) {
            return "No issued books yet.";
        }

        String data = "";

        for (String r : issueRecords) {
            data += r + "\n";
        }

        return data;
    }

    // Show Books
    public String showBooks() {

        String data = "";

        for (Book b : books) {
            data += b.displayInfo() + "\n\n";
        }

        return data;
    }

    // Show Students
    public String showStudents() {

        String data = "";

        for (Student s : students) {
            data += s.displayInfo() + "\n\n";
        }

        return data;
    }

    // Summary
    public String getAllDataSummary() {

        String data = "Books:\n";

        if (books.size() == 0) {
            data += "No books available.\n";
        } else {

            for (Book b : books) {
                data += b.getTitle() + " ID: " + b.getId() + "\n";
            }
        }

        data += "\nStudents:\n";

        if (students.size() == 0) {
            data += "No students registered.\n";
        } else {

            for (Student s : students) {
                data += s.getName() + " ID: " + s.getId() + "\n";
            }
        }

        return data;
    }

    // Update Book Quantity
    public String updateQuantity(int id, int qty) {

        for (Book b : books) {

            if (b.getId() == id) {

                b.setQuantity(qty);
                return "Quantity Updated";
            }
        }

        return "Book Not Found";
    }
}