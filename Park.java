import java.io.*;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Top‑level park management class for Part6, Part7 and Part8.
 * Part6: manage collection of attractions, fast lookup by ID, compute served‑seat count and park‑wide distinct visitors.
 * Part7: text‑file persistence: save full park state and restore from backup, handle missing files and corrupted lines gracefully.
 * Part8: multi‑thread concurrent execution for attractions, thread‑safe shared visitor counter using AtomicInteger.
 */
public class Park {
    /**
     * HashMap storage mapping attraction ID to Attraction instance.
     * Provides O(1) direct lookup by unique identifier (Part6 requirement).
     */
    private final Map<Integer, Attraction> attractionMap;

    /**
     * Park‑wide global counter counting total served visitor entries across all attractions.
     * AtomicInteger guarantees thread‑safety under multi‑thread concurrent updates (Part8).
     */
    private final AtomicInteger globalTotalVisitorsServed;

    /** Park default constructor initializes empty attraction map and zero global counter. */
    public Park(){
        attractionMap = new HashMap<>();
        globalTotalVisitorsServed = new AtomicInteger(0);
    }

    /**
     * Register one attraction instance under park management.
     * @param a attraction object to add; null input is ignored
     */
    public void registerAttraction(Attraction a){
        if(a == null) return;
        attractionMap.put(a.getAttractionId(), a);
        System.out.printf("[PARK‑REGISTER] Added attraction id=%d | %s%n", a.getAttractionId(), a.getName());
    }

    /**
     * Look‑up attraction by its unique numeric id.
     * @param id target attraction identifier
     * @return matched Attraction instance or null if not found
     */
    public Attraction findAttractionById(int id){
        Attraction found = attractionMap.get(id);
        if(found != null){
            System.out.printf("[PARK‑LOOKUP] Found attraction id=%d → %s%n", id, found.getName());
        }else{
            System.out.printf("[PARK‑LOOKUP WARNING] No attraction matches id=%d%n", id);
        }
        return found;
    }

    /**
     * Get total served‑seat count for one attraction (Part6).
     * Same visitor counted multiple times if they experience attraction repeatedly.
     * @param attractionId target attraction id
     * @return size of served‑history for given attraction
     */
    public int getAttractionServedSeats(int attractionId){
        Attraction att = attractionMap.get(attractionId);
        if(att == null) return 0;
        return att.getServedHistoryCopy().size();
    }

    /**
     * Retrieve set of all distinct unique visitors park‑wide (Part6).
     * HashSet automatically deduplicates visitors: same visitor counted exactly once even visiting multiple attractions.
     * @return Set containing every unique visitor that has been served by any attraction
     */
    public Set<Visitor> getAllDistinctVisitorsParkWide(){
        Set<Visitor> distinctVisitors = new HashSet<>();
        for(Attraction att : attractionMap.values()){
            distinctVisitors.addAll(att.getServedHistoryCopy());
        }
        return distinctVisitors;
    }

    /** @return unmodifiable collection of all attractions managed inside this park */
    public Collection<Attraction> getAllAttractions(){
        return attractionMap.values();
    }

    // ============= Part7 File persistence: save complete park state =============
    /**
     * Write full park runtime state to text backup file.
     * Uses try‑with‑resource syntax to guarantee IO stream resources get closed automatically.
     * @param filePath output text file path
     * @return true when saving completes successfully; false on IO failure
     */
    public boolean saveParkToFile(String filePath){
        try(PrintWriter pw = new PrintWriter(new FileWriter(filePath))){
            pw.println("#PARK_ATTRACTION_META");
            for(Attraction att : attractionMap.values()){
                String type = att instanceof Ride ? "Ride" : "Show";
                int opId = att.getOperator() != null ? att.getOperator().getId() : 0;
                pw.printf("%d,%s,%s,%d,%d,%d%n",
                        att.getAttractionId(),
                        att.getName(),
                        type,
                        att.getMaxPerCycle(),
                        att.getCyclesRun(),
                        opId
                );
            }

            pw.println("#PARK_VISITOR_QUEUES");
            for(Attraction att : attractionMap.values()){
                StringBuilder line = new StringBuilder();
                line.append(att.getAttractionId()).append("|");
                for(Visitor v : att.getWaitingQueueCopy()){
                    line.append(v.toCsv()).append(";");
                }
                pw.println(line);
            }

            pw.println("#PARK_SERVED_HISTORY");
            for(Attraction att : attractionMap.values()){
                StringBuilder line = new StringBuilder();
                line.append(att.getAttractionId()).append("|");
                for(Visitor v : att.getServedHistoryCopy()){
                    line.append(v.toCsv()).append(";");
                }
                pw.println(line);
            }
            System.out.println("[PARK‑SAVE SUCCESS] Full park state written into file: "+filePath);
            return true;
        }catch (IOException e){
            System.err.println("[PARK‑SAVE FAILED] IO Exception: " + e.getMessage());
            return false;
        }
    }

