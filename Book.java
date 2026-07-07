public class Book extends LibraryItem {
    private int quantity;

    private String category;

    public Book(
            int id,
            String title,
            String author,
            int quantity,
            String category) {
        super(id, title, author);

        this.quantity = quantity;

        this.category = category;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(
            int quantity) {
        this.quantity = quantity;
    }

    public String getCategory() {
        return category;
    }

    @Override
    public String displayInfo() {
        return "Book ID: " + id +
                "\nTitle: " + title +
                "\nAuthor: " + author +
                "\nQuantity: " + quantity +
                "\nCategory: " + category;
    }
}