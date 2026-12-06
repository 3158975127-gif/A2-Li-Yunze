import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Abstract superclass Attraction for Part2‑Part5.
 * Cannot be instantiated directly; only concrete subclasses Ride and Show can be created.
 * Encapsulates shared states and behaviours for all attractions: waiting queue, served‑visitor history, operator, cycle counter.
 * Abstract method runOneCycle() enforces subclasses to provide their own execution rules.
 */
public abstract class Attraction {
    // Unique attraction numeric identifier
    private final int attractionId;
    // Public display name for attraction
    private final String name;
    // Assigned staff member operating this attraction, can be null
    private Staff operator;
    // Maximum number of visitors that can be processed in one single run cycle
    private final int maxPerCycle;
    // Count total number of cycles this attraction has executed during park opening day
    private int cyclesRun;

    // Part‑3 FIFO waiting queue for visitors, LinkedList implements Queue interface
    protected Queue<Visitor> waitingQueue;
    // Part‑4 history list for visitors who have been served; allows duplicate entries if same visitor rides multiple times
    protected List<Visitor> servedHistory;

    /**
     * Superclass constructor with parameter validation.
     * @param attractionId attraction unique id > 0
     * @param name attraction display name cannot be blank
     * @param maxPerCycle minimum capacity per cycle is 1
     */
    public Attraction(int attractionId, String name, int maxPerCycle) {
        if(attractionId <= 0) throw new IllegalArgumentException("Attraction ID must be greater than 0");
        if(name == null || name.isBlank()) throw new IllegalArgumentException("Attraction name cannot be blank");
        if(maxPerCycle < 1) throw new IllegalArgumentException("maxPerCycle must be at least 1");

        this.attractionId = attractionId;
        this.name = name;
        this.maxPerCycle = maxPerCycle;
        this.cyclesRun = 0;
        waitingQueue = new LinkedList<>();
        servedHistory = new ArrayList<>();
    }

    /**
     * Assign or replace attraction operator. Pass null to remove current operator.
     * @param op staff instance to assign; null removes operator
     */
    public void setOperator(Staff op) {
        this.operator = op;
        if(op != null){
            System.out.printf("[Attraction %s(id:%d)] Operator assigned: %s%n", name,attractionId, op.getName());
        }else{
            System.out.printf("[Attraction %s(id:%d)] Operator removed%n", name,attractionId);
        }
    }

    public Staff getOperator(){ return operator; }
    public int getAttractionId(){ return attractionId; }
    public String getName(){ return name; }
    public int getMaxPerCycle(){ return maxPerCycle; }
    public int getCyclesRun(){ return cyclesRun; }

    /**
     * Increment cycle execution counter by one.
     * Should only be invoked by subclasses (Ride / Show) after a successful cycle execution.
     */
    protected void incrementCycleCount(){ cyclesRun++; }

    // ===================== Part3 Waiting queue related methods =====================
    /**
     * Enqueue visitor into waiting line.
     * @param v target visitor object
     */
    public void addVisitorToQueue(Visitor v){
        if(v == null){
            System.out.println("[WARNING] Cannot add null visitor to queue");
            return;
        }
        waitingQueue.offer(v);
        System.out.printf("[%s‑QUEUE] Visitor enqueued: %s | Queue current size=%d%n", name, v, waitingQueue.size());
    }

    /**
     * Remove and return front‑of‑queue visitor. Return null if queue is empty.
     * @return next waiting visitor or null
     */
    public Visitor removeNextWaitingVisitor(){
        Visitor next = waitingQueue.poll();
        if(next != null){
            System.out.printf("[%s‑QUEUE] Dequeue front visitor: %s | Remaining queue size=%d%n", name, next, waitingQueue.size());
        }else{
            System.out.printf("[%s‑QUEUE] No visitors waiting in queue%n", name);
        }
        return next;
    }

    /** Print all visitors stored inside waiting queue in arrival order. */
    public void displayWaitingQueue(){
        System.out.println("\n==== Waiting Queue for Attraction ["+name+"] ====");
        if(waitingQueue.isEmpty()){
            System.out.println("    (Queue is empty)");
            return;
        }
        for(Visitor v : waitingQueue){
            System.out.println("    " + v);
        }
    }

    /**
     * Defensive copy: return a new List copy of internal waitingQueue.
     * External caller modifying returned list cannot alter original internal queue. Used for Part7 file saving.
     * @return copy of waiting‑queue visitor list
     */
    public List<Visitor> getWaitingQueueCopy(){
        return new ArrayList<>(waitingQueue);
    }

    /**
     * Replace internal waiting queue with provided visitor list. Used when restoring state from Part7 backup file.
     * @param visitors list of visitors to populate waiting queue
     */
    public void setWaitingQueue(List<Visitor> visitors){
        waitingQueue.clear();
        waitingQueue.addAll(visitors);
    }

    // ===================== Part4 Served‑visitor history =====================
    /**
     * Record visitor who has completed this attraction experience into history list.
     * @param v served visitor instance
     */
    public void recordServedVisitor(Visitor v){
        if(v == null){
            System.out.println("[WARNING] Cannot record null visitor into served history");
            return;
        }
        servedHistory.add(v);
        System.out.printf("[%s‑HISTORY] Record served visitor: %s%n", name, v);
    }

    /**
     * Check whether given visitor exists in served‑history collection.
     * @param v target visitor to look‑up
     * @return true if visitor appears in history
     */
    public boolean visitorIsInHistory(Visitor v){
        if(v == null) return false;
        return servedHistory.contains(v);
    }

    /** @return total count of served‑visitor history records */
    public int getHistoryCount(){
        return servedHistory.size();
    }

    /** Print complete served‑visitor history to console output. */
    public void displayServedHistory(){
        System.out.println("\n==== Served‑Visitor History for Attraction ["+name+"] ====");
        if(servedHistory.isEmpty()){
            System.out.println("    (No visitors have been served yet)");
            return;
        }
        for(Visitor v : servedHistory){
            System.out.println("    " + v);
        }
    }

    /**
     * Defensive copy of served‑history list for Part7 persistence.
     * @return new ArrayList copy of served‑history entries
     */
    public List<Visitor> getServedHistoryCopy(){
        return new ArrayList<>(servedHistory);
    }

    /**
     * Replace internal served‑history list when restoring state from backup file Part7.
     * @param visitors list of visitor records to load
     */
    public void setServedHistory(List<Visitor> visitors){
        servedHistory.clear();
        servedHistory.addAll(visitors);
    }

    /**
     * Abstract method to execute one attraction run cycle.
     * Different business rules are implemented inside Ride and Show subclasses (Part5).
     */
    public abstract void runOneCycle();

    @Override
    public String toString() {
        return "Attraction{id="+attractionId+", name='"+name+"', cyclesRun="+cyclesRun+
                ", operator="+(operator==null?"no operator":operator.getName())+
                ", queueSize="+waitingQueue.size()+", historySize="+servedHistory.size()+"}";
    }
}
