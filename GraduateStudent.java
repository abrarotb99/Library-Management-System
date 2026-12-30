public class GraduateStudent extends Student {//inheritance: it is a subclass of class Student

    private String researchTopic;//only for graduate student

    public GraduateStudent(int userID, String name, Library library, int studentID,
                           String researchTopic, double gpa)
            throws InvalidLibraryDataException {

        super(userID, name, library, studentID, gpa);

        if (researchTopic == null || researchTopic.trim().isEmpty()) {
            throw new InvalidLibraryDataException("Research topic cannot be empty.");
        }

        this.researchTopic = researchTopic;
    }

    @Override
    public boolean borrowBook(Book b) {
        return super.borrowBook(b);//reuse student behavior
    }

    @Override
    public String toString() {
        return "Graduate Student - User ID: " + userID +
               ", Name: " + name +
               ", Student ID: " + studentID +
               ", GPA: " + gpa +
               ", Research Topic: " + researchTopic;
    }

    public String getResearchTopic() {
        return researchTopic;//access private attribute
    }

    public void setResearchTopic(String researchTopic) {
        this.researchTopic = researchTopic;//modify research topic
    }

}
