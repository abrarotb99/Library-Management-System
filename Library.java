import java.io.*;
import java.util.Scanner;

class Node {// This class represents a node in the linked list.
    // Each node stores data and a reference to the next node.
    Object data;
    Node next;

    public Node(Object data) {
        this.data = data;
        this.next = null;
    }
}

class MyLinkedList {// This class is a custom linked list used
    // to store users and books in the library system.
    private Node head;

    // adds a new object to the end of the linked list.
    public void add(Object data) {
        Node newNode = new Node(data);

        if (head == null) {
            head = newNode;
        } else {
            Node current = head;
            while (current.next != null) {
                current = current.next;
            }
            current.next = newNode;
        }
    }

    //removes a user from the list using the user ID.
    public boolean removeByUserID(int id) {
        if (head == null) {
            return false;
        }

        User user = (User) head.data;
        if (user.getUserID() == id) {
            head = head.next;
            return true;
        }

        Node current = head;
        while (current.next != null) {
            User nextUser = (User) current.next.data;

            if (nextUser.getUserID() == id) {
                current.next = current.next.next;
                return true;
            }

            current = current.next;
        }

        return false;
    }

    public boolean removeByBookID(int id) {//removes a book from the list using the book ID.
        if (head == null) {
            return false;
        }

        Book book = (Book) head.data;
        if (book.getBookID() == id) {
            head = head.next;
            return true;
        }

        Node current = head;
        while (current.next != null) {
            Book nextBook = (Book) current.next.data;

            if (nextBook.getBookID() == id) {
                current.next = current.next.next;
                return true;
            }

            current = current.next;
        }

        return false;
    }

    public User searchUser(int id) {//searches for a user by ID.
        Node current = head;

        while (current != null) {
            User user = (User) current.data;

            if (user.getUserID() == id) {
                return user;
            }

            current = current.next;
        }

        return null;
    }

    public Book searchBook(int id) {//searches for a book by ID.
        Node current = head;

        while (current != null) {
            Book book = (Book) current.data;

            if (book.getBookID() == id) {
                return book;
            }

            current = current.next;
        }

        return null;
    }

    @Override
    public String toString() {// Returns all objects in the list, one per line.
        String result = "";
        Node current = head;

        while (current != null) {
            result += current.data + "\n";
            current = current.next;
        }

        return result;
    }

    public int countGraduateStudents() { // counts all graduate students recursively.
        return countGraduateStudentsRecursive(head);
    }

    private int countGraduateStudentsRecursive(Node current) {
        if (current == null) {// base case: end of the list
            return 0;
        }

        if (current.data instanceof GraduateStudent) {
            return 1 + countGraduateStudentsRecursive(current.next);
        }

        return countGraduateStudentsRecursive(current.next);
    }

    public int countLibrarians() {// Counts the librarians in the library.
        int count = 0;
        Node current = head;

        while (current != null) {
            if (current.data instanceof Librarian) {
                count++;
            }
            current = current.next;
        }

        return count;
    }

    public Node getHead() {
        return head;
    }

    public void clear() {// clear the linked list
        head = null;
    }
}

public class Library {// Stores and manages books and users.
    private MyLinkedList bookList;
    private MyLinkedList userList;

    public Library() { // Creates empty lists for books and users.
        bookList = new MyLinkedList();
        userList = new MyLinkedList();
    }

    public void saveBooksToFile() {// Saves all books in books.txt.

        try {
            PrintWriter writer = new PrintWriter("books.txt");// Opens the books file for writing.

            Node current = bookList.getHead();// Starts from the first book.

            while (current != null) {
                Book b = (Book) current.data;

                writer.println(
                        b.getBookID() + "," +
                        b.getTitle() + "," +
                        b.isAvailable());

                current = current.next;
            }

            writer.close();
        }

        catch (FileNotFoundException e) {// Checked exception handled in the same method.
            System.out.println("Error saving books.");
        }
    }

    public void saveUsersToFile() {// Saves all users in users.txt.

        try {
            PrintWriter writer = new PrintWriter("users.txt");

            Node current = userList.getHead();// Starts from the first user.

            while (current != null) {
                User u = (User) current.data;

                if (u instanceof GraduateStudent) {// Checks if the user is a graduate student.
                    GraduateStudent g = (GraduateStudent) u;
                    writer.println(
                            "GraduateStudent," +
                            g.getUserID() + "," +
                            g.name + "," +
                            g.getStudentID() + "," +
                            g.getResearchTopic() + "," +
                            g.getGpa());
                }

                else if (u instanceof Student) { // Checks if the user is a student.
                    Student s = (Student) u;
                    writer.println(
                            "Student," +
                            s.getUserID() + "," +
                            s.name + "," +
                            s.getStudentID() + "," +
                            s.getGpa());
                }

                else if (u instanceof Guest) {// Checks if the user is a guest.
                    Guest g = (Guest) u;
                    writer.println(
                            "Guest," +
                            g.getUserID() + "," +
                            g.name + "," +
                            g.getPassDuration());
                }

                else if (u instanceof Librarian) {// Checks if the user is a librarian.
                    Librarian l = (Librarian) u;
                    writer.println(
                            "Librarian," +
                            l.getUserID() + "," +
                            l.name + "," +
                            l.getEmployeeID());
                }

                current = current.next;
            }

            writer.close();
        }

        catch (FileNotFoundException ex) {
            System.out.println("Error saving users.");
        }
    }

