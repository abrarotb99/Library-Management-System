public abstract class User {//general class only for inheritance

    protected int userID;//shared for all user
    protected String name;
    protected Library library;//link to system

    public User(int userID, String name, Library library) throws InvalidLibraryDataException {

        if (userID < 100 || userID > 999) {
            throw new InvalidLibraryDataException("User ID must be exactly 3 digits.");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new InvalidLibraryDataException("Name cannot be empty.");
        }

        this.userID = userID;
        this.name = name;
        this.library = library;
    }

    public abstract boolean borrowBook(Book b);//each inherited class has its own logic

    @Override
    public String toString() {//reused printing
        return "User ID: " + userID + ", Name: " + name;
    }

    public int getUserID() {
        return userID;//needed by other classes
    }

}
