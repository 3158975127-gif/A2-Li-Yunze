/**
 * Ride subclass of Attraction, also implements Inspectable (Part2‑5).
 * Execution rule for runOneCycle():
 * Can only run cycle when three conditions are all satisfied:
 * 1. Operator is assigned; 2. Waiting queue is not empty; 3. Not closed for inspection.
 */
public class Ride extends Attraction implements Inspectable {
    /** Flag true if ride facility is closed for safety inspection */
    private boolean closedForInspection;
    /** Text result of most recent inspection operation */
    private String lastInspectionResult;

    /**
     * Ride constructor delegates initialization to Attraction super‑class.
     * @param attractionId unique attraction id
     * @param name ride display name
     * @param maxPerCycle max visitors per execution cycle
     */
    public Ride(int attractionId, String name, int maxPerCycle) {
        super(attractionId, name, maxPerCycle);
        closedForInspection = false;
        lastInspectionResult = "No inspection performed";
    }

    // ========== Implementation for Inspectable interface ==========
    @Override
    public void startInspection() {
        closedForInspection = true;
        System.out.printf("[Ride‑%s] Inspection START → Facility closed for operation%n", getName());
    }

    @Override
    public void finishInspection() {
        closedForInspection = false;
        System.out.printf("[Ride‑%s] Inspection END → Facility reopened for operation%n", getName());
    }

    @Override
    public void recordInspectionResult(String result) {
        lastInspectionResult = (result == null || result.isBlank()) ? "No inspection result noted" : result;
        System.out.printf("[Ride‑%s] Saved inspection result: %s%n", getName(), lastInspectionResult);
    }

    @Override
    public boolean isClosedForInspection() {
        return closedForInspection;
    }

    // ========== Part5 implement abstract runOneCycle for Ride ==========
    @Override
    public void runOneCycle() {
        System.out.printf("\n>>>> Attempt to run cycle for RIDE: %s%n", getName());
        // Check rejection pre‑conditions
        if(getOperator() == null){
            System.out.println("❌ REJECTED: Ride has no assigned operator");
            return;
        }
        if(isClosedForInspection()){
            System.out.println("❌ REJECTED: Ride is currently closed for safety inspection");
            return;
        }
        if(waitingQueue.isEmpty()){
            System.out.println("❌ REJECTED: Ride waiting queue is empty; ride cannot run empty cycles");
            return;
        }

        // All pre‑conditions satisfied, perform cycle
        int takeCount = Math.min(getMaxPerCycle(), waitingQueue.size());
        System.out.printf("✅ Ride cycle starting, will serve %d visitors from queue%n", takeCount);
        for(int i=0; i < takeCount; i++){
            Visitor v = removeNextWaitingVisitor();
            if(v != null) recordServedVisitor(v);
        }
        incrementCycleCount();
        System.out.printf("✅ Ride cycle completed successfully. Total cycles for this ride = %d%n", getCyclesRun());
    }
}
