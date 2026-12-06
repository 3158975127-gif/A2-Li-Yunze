import java.util.Objects;

/**
 * Visitor class represents a theme‑park visitor for Part1.
 * Implements Comparable to support sorting visitors by age.
 * This is an immutable class: all fields are final, no setters exist to prevent invalid object state.
 */
public class Visitor implements Comparable<Visitor> {
    // Unique numeric visitor ID
    private final int id;
    // Visitor full name
    private final String name;
    // Visitor age
    private final int age;
    // Ticket category: child / adult / senior
    private final String ticketType;

    /**
     * Full parameter constructor with input validation to reject invalid visitor instances.
     * @param id visitor unique numeric ID, must be greater than zero
     * @param name visitor name, cannot be null or blank
     * @param age visitor age, cannot be negative
     * @param ticketType visitor ticket category, cannot be null or blank
     */
    public Visitor(int id, String name, int age, String ticketType) {
        if(id <= 0) throw new IllegalArgumentException("Visitor ID must be greater than 0");
        if(name == null || name.isBlank()) throw new IllegalArgumentException("Visitor name cannot be null or blank");
        if(age < 0) throw new IllegalArgumentException("Visitor age cannot be negative");
        if(ticketType == null || ticketType.isBlank()) throw new IllegalArgumentException("Ticket type cannot be null or blank");

        this.id = id;
        this.name = name;
        this.age = age;
        this.ticketType = ticketType;
    }

    // -------------------- Getters only, no setters for immutability --------------------
    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getTicketType() { return ticketType; }

    /**
     * Implementation of Comparable: sort visitors ascending by age (Part‑1 requirement).
     * @param other another visitor instance
     * @return comparison integer result
     */
    @Override
    public int compareTo(Visitor other) {
        return Integer.compare(this.age, other.age);
    }

    /**
     * Two Visitor objects are considered equal if they share identical unique id.
     * Required for Collection contains(), HashSet deduplication in Part4 and Part6.
     * @param o object to compare
     * @return true if same visitor
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Visitor visitor = (Visitor) o;
        return id == visitor.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Override toString for human‑readable console print output.
     * @return formatted string containing all visitor fields
     */
    @Override
    public String toString() {
        return "Visitor{id=" + id + ", name='" + name + "', age=" + age + ", ticket='" + ticketType + "'}";
    }

    /**
     * Serialize visitor object to one CSV record line for Part7 file persistence.
     * For internal storage usage only, do not call within business logic.
     * @return CSV formatted string representing this visitor
     */
    public String toCsv(){
        return id + "," + name + "," + age + "," + ticketType;
    }

    /**
     * Reconstruct Visitor instance from CSV text line when loading backup file (Part7).
     * For internal storage usage only, do not call within business logic.
     * @param csvLine single csv record line
     * @return reconstructed Visitor object
     */
    public static Visitor fromCsv(String csvLine){
        String[] parts = csvLine.split(",");
        int id = Integer.parseInt(parts[0]);
        String name = parts[1];
        int age = Integer.parseInt(parts[2]);
        String ticket = parts[3];
        return new Visitor(id,name,age,ticket);
    }
}
