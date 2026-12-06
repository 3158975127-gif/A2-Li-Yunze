/**
 * Show subclass of Attraction (Part2‑5).
 * Does NOT implement Inspectable interface; shows do not require safety inspection.
 * Execution rule: run cycle as long as operator exists, even when zero visitors are waiting in queue.
 */
public class Show extends Attraction {
    /**
     * Show constructor delegates setup to Attraction super‑class.
     * @param attractionId attraction unique id
     * @param name show title name
     * @param maxPerCycle max visitors admitted per show performance
     */
    public Show(int attractionId, String name, int maxPerCycle) {
        super(attractionId, name, maxPerCycle);
    }

    /**
     * Implement abstract runOneCycle for Show performance business rule (Part5).
     * Only rejection condition: no assigned operator. Empty audience is permitted.
     */
    @Override
    public void runOneCycle() {
        System.out.printf("\n>>>> Attempt to run cycle for SHOW: %s%n", getName());
        if(getOperator() == null){
            System.out.println("❌ REJECTED: Show performance requires assigned operator");
            return;
        }

        int takeCount = Math.min(getMaxPerCycle(), waitingQueue.size());
        System.out.printf("✅ Show performance begins, accepting %d waiting visitors (empty audience is allowed)%n", takeCount);
        for(int i=0; i < takeCount; i++){
            Visitor v = removeNextWaitingVisitor();
            if(v != null) recordServedVisitor(v);
        }
        incrementCycleCount();
        System.out.printf("✅ Show performance cycle complete. Total cycles for this show = %d%n", getCyclesRun());
    }
}
