public abstract class Person {
    protected int id;

    protected String name;

    protected String department;

    public Person(
            int id,
            String name,
            String department) {
        this.id = id;

        this.name = name;

        this.department = department;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public abstract String displayInfo();
}