package wardrobe;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import wardrobe.database.WardrobeDatabase;
import wardrobe.exception.UnauthorizedAccessException;
import wardrobe.model.*;
import wardrobe.network.WardrobeServer;
import wardrobe.network.WardrobeSocketClient;
import wardrobe.service.OutfitMatchAnalyzer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

// Tests TCP socket client-server communication, multi-client threads, and parallel outfit matching
class SocketServerThreadsTest {

    private WardrobeDatabase db;
    private WardrobeServer server;

    @BeforeEach
    void startTestServer() throws Exception {
        String dbName = "sock_test_" + UUID.randomUUID().toString().replace("-", "");
        db = new WardrobeDatabase("jdbc:h2:mem:" + dbName + ";MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
        server = new WardrobeServer(0, db); // ephemeral free port
        server.startInBackground();
    }

    @AfterEach
    void stopTestServer() {
        if (server != null) {
            server.stop();
        }
    }

    @Test
    void testSocketRoundTripAndRoleEnforcement() throws Exception {
        int port = server.getActualPort();
        try (WardrobeSocketClient client = new WardrobeSocketClient("localhost", port)) {
            client.connect();
            assertTrue(client.ping().contains("WardrobeServer ready"));

            UserAccount robert = client.login("robert", "pass123");
            assertEquals(UserRole.CUSTOMER, robert.getRole());

            List<ClothingItem> items = client.getItems(robert.getId());
            assertFalse(items.isEmpty());

            // Customer cannot request admin user list over socket
            assertThrows(UnauthorizedAccessException.class, client::getUsers);

            // Add an item over socket and verify persistence in DB
            ClothingItem hoodie = new ClothingItem("TOP-77", "Grey Zip Hoodie", ClothingCategory.TOP,
                    "Grey", "Streetwear", "All-Season", "images/hoodie.png");
            client.addItem(robert.getId(), hoodie);
            assertTrue(client.getItems(robert.getId()).stream().anyMatch(i -> i.getId().equals("TOP-77")));

            // Multi-threaded server-side match analysis over socket
            List<OutfitMatchAnalyzer.RankedOutfit> matches = client.findBestOutfits(robert.getId());
            assertFalse(matches.isEmpty());
            assertTrue(matches.getFirst().harmonyScore() >= matches.getLast().harmonyScore());
        }
    }

    @Test
    void testConcurrentMultiThreadedClients() throws Exception {
        int port = server.getActualPort();
        int clientThreads = 4;

        try (ExecutorService pool = Executors.newFixedThreadPool(clientThreads)) {
            List<Callable<Integer>> tasks = new ArrayList<>();
            for (int i = 0; i < clientThreads; i++) {
                final int idx = i;
                tasks.add(() -> {
                    try (WardrobeSocketClient c = new WardrobeSocketClient("localhost", port)) {
                        c.connect();
                        UserAccount user = (idx % 2 == 0)
                                ? c.login("robert", "pass123")
                                : c.login("stylist", "style123");
                        return c.getItems(user.getId()).size();
                    }
                });
            }

            List<Future<Integer>> results = pool.invokeAll(tasks);
            for (Future<Integer> future : results) {
                assertTrue(future.get(5, TimeUnit.SECONDS) >= 2);
            }
        }
    }

    @Test
    void testParallelOutfitMatchAnalyzer() throws Exception {
        Wardrobe wardrobe = new Wardrobe("Parallel Tester");
        wardrobe.addItem(new ClothingItem("T1", "White Tee", ClothingCategory.TOP, "White", "Casual", "All-Season", "images/t1.jpg"));
        wardrobe.addItem(new ClothingItem("T2", "Winter Coat Top", ClothingCategory.TOP, "Black", "Casual", "Winter", "images/t2.jpg"));
        wardrobe.addItem(new ClothingItem("B1", "Denim Jeans", ClothingCategory.BOTTOM, "Blue", "Casual", "All-Season", "images/b1.jpg"));
        wardrobe.addItem(new ClothingItem("B2", "Summer Shorts", ClothingCategory.BOTTOM, "Beige", "Casual", "Summer", "images/b2.jpg"));
        wardrobe.addItem(new ClothingItem("S1", "White Sneakers", ClothingCategory.FOOTWEAR, "White", "Casual", "All-Season", "images/s1.jpg"));

        UserAvatar avatar = new UserAvatar("Robert", "Neutral", "Athletic", 180);
        OutfitMatchAnalyzer analyzer = new OutfitMatchAnalyzer(3);

        List<OutfitMatchAnalyzer.RankedOutfit> top = analyzer.findBestCombinations(wardrobe, avatar, 5);
        // Winter Top + Summer Shorts is filtered out as incompatible
        assertFalse(top.isEmpty());
        for (OutfitMatchAnalyzer.RankedOutfit r : top) {
            boolean hasWinterTop = "T2".equals(r.outfit().getPiece(ClothingCategory.TOP).getId());
            boolean hasSummerBot = "B2".equals(r.outfit().getPiece(ClothingCategory.BOTTOM).getId());
            assertFalse(hasWinterTop && hasSummerBot, "Conflicting season pair must not be recommended");
        }
    }
}
