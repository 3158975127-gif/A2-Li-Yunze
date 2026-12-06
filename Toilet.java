/**
 * Toilet facility for Part2.
 * Not a subclass of Attraction, but implements Inspectable so staff can perform inspection.
 */
public class Toilet implements Inspectable {
    // Unique facility identification number
    private final int facilityId;
    // Flag: true when toilet is closed for inspection
    private boolean closedForInspection;
    // Text record of most recent inspection outcome
    private String lastInspectionResult;

    /**
     * Toilet constructor with id validation.
     * @param facilityId unique facility id greater than zero
     */
    public Toilet(int facilityId) {
        if(facilityId <=0) throw new IllegalArgumentException("Facility ID must be greater than 0");
        this.facilityId = facilityId;
        this.closedForInspection = false;
        this.lastInspectionResult = "No inspection has been performed";
    }

    @Override
    public void startInspection() {
        closedForInspection = true;
        System.out.println("[Toilet‑"+facilityId+"] Inspection STARTED → Facility closed to public");
    }

    @Override
    public void finishInspection() {
        closedForInspection = false;
        System.out.println("[Toilet‑"+facilityId+"] Inspection FINISHED → Re‑opened to public");
    }

    @Override
    public void recordInspectionResult(String result) {
        if(result == null || result.isBlank()) result = "No inspection result recorded";
        this.lastInspectionResult = result;
        System.out.println("[Toilet‑"+facilityId+"] Saved inspection result: " + result);
    }

    @Override
    public boolean isClosedForInspection() {
        return closedForInspection;
    }

    public int getFacilityId(){
        return facilityId;
    }

    public String getLastInspectionResult(){
        return lastInspectionResult;
    }

    @Override
    public String toString() {
        return "Toilet{facilityId=" + facilityId + ", closedForInspection=" + closedForInspection +
                ", lastInspectResult='" + lastInspectionResult + "'}";
    }
}
