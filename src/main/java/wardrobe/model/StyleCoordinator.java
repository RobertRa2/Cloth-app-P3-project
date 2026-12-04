package wardrobe.model;

import wardrobe.exception.IncompatibleClothingException;

// Contract for checking clothing compatibility, evaluating style harmony, and providing styling advice
public interface StyleCoordinator {
    // Check if two items go together without clashing (throws
    // IncompatibleClothingException on conflict)
    boolean arePiecesCompatible(Wearable piece1, Wearable piece2) throws IncompatibleClothingException;

    // Calculates a harmony score (0-100) based on style matching, seasons, and
    // completeness
    int calculateOutfitHarmony(Outfit outfit);

    // Generates recommendations and advice for the current outfit
    String generateStyleAdvice(Outfit outfit);
}
