public class Book implements Checkable {// Book class implements Checkable interface

    private int bookID;
    private String title;
    private boolean available;

    public Book(int bookID, String title) throws InvalidLibraryDataException {

        if (bookID <= 0) {
            throw new InvalidLibraryDataException("Book ID must be positive.");
        }

        if (title == null || title.trim().isEmpty()) {
            throw new InvalidLibraryDataException("Book title cannot be empty.");
        }

        this.bookID = bookID;
        this.title = title;
        this.available = true;
    }

    public Book(Book b) {//copy constructor used to avoid sharing same object reference
        this.bookID = b.bookID;
        this.title = b.title;
        this.available = b.available;
    }

    @Override
    public boolean checkLimit() {
        return available;//reused method name from interface here (is the book available)
    }

    public void setAvailable(boolean available) {
        this.available = available;//change availability after borrow / return
    }

    public boolean isAvailable() {//alternative getter it returns boolean
        return available;
    }

    @Override// display full book info
    public String toString() {
        return "BookID: " + bookID + ", Title: " + title + ", Available: " + available;
    }

    public int getBookID() {
        return bookID;
    }

    public String getTitle() {
        return title;
    }
}
