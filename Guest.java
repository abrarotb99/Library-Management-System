public class Guest extends User {//inherited from user

    private int passDuration;//how many days user can use library
    private boolean hasborrowed = false;//guest allowed only one book

    public Guest(int userID, String name, Library library, int passDuration)
            throws InvalidLibraryDataException {

        super(userID, name, library);

        if (passDuration <= 0) {
            throw new InvalidLibraryDataException("Pass duration must be positive.");
        }

        this.passDuration = passDuration;
    }

    @Override
    public boolean borrowBook(Book b) {

        if (!hasborrowed && b.checkLimit()) {
            hasborrowed = true;
            b.setAvailable(false);
            System.out.println("Guest: " + name + " borrowed: " + b.getTitle());
            return true;
        } else if (hasborrowed) {
            System.out.println("Guest can only borrow one book.");
            return false;
        } else {
            System.out.println("Book is not available.");
            return false;
        }
    }

    @Override
    public String toString() {//add pass info
        return "Guest - " + super.toString() + ", Pass Duration: " + passDuration + " Days";
    }

    public int getPassDuration() {
        return passDuration;//access pass duration
    }

    public void setPassDuration(int passDuration) {
        this.passDuration = passDuration;
    }

    public boolean getHasBorrowed() {
        return hasborrowed;
    }

}
