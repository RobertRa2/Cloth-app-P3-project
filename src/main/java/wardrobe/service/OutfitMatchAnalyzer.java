package wardrobe.service;

import wardrobe.exception.IncompatibleClothingException;
import wardrobe.model.*;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.*;

// Evaluates candidate outfit combinations in parallel using a thread pool
public class OutfitMatchAnalyzer {

    public record RankedOutfit(Outfit outfit, int harmonyScore, String advice) implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
    }

    private final int threadCount;

    public OutfitMatchAnalyzer() {
        this(Math.max(2, Runtime.getRuntime().availableProcessors()));
    }

    public OutfitMatchAnalyzer(int threadCount) {
        if (threadCount < 1) {
            throw new IllegalArgumentException("Thread count must be at least 1.");
        }
        this.threadCount = threadCount;
    }

    public int getThreadCount() {
        return threadCount;
    }

    // Builds all valid TOP + BOTTOM (+ optional FOOTWEAR) combinations and scores them across worker threads
    public List<RankedOutfit> findBestCombinations(Wardrobe wardrobe, UserAvatar avatar, int maxResults)
            throws InterruptedException, ExecutionException {
        if (wardrobe == null || avatar == null) {
            throw new IllegalArgumentException("Wardrobe and UserAvatar are required for analysis.");
        }
        if (maxResults < 1) {
            throw new IllegalArgumentException("maxResults must be positive.");
        }

        List<ClothingItem> tops = wardrobe.getItemsByCategory(ClothingCategory.TOP);
        List<ClothingItem> bottoms = wardrobe.getItemsByCategory(ClothingCategory.BOTTOM);
        List<ClothingItem> footwear = wardrobe.getItemsByCategory(ClothingCategory.FOOTWEAR);

        if (tops.isEmpty() || bottoms.isEmpty()) {
            return List.of();
        }

        List<Outfit> candidates = new ArrayList<>();
        List<ClothingItem> shoeOptions = footwear.isEmpty() ? List.of((ClothingItem) null) : footwear;
        int counter = 1;

        for (ClothingItem top : tops) {
            for (ClothingItem bottom : bottoms) {
                for (ClothingItem shoe : shoeOptions) {
                    Outfit candidate = new Outfit("Match #" + counter++, "Suggested");
                    candidate.putPiece(top);
                    candidate.putPiece(bottom);
                    if (shoe != null) {
                        candidate.putPiece(shoe);
                    }
                    candidates.add(candidate);
                }
            }
        }

        DressingRoom coordinator = new DressingRoom(wardrobe, avatar);
        List<RankedOutfit> scored = new ArrayList<>();

        // Java 21 AutoCloseable ExecutorService evaluates outfit batches concurrently
        try (ExecutorService executor = Executors.newFixedThreadPool(Math.min(threadCount, candidates.size()))) {
            List<Callable<RankedOutfit>> tasks = new ArrayList<>();
            for (Outfit candidate : candidates) {
                tasks.add(() -> evaluateSingle(coordinator, candidate));
            }
            List<Future<RankedOutfit>> futures = executor.invokeAll(tasks);
            for (Future<RankedOutfit> future : futures) {
                RankedOutfit result = future.get();
                if (result != null) {
                    scored.add(result);
                }
            }
        }

        scored.sort(Comparator.comparingInt(RankedOutfit::harmonyScore).reversed());
        return scored.size() > maxResults ? new ArrayList<>(scored.subList(0, maxResults)) : scored;
    }

    private RankedOutfit evaluateSingle(DressingRoom coordinator, Outfit outfit) {
        List<Wearable> pieces = outfit.getPiecesList();
        for (int i = 0; i < pieces.size(); i++) {
            for (int j = i + 1; j < pieces.size(); j++) {
                try {
                    coordinator.arePiecesCompatible(pieces.get(i), pieces.get(j));
                } catch (IncompatibleClothingException e) {
                    return null;
                }
            }
        }
        int score = coordinator.calculateOutfitHarmony(outfit);
        String advice = coordinator.generateStyleAdvice(outfit);
        return new RankedOutfit(outfit, score, advice);
    }
}
