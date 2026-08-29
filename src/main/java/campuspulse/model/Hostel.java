package campuspulse.model;

/**
 * A hostel whose utility consumption is monitored by CampusPulse.
 *
 * Fields name, capacity, currentStudents and vacatedStudents are mutable so
 * that admins can edit hostel information at runtime. Available beds are
 * derived: capacity - currentStudents.
 */
public class Hostel {

    private final int id;
    private String name;
    private int capacity;
    private final int floors;
    private int currentStudents;
    private int vacatedStudents;

    public Hostel(int id, String name, int capacity, int floors) {
        this(id, name, capacity, floors, 0, 0);
    }

    public Hostel(int id, String name, int capacity, int floors,
                  int currentStudents, int vacatedStudents) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
        this.floors = floors;
        this.currentStudents = currentStudents;
        this.vacatedStudents = vacatedStudents;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int getFloors() {
        return floors;
    }

    public int getCurrentStudents() {
        return currentStudents;
    }

    public void setCurrentStudents(int currentStudents) {
        this.currentStudents = currentStudents;
    }

    public int getVacatedStudents() {
        return vacatedStudents;
    }

    public void setVacatedStudents(int vacatedStudents) {
        this.vacatedStudents = vacatedStudents;
    }

    /** Available beds = total capacity - current student count. */
    public int getAvailableBeds() {
        return capacity - currentStudents;
    }

    @Override
    public String toString() {
        return name;
    }
}