    public void loadUsersFromFile() {// Loads users from users.txt.

        try {
            File file = new File("users.txt");

            if (!file.exists()) {// If the file does not exist, stop loading.
                return;
            }

            Scanner read = new Scanner(file);

            while (read.hasNextLine()) {
                String line = read.nextLine();
                String[] data = line.split(",");// Splits the line into parts.
                String type = data[0]; // Gets the user type.

                if (type.equals("Student")) {
                    int userID = Integer.parseInt(data[1]);
                    String name = data[2];
                    int studentID = Integer.parseInt(data[3]);
                    double gpa = Double.parseDouble(data[4]);

                    Student s = new Student(userID, name, this, studentID, gpa);
                    addUser(s);
                }

                else if (type.equals("GraduateStudent")) {
                    int userID = Integer.parseInt(data[1]);
                    String name = data[2];
                    int studentID = Integer.parseInt(data[3]);
                    String topic = data[4];
                    double gpa = Double.parseDouble(data[5]);

                    GraduateStudent g = new GraduateStudent(userID, name, this, studentID, topic, gpa);
                    addUser(g);
                }

                else if (type.equals("Guest")) {
                    int userID = Integer.parseInt(data[1]);
                    String name = data[2];
                    int duration = Integer.parseInt(data[3]);

                    Guest g = new Guest(userID, name, this, duration);
                    addUser(g);
                }

                else if (type.equals("Librarian")) {
                    int userID = Integer.parseInt(data[1]);
                    String name = data[2];
                    int employeeID = Integer.parseInt(data[3]);

                    Librarian l = new Librarian(userID, name, this, employeeID);
                    addUser(l);
                }
            }

            read.close();
        }

        catch (Exception ex) {
            System.out.println("Error loading users.");
        }
    }

    public void loadBooksFromFile() {// Loads books from books.txt.

        try {
            File file = new File("books.txt");

            if (!file.exists()) {
                return;
            }

            Scanner input = new Scanner(file);

            bookList.clear();// Clears the old book list before loading.

            while (input.hasNextLine()) {
                String line = input.nextLine();
                String[] data = line.split(",");

                int id = Integer.parseInt(data[0]);
                String title = data[1];
                boolean available = Boolean.parseBoolean(data[2]);// Reads book availability.

                Book b = new Book(id, title);
                b.setAvailable(available);// Restores the book availability.

                bookList.add(b);
            }

            input.close();
        }

        catch (Exception e) {
            System.out.println("Error loading books.");
        }
    }

    public boolean addUser(User u) {// Adds a new user after checking the data.
        if (u == null) {// Makes sure the user is not empty.
            throw new LibraryOperationException("Cannot add null user.");
        }

        if (findUser(u.getUserID()) != null) {// Checks if the user ID already exists.
            throw new LibraryOperationException("This user ID already exists.");
        }

        userList.add(u);
        return true;
    }

    public boolean addBook(Book b) {// Adds a new book after checking the data.
        if (b == null) {
            throw new LibraryOperationException("Cannot add null book.");
        }

        if (findBook(b.getBookID()) != null) { // Checks if the book ID already exists.
            throw new LibraryOperationException("This book ID already exists.");
        }

        bookList.add(new Book(b));
        return true;
    }

    public boolean removeUser(int id) {// Removes a user by ID.

        User user = findUser(id);

        if (user == null) {
            throw new LibraryOperationException("User not found.");
        }

        if (user instanceof Librarian && countLibrarians() == 1) {// Prevents removing the last librarian.
            throw new LibraryOperationException("Cannot remove the last librarian.");
        }

        userList.removeByUserID(id);
        return true;
    }

    public boolean removeBook(int id) {// Removes a book by ID.
        boolean removed = bookList.removeByBookID(id);

        if (!removed) {
            throw new LibraryOperationException("Book not found.");
        }

        return true;
    }

    public User findUser(int id) {// Searches for a user by ID.
        return userList.searchUser(id);
    }

    public Book findBook(int id) {// Searches for a book by ID.
        return bookList.searchBook(id);
    }

    public int calculateTotalGraduateStudents(int index) {// Counts all graduate students.
        return userList.countGraduateStudents();
    }

    public int countLibrarians() {// Counts all librarians.
        return userList.countLibrarians();
    }

    public String getBooksText() {// Returns only the books as text.
        String text = bookList.toString();
        if (text.isEmpty()) {
            return "No books in the library.";
        }
        return text;
    }

    public String getUsersText() {// Returns only the users as text.
        String text = userList.toString();
        if (text.isEmpty()) {
            return "No users in the library.";
        }
        return text;
    }

    @Override
    public String toString() {// Returns all books and users as text.
        return "Books:\n" + getBooksText() +
               "\nUsers:\n" + getUsersText();
    }
}
