/**
 * Staff class represents park employee for Part1 and Part2.
 * Staff can perform inspection on any object implementing Inspectable interface.
 */
public class Staff {
    // Unique numeric staff ID
    private final int id;
    // Staff full name
    private final String name;
    // Staff age
    private final int age;
    // Job role description
    private final String role;

    /**
     * Constructor with input validation to prevent invalid staff instances.
     * @param id staff numeric id greater than zero
     * @param name staff name non‑null and non‑blank
     * @param age staff age >= 0
     * @param role job role cannot be blank
     */
    public Staff(int id, String name, int age, String role) {
        if(id <=0) throw new IllegalArgumentException("Staff ID must be greater than 0");
        if(name == null || name.isBlank()) throw new IllegalArgumentException("Staff name cannot be null or blank");
        if(age <0) throw new IllegalArgumentException("Staff age cannot be negative");
        if(role == null || role.isBlank()) throw new IllegalArgumentException("Staff role cannot be null or blank");

        this.id = id;
        this.name = name;
        this.age = age;
        this.role = role;
    }

    // Read‑only getters, no setters
    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getRole() { return role; }


    /**
     * Perform inspection on Inspectable item (polymorphic behaviour Part2).
     * Can accept Ride or Toilet, which have no inheritance relationship with each other.
     * @param item target facility to inspect
     * @param inspectionResult text summary for this inspection
     */
    public void performInspection(Inspectable item, String inspectionResult) {
        System.out.printf("\n[Staff %s (id:%d)] Starting inspection%n", this.name, this.id);
        item.startInspection();
        item.recordInspectionResult(inspectionResult);
        item.finishInspection();
        System.out.printf("[Staff %s] Inspection work completed%n", this.name);
    }

    @Override
    public String toString() {
        return "Staff{id=" + id + ", name='" + name + "', age=" + age + ", role='" + role + "'}";
    }

    /**
     * Convert staff object into CSV string for Part7 persistence storage.
     * For internal storage usage only.
     * @return csv formatted record
     */
    public String toCsv(){
        return id+","+name+","+age+","+role;
    }

    /**
     * Rebuild Staff instance from CSV string when loading from backup file.
     * For internal storage usage only.
     * @param csvLine csv record text
     * @return reconstructed Staff object
     */
    public static Staff fromCsv(String csvLine){
        String[] parts = csvLine.split(",");
        int id = Integer.parseInt(parts[0]);
        String name = parts[1];
        int age = Integer.parseInt(parts[2]);
        String role = parts[3];
        return new Staff(id,name,age,role);
    }
}
