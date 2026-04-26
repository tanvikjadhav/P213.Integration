import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.util.List;

public class FrontendTests {

    // checks shortest path prompt has required input fields and button
    @Test
    public void roleTest1() {
        Frontend frontend = new Frontend(new Backend_Placeholder(new Graph_Placeholder()));
        String html = frontend.generateShortestPathPromptHTML();
        assertTrue(html.contains("id=\"start\""));
        assertTrue(html.contains("id=\"end\""));
        assertTrue(html.contains("Find Shortest Path"));
    }

    // checks shortest path response shows locations in ordered list with total time
    @Test
    public void roleTest2() {
        Frontend frontend = new Frontend(new Backend_Placeholder(new Graph_Placeholder()));
        String html = frontend.generateShortestPathResponseHTML(
            "Union South", "Weeks Hall for Geological Sciences");
        assertTrue(html.contains("<ol>"));
        assertTrue(html.contains("Union South"));
        assertTrue(html.contains("Computer Sciences and Statistics"));
        assertTrue(html.contains("Weeks Hall for Geological Sciences"));
        assertTrue(html.contains("</ol>"));
        assertTrue(html.contains("6.0"));
    }

    // checks reachable prompt fields and reachable response shows unordered list
    @Test
    public void roleTest3() {
        Frontend frontend = new Frontend(new Backend_Placeholder(new Graph_Placeholder()));
        String promptHtml = frontend.generateReachableFromWithinPromptHTML();
        assertTrue(promptHtml.contains("id=\"from\""));
        assertTrue(promptHtml.contains("id=\"time\""));
        assertTrue(promptHtml.contains("Reachable From Within"));

        String responseHtml = frontend.generateReachableFromWithinResponseHTML(
            "Union South", 30.0);
        assertTrue(responseHtml.contains("<ul>"));
        assertTrue(responseHtml.contains("Union South"));
        assertTrue(responseHtml.contains("</ul>"));
    }

    /**
     * Integration test that checks the frontend shortest path prompt works
     * when the frontend is constructed with the real backend and graph.
     */
    @Test
    public void frontendPromptIntegrationTest() throws IOException {
        // Create the real backend with the real graph implementation.
        BackendInterface backend = new Backend(new DijkstraGraph<String, Double>());
        backend.loadGraphData("europeanRail.dot");

        // Create the frontend using the real backend.
        Frontend frontend = new Frontend(backend);

        // Generate the shortest path prompt HTML.
        String html = frontend.generateShortestPathPromptHTML();

        // Check that the prompt contains required input controls.
        assertTrue(html.contains("id=\"start\""));
        assertTrue(html.contains("id=\"end\""));
        assertTrue(html.contains("Find Shortest Path"));
    }

    /**
     * Integration test that checks the frontend can display a shortest path
     * response using the real backend, graph, and hashtable.
     */
    @Test
    public void shortestPathResponseIntegrationTest() throws IOException {
        // Create and load the real backend.
        BackendInterface backend = new Backend(new DijkstraGraph<String, Double>());
        backend.loadGraphData("europeanRail.dot");

        // Get real locations from the loaded graph.
        List<String> locations = backend.getListOfAll();
        assertTrue(locations.size() > 0);

        // Use the same valid location as start and end to avoid depending on a specific route.
        String start = locations.get(0);
        String end = locations.get(0);

        // Create frontend with real backend and request a response.
        Frontend frontend = new Frontend(backend);
        String html = frontend.generateShortestPathResponseHTML(start, end);

        // Check that the response is non-empty and refers to the real location.
        assertNotNull(html);
        assertTrue(html.length() > 0);
        assertTrue(html.contains(start));
    }

    /**
     * Integration test that checks the reachable-from-within prompt works
     * with the real backend and graph implementation.
     */
    @Test
    public void reachablePromptIntegrationTest() throws IOException {
        // Create the real backend with integrated graph and hashtable.
        BackendInterface backend = new Backend(new DijkstraGraph<String, Double>());
        backend.loadGraphData("europeanRail.dot");

        // Create frontend using the real backend.
        Frontend frontend = new Frontend(backend);

        // Generate prompt HTML.
        String html = frontend.generateReachableFromWithinPromptHTML();

        // Check required input fields and button text.
        assertTrue(html.contains("id=\"from\""));
        assertTrue(html.contains("id=\"time\""));
        assertTrue(html.contains("Reachable From Within"));
    }

    /**
     * Integration test that checks the frontend can display reachable locations
     * using the real backend, graph, and hashtable.
     */
    @Test
    public void reachableResponseIntegrationTest() throws IOException {
        // Create and load the real backend.
        BackendInterface backend = new Backend(new DijkstraGraph<String, Double>());
        backend.loadGraphData("europeanRail.dot");

        // Use a real location from the loaded graph.
        List<String> locations = backend.getListOfAll();
        assertTrue(locations.size() > 0);
        String start = locations.get(0);

        // Create frontend with real backend and request reachable response.
        Frontend frontend = new Frontend(backend);
        String html = frontend.generateReachableFromWithinResponseHTML(start, 1000000.0);

        // Check that response was generated and contains the start location.
        assertNotNull(html);
        assertTrue(html.length() > 0);
        assertTrue(html.contains(start));
    }
}
