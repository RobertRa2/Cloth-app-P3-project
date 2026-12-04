package wardrobe.exception;

// Custom exception thrown when trying to save an outfit that is empty or missing essential pieces (needs at least top + bottom)
public class InvalidOutfitException extends Exception {
    private final String outfitName;
    private final String validationError;

    public InvalidOutfitException(String outfitName, String validationError) {
        super(String.format("Invalid outfit '%s': %s", outfitName, validationError));
        this.outfitName = outfitName;
        this.validationError = validationError;
    }

    public String getOutfitName() {
        return outfitName;
    }

    public String getValidationError() {
        return validationError;
    }
}
