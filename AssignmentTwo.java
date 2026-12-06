import java.util.*;

/**
 * Main entry‑point class AssignmentTwo as specified in assignment brief.
 * Two execution modes:
 *  1: Mandatory 8‑part assignment demonstration script (required for submission)
 *  2: Optional interactive console menu for manual testing (enhanced extension feature, not required by brief)
 */
public class AssignmentTwo {

    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) throws InterruptedException {
        System.out.println("==================== PROG2004 A2 Theme‑Park Simulation System ====================");
        System.out.println("Please select run mode:");
        System.out.println("  1 → Run mandatory 8‑part assignment demonstration script");
        System.out.println("  2 → Launch optional interactive menu for manual testing");
        System.out.print("Your choice: ");
        String input = scanner.nextLine().trim();

        if("1".equals(input)){
            runAssignmentEightPartsDemo();
        }else if("2".equals(input)){
            runInteractiveMenu();
        }else{
            System.out.println("Invalid input, default to run assignment 8‑part demo");
            runAssignmentEightPartsDemo();
        }
        scanner.close();
    }

    /**
     * Mandatory assignment demonstration script.
     * Code segmented into eight commented sections matching Part1‑Part8 of assessment brief.
     */
    private static void runAssignmentEightPartsDemo() throws InterruptedException {
        System.out.println("\n============= START ASSIGNMENT 8‑PART DEMONSTRATION =============\n");

        // -------------------------- PART1: Modelling the park’s people --------------------------
        System.out.println("********** PART 1 – Modelling the park’s people **********");
        Staff alice = new Staff(101, "Alice Smith", 32, "Ride Operator");
        Staff bob = new Staff(102, "Bob Jones", 28, "Show Host");

        Visitor v1 = new Visitor(201, "Zoe", 12, "child");
        Visitor v2 = new Visitor(202, "Adam", 45, "adult");
        Visitor v3 = new Visitor(203, "Bella", 22, "adult");

        System.out.println(alice);
        System.out.println(bob);
        System.out.println(v1);
        System.out.println(v2);
        System.out.println(v3);

        // Demonstrate age‑based sorting using Comparable implemented inside Visitor class
        List<Visitor> visitorList = new ArrayList<>(Arrays.asList(v3, v1, v2));
        Collections.sort(visitorList);
        System.out.println("\nVisitors sorted ascending by age (Comparable):");
        visitorList.forEach(System.out::println);

        // -------------------------- PART2 – Modelling the park’s attractions --------------------------
        System.out.println("\n********** PART 2 – Modelling the park’s attractions **********");
        Ride rollerCoaster = new Ride(1001, "RollerCoaster",3);
        Show liveShow = new Show(2001,"Magic Live Show",4);
        Toilet publicToilet = new Toilet(5001);

        rollerCoaster.setOperator(alice);
        rollerCoaster.setOperator(null);
        rollerCoaster.setOperator(alice);
        liveShow.setOperator(bob);

        // Demonstrate polymorphic inspection for Ride and Toilet
        alice.performInspection(rollerCoaster, "All mechanical safety checks passed OK");
        alice.performInspection(publicToilet, "Cleaning finished, plumbing no faults");

        // -------------------------- PART3 – The waiting line --------------------------
        System.out.println("\n********** PART3 – The waiting line **********");
        rollerCoaster.addVisitorToQueue(v1);
        rollerCoaster.addVisitorToQueue(v2);
        rollerCoaster.addVisitorToQueue(v3);
        rollerCoaster.displayWaitingQueue();
        rollerCoaster.removeNextWaitingVisitor();
        rollerCoaster.displayWaitingQueue();

        // -------------------------- PART4 – The visit history --------------------------
        System.out.println("\n********** PART4 – The visit history **********");
        rollerCoaster.recordServedVisitor(v1);
        rollerCoaster.recordServedVisitor(v2);
        rollerCoaster.recordServedVisitor(v3);

        System.out.println("Is v1 present inside served history? "+rollerCoaster.visitorIsInHistory(v1));
        System.out.println("Total history record count = "+rollerCoaster.getHistoryCount());
        rollerCoaster.displayServedHistory();

        // Sort‑1: sort by visitor age (Comparable interface on Visitor)
        List<Visitor> historyAgeOrder = new ArrayList<>(rollerCoaster.getServedHistoryCopy());
        Collections.sort(historyAgeOrder);
        System.out.println("\nHistory sorted by AGE:");
        historyAgeOrder.forEach(System.out::println);

        // Sort‑2: secondary independent sort rule using Comparator: name then ticketType (Part‑4 requirement)
        List<Visitor> historySecondSort = new ArrayList<>(rollerCoaster.getServedHistoryCopy());
        historySecondSort.sort(Comparator.comparing(Visitor::getName).thenComparing(Visitor::getTicketType));
        System.out.println("\nHistory sorted by NAME then TICKET‑TYPE:");
        historySecondSort.forEach(System.out::println);

        // -------------------------- PART5 – Operating an attraction --------------------------
        System.out.println("\n********** PART5 – Operating an attraction **********");
        Ride miniCarousel = new Ride(1002,"Mini Carousel",2);
        miniCarousel.runOneCycle(); // Reject: no assigned operator
        miniCarousel.setOperator(alice);
        miniCarousel.runOneCycle(); // Reject: waiting queue empty
        miniCarousel.addVisitorToQueue(v1);
        miniCarousel.addVisitorToQueue(v2);
        miniCarousel.runOneCycle();

        Show fireWorkShow = new Show(2002,"Night Fireworks",3);
        fireWorkShow.setOperator(bob);
        fireWorkShow.runOneCycle(); // Show runs even with empty audience

        // -------------------------- PART6 – Managing the park --------------------------
        System.out.println("\n********** PART6 – Managing the park **********");
        Park themePark = new Park();
        themePark.registerAttraction(rollerCoaster);
        themePark.registerAttraction(liveShow);
        themePark.registerAttraction(miniCarousel);

        Attraction foundAtt = themePark.findAttractionById(1001);
        if(foundAtt != null) System.out.println("Found attraction details: "+foundAtt);

        System.out.println("\nPer‑attraction served‑seat statistics:");
        for(Attraction a : themePark.getAllAttractions()){
            int seats = themePark.getAttractionServedSeats(a.getAttractionId());
            System.out.printf("   %‑20s → seats served: %d%n", a.getName(), seats);
        }
        Set<Visitor> distinctVisitors = themePark.getAllDistinctVisitorsParkWide();
        System.out.println("Park‑wide count of distinct unique visitors = "+ distinctVisitors.size());

        // -------------------------- PART7 – Backing up and restoring the park --------------------------
        System.out.println("\n********** PART7 – Backing up and restoring the park **********");
        String backupFile = "park_backup_demo.txt";
        themePark.saveParkToFile(backupFile);
        Park freshRestoredPark = new Park();
        boolean loadResult = freshRestoredPark.loadParkFromFile(backupFile);
        System.out.println("Restore park from backup file success status = "+loadResult);
        // Test fault‑tolerance with non‑existent file
        freshRestoredPark.loadParkFromFile("non_exist_file_1234.txt");

        // -------------------------- PART8 – Running the park concurrently --------------------------
        System.out.println("\n********** PART8 – Running the park concurrently **********");
        themePark.resetGlobalCounter();
        List<Attraction> concurrentList = Arrays.asList(rollerCoaster, liveShow);
        themePark.runAttractionsConcurrently(concurrentList);
        System.out.println("Park‑wide thread‑safe global total visitors served = "+ themePark.getGlobalTotalVisitorsServed());

        System.out.println("\n============= 8‑PART DEMONSTRATION FINISHED =============\n");
    }


    /**
     * Optional interactive menu extension (not required by assignment brief).
     * All stream‑filter replaced with ordinary for‑loop iteration to avoid potential out‑of‑scope API risk.
     * @throws InterruptedException thread sleep exception
     */
    private static void runInteractiveMenu() throws InterruptedException {
        Park park = new Park();
        List<Staff> staffList = new ArrayList<>();
        List<Visitor> visitorList = new ArrayList<>();

        // Pre‑populate sample test dataset
        staffList.add(new Staff(101,"Alice",31,"Ride Operator"));
        staffList.add(new Staff(102,"Bob",27,"Show Host"));
        visitorList.add(new Visitor(501,"Amy",14,"child"));
        visitorList.add(new Visitor(502,"Tom",33,"adult"));
        visitorList.add(new Visitor(503,"Lily",21,"adult"));

        boolean running = true;
        while(running){
            System.out.println("\n======== INTERACTIVE THEME‑PARK MENU ========");
            System.out.println("1: Register new Ride attraction");
            System.out.println("2: Register new Show attraction");
            System.out.println("3: Assign operator to attraction");
            System.out.println("4: Enqueue visitor into attraction waiting queue");
            System.out.println("5: Execute one single cycle for selected attraction");
            System.out.println("6: Run all attractions concurrently using thread pool");
            System.out.println("7: Print attraction waiting‑queue and served‑history");
            System.out.println("8: Save full park state into backup text file");
            System.out.println("9: Load park state from existing backup file");
            System.out.println("10: Print overall park‑wide statistics");
            System.out.println("0: Exit interactive menu");
            System.out.print("Input menu number choice: ");
            String opt = scanner.nextLine().trim();
            switch (opt){
                case "1": {
                    System.out.print("Input Ride ID:"); int id = Integer.parseInt(scanner.nextLine());
                    System.out.print("Input Ride Name:"); String name = scanner.nextLine();
                    System.out.print("Max visitors per cycle:"); int max = Integer.parseInt(scanner.nextLine());
                    park.registerAttraction(new Ride(id,name,max));
                    break;
                }
                case "2": {
                    System.out.print("Input Show ID:"); int id = Integer.parseInt(scanner.nextLine());
                    System.out.print("Input Show Name:"); String name = scanner.nextLine();
                    System.out.print("Max visitors per cycle:"); int max = Integer.parseInt(scanner.nextLine());
                    park.registerAttraction(new Show(id,name,max));
                    break;
                }
                case "3": {
                    System.out.print("Attraction ID: "); int aid = Integer.parseInt(scanner.nextLine());
                    Attraction att = park.findAttractionById(aid);
                    if(att == null){System.out.println("Attraction not found");break;}
                    System.out.println("Staff list available:");
                    for(Staff s : staffList) System.out.println("  "+s.getId()+" | "+s);
                    System.out.print("Input staff id (enter 0 to remove operator): ");
                    int sid = Integer.parseInt(scanner.nextLine());
                    if(sid ==0) {
                        att.setOperator(null);
                    }else {
                        Staff targetStaff = null;
                        for(Staff s : staffList){
                            if(s.getId() == sid){
                                targetStaff = s;
                                break;
                            }
                        }
                        if(targetStaff != null) att.setOperator(targetStaff);
                        else System.out.println("Specified staff ID cannot be found");
                    }
                    break;
                }
                case "4": {
                    System.out.print("Attraction ID: "); int aid = Integer.parseInt(scanner.nextLine());
                    Attraction att = park.findAttractionById(aid);
                    if(att == null){System.out.println("Attraction not found");break;}
                    System.out.println("Available visitor list:");
                    for(Visitor v : visitorList) System.out.println("  "+v.getId()+" | "+v);
                    System.out.print("Visitor ID to enqueue: "); int vid = Integer.parseInt(scanner.nextLine());
                    Visitor targetVisitor = null;
                    for(Visitor v : visitorList){
                        if(v.getId() == vid){
                            targetVisitor = v;
                            break;
                        }
                    }
                    if(targetVisitor != null) att.addVisitorToQueue(targetVisitor);
                    else System.out.println("Specified visitor ID cannot be found");
                    break;
                }
                case "5": {
                    System.out.print("Attraction ID to run one cycle: "); int aid = Integer.parseInt(scanner.nextLine());
                    Attraction att = park.findAttractionById(aid);
                    if(att != null) att.runOneCycle();
                    else System.out.println("Attraction not found");
                    break;
                }
                case "6":{
                    park.resetGlobalCounter();
                    List<Attraction> allAtt = new ArrayList<>(park.getAllAttractions());
                    if(allAtt.isEmpty()){System.out.println("No attractions have been registered");break;}
                    park.runAttractionsConcurrently(allAtt);
                    break;
                }
                case "7":{
                    System.out.print("Attraction ID for printing queue & history: "); int aid = Integer.parseInt(scanner.nextLine());
                    Attraction att = park.findAttractionById(aid);
                    if(att != null){
                        att.displayWaitingQueue();
                        att.displayServedHistory();
                    }
                    break;
                }
                case "8":{
                    System.out.print("Enter output backup filename (e.g mypark.txt): ");
                    String file = scanner.nextLine().trim();
                    park.saveParkToFile(file);
                    break;
                }
                case "9":{
                    System.out.print("Enter backup file name to load: ");
                    String file = scanner.nextLine().trim();
                    park.loadParkFromFile(file);
                    break;
                }
                case "10":{
                    Set<Visitor> distinct = park.getAllDistinctVisitorsParkWide();
                    System.out.println("\n==== PARK‑WIDE STATISTICS ====");
                    for(Attraction a : park.getAllAttractions()){
                        System.out.printf("Attraction: %‑20s | Served seats: %d | Cycles executed: %d%n",
                                a.getName(), park.getAttractionServedSeats(a.getAttractionId()), a.getCyclesRun());
                    }
                    System.out.println("Total distinct unique visitors across whole park = "+ distinct.size());
                    System.out.println("Thread‑safe global served counter value = "+ park.getGlobalTotalVisitorsServed());
                    break;
                }
                case "0":
                    running = false;
                    System.out.println("Exiting interactive simulation, goodbye!");
                    break;
                default:
                    System.out.println("Unknown menu option, please input valid number again.");
            }
        }
    }
}
