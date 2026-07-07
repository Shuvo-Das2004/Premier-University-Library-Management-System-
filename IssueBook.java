public class IssueBook {
    private final Library library;

    public IssueBook(Library library) {
        this.library = library;
    }

    public String issueBook(int bookId, int studentId) {
        Student student = library.findStudentById(studentId);
        if (student == null) {
            return "Student is not registered";
        }
        for (Book b : library.getBooks()) {
            if (b.getId() == bookId) {
                if (b.getQuantity() > 0) {
                    b.setQuantity(b.getQuantity() - 1);
                    String record = "Book '" + b.getTitle() + "' (ID: " + b.getId() + ") issued to "
                            + student.getName() + " (Student ID: " + student.getId() + ")";
                    library.addIssueRecord(record);
                    return "Book issued successfully to registered student.";
                }
                return "Book not available";
            }
        }
        return "Book not found";
    }

    public String returnBook(int id) {
        for (Book b : library.getBooks()) {
            if (b.getId() == id) {
                b.setQuantity(b.getQuantity() + 1);
                return "Book Returned Successfully";
            }
        }
        return "Book Not Found";
    }
}
