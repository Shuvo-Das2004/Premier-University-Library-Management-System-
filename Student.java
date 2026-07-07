public class Student extends Person {
    private String semester;

    public Student(
            int id,
            String name,
            String department,
            String semester) {
        super(id, name, department);

        this.semester = semester;
    }

    public String getSemester() {
        return semester;
    }

    @Override
    public String displayInfo() {
        return "Student ID: " + id +
                "\nName: " + name +
                "\nDepartment: " + department +
                "\nSemester: " + semester;
    }
}