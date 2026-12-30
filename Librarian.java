public class Librarian extends User {//inheritance from user

    private int employeeID;//unique id

    public Librarian(int userID, String name, Library library, int employeeID)
            throws InvalidLibraryDataException {

        super(userID, name, library);

        if (employeeID < 1000 || employeeID > 9999) {
            throw new InvalidLibraryDataException("Employee ID must be exactly 4 digits.");
        }

        this.employeeID = employeeID;
    }

    public void manageInventory() {//special behavior to manage books
        System.out.println("Librarian Inventory has been managed.");
    }

    public void issueFine(User u, double amount) {//librarian can interact with other users
        System.out.println("Fine issued to user ID " + u.getUserID() + ": " + amount + " SAR");
    }

    @Override
    public boolean borrowBook(Book b) {//librarian not allowed to borrow
        System.out.println("Librarian cannot borrow books.");
        return false;
    }

    @Override
    public String toString() {//employee info
        return "Librarian - " + super.toString() + ", Employee ID: " + employeeID;
    }

    public int getEmployeeID() {
        return employeeID;//access id
    }

    public void setEmployeeID(int employeeID) {
        this.employeeID = employeeID;//modify
    }

}
