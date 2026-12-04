package wardrobe.exception;

// Custom exception thrown when two clothing pieces clash
// (e.g. tuxedo with beach shorts, or heavy winter jacket with summer shorts)
public class IncompatibleClothingException extends Exception {
    private final String firstItemName;
    private final String secondItemName;
    private final String conflictReason;

    public IncompatibleClothingException(String firstItemName, String secondItemName, String conflictReason) {
        super(String.format("Clothing conflict between '%s' and '%s': %s",
                firstItemName, secondItemName, conflictReason));
        this.firstItemName = firstItemName;
        this.secondItemName = secondItemName;
        this.conflictReason = conflictReason;
    }

    public String getFirstItemName() {
        return firstItemName;
    }

    public String getSecondItemName() {
        return secondItemName;
    }

    public String getConflictReason() {
        return conflictReason;
    }
}
