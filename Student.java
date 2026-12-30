public class Student extends User implements Checkable {//inheritance from user + implements interface for checking limit

    protected int studentID;//unique
    protected double gpa;//to decide limit
    protected int borrowedbooks;

    public Student(int userID, String name, Library library, int studentID, double gpa)
            throws InvalidLibraryDataException {

        super(userID, name, library);

        if (studentID < 1000 || studentID > 9999) {
            throw new InvalidLibraryDataException("Student ID must be exactly 4 digits.");
        }

        if (gpa < 0 || gpa > 5) {
            throw new InvalidLibraryDataException("GPA must be between 0 and 5.");
        }

        this.studentID = studentID;
        this.gpa = gpa;
        this.borrowedbooks = 0;
    }

    @Override
    public boolean borrowBook(Book b) {

        if (checkLimit() && b.checkLimit()) {
            borrowedbooks++;
            b.setAvailable(false);
            System.out.println(name + " borrowed " + b.getTitle());
            return true;
        } else if (!checkLimit()) {
            System.out.println(name + " cannot borrow more books(out of limit).");
            return false;
        } else {
            System.out.println("Book is not available.");
            return false;
        }
    }

    @Override
    public boolean checkLimit() {
        if (gpa >= 4.5) {
            return borrowedbooks < 5;
        } else {
            return borrowedbooks < 2;
        }
    }

    @Override//includes parent info
    public String toString() {
        return "Student - " + super.toString() + ", Student ID: " + studentID + ", GPA: " + gpa;
    }

    public int getStudentID() {
        return studentID;
    }

    public double getGpa() {
        return gpa;
    }

    public int getBorrowedbooks() {
        return borrowedbooks;
    }
}
