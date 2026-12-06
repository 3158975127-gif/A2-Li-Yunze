/**
 * Inspectable interface for Part2.
 * Provides a common contract for unrelated classes that support staff inspection.
 * Implemented by Ride and Toilet. Show attraction does NOT implement this interface.
 */
public interface Inspectable {
    /** Start inspection process; mark facility closed and unavailable for usage. */
    void startInspection();
    /** Finish inspection and reopen facility for normal usage. */
    void finishInspection();
    /** Store text summary result of this inspection. */
    void recordInspectionResult(String result);
    /** @return true if facility is currently closed due to ongoing inspection. */
    boolean isClosedForInspection();
}
