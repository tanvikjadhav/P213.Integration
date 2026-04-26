import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit tests for Backend.
 */
public class BackendTests {

    /**
     * Tests that loadGraphData() successfully loads locations from the dot file
     * and that getListOfAll() returns a non-empty list containing loaded data.
     */
    @Test
    public void roleTest1() {
        Backend backend = new Backend(new Graph_Placeholder());

        try {
            backend.loadGraphData("europeanRail.dot");
        } catch (IOException e) {
            fail("loadGraphData should not throw IOException for europeanRail.dot");
        }

        List<String> allLocations = backend.getListOfAll();
        assertNotNull(allLocations);
        assertTrue(allLocations.size() > 0);
    }

    /**
     * Tests that findLocationsOnShortestPath() and findTimesOnShortestPath()
     * return the expected values when used with the placeholder graph.
     */
    @Test
    public void roleTest2() {
        Backend backend = new Backend(new Graph_Placeholder());

        List<String> locations = backend.findLocationsOnShortestPath(
                "Union South", "Weeks Hall for Geological Sciences");
        List<Double> times = backend.findTimesOnShortestPath(
                "Union South", "Weeks Hall for Geological Sciences");

        assertEquals(3, locations.size());
        assertEquals("Union South", locations.get(0));
        assertEquals("Computer Sciences and Statistics", locations.get(1));
        assertEquals("Weeks Hall for Geological Sciences", locations.get(2));

        assertEquals(2, times.size());
        assertEquals(1.0, times.get(0));
        assertEquals(2.0, times.get(1));
    }

    /**
     * Tests that getReachableFromWithin() can be called successfully for a
     * valid start and throws NoSuchElementException for an invalid start.
     */
    @Test
    public void roleTest3() {
        Backend backend = new Backend(new Graph_Placeholder());

        List<String> reachable = backend.getReachableFromWithin("Union South", 3.0);
        assertNotNull(reachable);

        assertThrows(NoSuchElementException.class, () -> {
            backend.getReachableFromWithin("Not A Real Location", 5.0);
        });
    }
}