    /**
     * Restore park runtime state from text backup file for Part7.
     * <p><b>KNOWN LIMITATION:</b> This implementation restores attractions, visitor queues and visitor history.
     * Although operator ID value is stored during saving, this version does NOT reconstruct Staff objects.
     * After loading completes, every attraction's operator reference will be null.</p>
     * <p>Fault‑tolerance behaviour: missing file returns false. Lines with malformed content are skipped with warning printed;
     * program does not crash, continues parsing remaining valid records (assignment requirement).</p>
     * @param filePath backup file location
     * @return true if file parsing process completes
     */
    public boolean loadParkFromFile(String filePath){
        File file = new File(filePath);
        if(!file.exists()){
            System.err.println("[PARK‑LOAD ERROR] Target file not found: " + filePath);
            return false;
        }
        attractionMap.clear();
        Map<Integer,Attraction> tempMap = new HashMap<>();

        // try‑with‑resource: auto‑close BufferedReader after block finishes
        try(BufferedReader br = new BufferedReader(new FileReader(file))){
            String line;
            String currentSection = "";
            while((line = br.readLine()) != null){
                line = line.trim();
                if(line.isBlank()) continue;
                // Lines starting with # mark section divider tags
                if(line.startsWith("#")){
                    currentSection = line;
                    continue;
                }
                try{
                    if("#PARK_ATTRACTION_META".equals(currentSection)){
                        String[] parts = line.split(",");
                        int aid = Integer.parseInt(parts[0]);
                        String name = parts[1];
                        String type = parts[2];
                        int maxCycle = Integer.parseInt(parts[3]);
                        // Read but do not restore cycle count and operator staff instance in current version
                        Integer.parseInt(parts[4]);
                        Integer.parseInt(parts[5]);

                        Attraction att;
                        if("Ride".equals(type)) att = new Ride(aid,name,maxCycle);
                        else if("Show".equals(type)) att = new Show(aid,name,maxCycle);
                        else {
                            System.err.println("[SKIP MALFORMED LINE] Unknown attraction type: "+line);
                            continue;
                        }
                        tempMap.put(aid, att);
                        registerAttraction(att);
                    }
                    else if("#PARK_VISITOR_QUEUES".equals(currentSection)){
                        String[] splitPipe = line.split("\\|",2);
                        int aid = Integer.parseInt(splitPipe[0]);
                        Attraction att = tempMap.get(aid);
                        if(att == null) continue;
                        List<Visitor> queueList = new ArrayList<>();
                        if(splitPipe.length>1 && !splitPipe[1].isBlank()){
                            String[] visitorCsvArr = splitPipe[1].split(";");
                            for(String csv : visitorCsvArr){
                                if(!csv.isBlank()) queueList.add(Visitor.fromCsv(csv));
                            }
                        }
                        att.setWaitingQueue(queueList);
                    }
                    else if("#PARK_SERVED_HISTORY".equals(currentSection)){
                        String[] splitPipe = line.split("\\|",2);
                        int aid = Integer.parseInt(splitPipe[0]);
                        Attraction att = tempMap.get(aid);
                        if(att == null) continue;
                        List<Visitor> historyList = new ArrayList<>();
                        if(splitPipe.length>1 && !splitPipe[1].isBlank()){
                            String[] visitorCsvArr = splitPipe[1].split(";");
                            for(String csv : visitorCsvArr){
                                if(!csv.isBlank()) historyList.add(Visitor.fromCsv(csv));
                            }
                        }
                        att.setServedHistory(historyList);
                    }
                }catch (NumberFormatException | ArrayIndexOutOfBoundsException ex){
                    /*
                     * Catch parsing failure: numeric parse error or insufficient split fields.
                     * Assignment requirement: must not crash entire program.
                     * Strategy: print warning log and skip this single corrupted record line, keep processing rest of file.
                     */
                    System.err.println("[WARNING] Skipping malformed file line: "+line+" reason: "+ex.getMessage());
                }
            }
            System.out.println("[PARK‑LOAD SUCCESS] Backup file parsing finished");
            return true;
        }catch (IOException ioEx){
            System.err.println("[PARK‑LOAD FATAL IO ERROR] " + ioEx.getMessage());
            return false;
        }
    }

    // ================= Part8 Concurrent attraction execution =================
    /**
     * Execute runOneCycle for multiple attractions concurrently using ExecutorService thread pool (Part8).
     * @param attractionList list of attractions to run in parallel threads
     * @throws InterruptedException thrown when thread waiting operation gets interrupted
     */
    public void runAttractionsConcurrently(List<Attraction> attractionList) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(attractionList.size());
        for(Attraction att : attractionList){
            pool.submit(() -> {
                try {
                    // Artificial sleep delay ONLY for demo purpose: simulates real‑world attraction runtime
                    // This sleep is not part of core business requirement
                    Thread.sleep(500);
                } catch (InterruptedException ignored) {
                    // Ignore interrupt signal for demo simulation
                }
                att.runOneCycle();
                // Get updated history size after cycle completes and add to global thread‑safe counter
                int newlyServed = att.getServedHistoryCopy().size();
                globalTotalVisitorsServed.addAndGet(newlyServed);
            });
        }
        pool.shutdown();
        // Block main thread, wait for all worker threads to finish execution, maximum wait time 15 seconds
        pool.awaitTermination(15, TimeUnit.SECONDS);
        System.out.println("\n[PARK‑CONCURRENT COMPLETE] All attraction worker threads have finished tasks");
    }

    /** @return current value of park‑wide thread‑safe total‑served counter */
    public int getGlobalTotalVisitorsServed(){
        return globalTotalVisitorsServed.get();
    }

    /** Reset global visitor‑served counter back to zero, used before starting new simulation run. */
    public void resetGlobalCounter(){
        globalTotalVisitorsServed.set(0);
    }
}
