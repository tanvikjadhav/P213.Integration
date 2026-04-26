import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;

public class FrontendTests {

    @Test
    public void roleTest1() {
        Frontend frontend = new Frontend(new Backend_Placeholder(new Graph_Placeholder()));
        String html = frontend.generateShortestPathPromptHTML();

        assertTrue(html.contains("id=\"start\""));
        assertTrue(html.contains("id=\"end\""));
        assertTrue(html.contains("Find Shortest Path"));
    }

    @Test
    public void roleTest2() {
        Frontend frontend = new Frontend(new Backend_Placeholder(new Graph_Placeholder()));

        String html = frontend.generateShortestPathResponseHTML(
                "Union South",
                "Weeks Hall for Geological Sciences");

        assertTrue(html.contains("<ol>"));
        assertTrue(html.contains("Union South"));
        assertTrue(html.contains("Computer Sciences and Statistics"));
        assertTrue(html.contains("Weeks Hall for Geological Sciences"));
        assertTrue(html.contains("</ol>"));
    }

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
     * with the real backend, graph, and hashtable.
     */
    @Test
    public void shortestPathPromptIntegrationTest() throws IOException {
        // Create real backend with real graph.
        BackendInterface backend = new Backend(new DijkstraGraph<String, Double>());

        // Load real graph data.
        backend.loadGraphData("europeanRail.dot");

        // Create frontend using the real backend.
        Frontend frontend = new Frontend(backend);

        // Generate HTML.
        String html = frontend.generateShortestPathPromptHTML();

        // Check real frontend output.
        assertNotNull(html);
        assertTrue(html.contains("id=\"start\""));
        assertTrue(html.contains("id=\"end\""));
        assertTrue(html.contains("Find Shortest Path"));
    }

    /**
     * Integration test that checks the frontend reachable prompt works
     * with the real backend, graph, and hashtable.
     */
    @Test
    public void reachablePromptIntegrationTest() throws IOException {
        // Create real backend with real graph.
        BackendInterface backend = new Backend(new DijkstraGraph<String, Double>());

        // Load real graph data.
        backend.loadGraphData("europeanRail.dot");

        // Create frontend using the real backend.
        Frontend frontend = new Frontend(backend);

        // Generate HTML.
        String html = frontend.generateReachableFromWithinPromptHTML();

        // Check real frontend output.
        assertNotNull(html);
        assertTrue(html.contains("id=\"from\""));
        assertTrue(html.contains("id=\"time\""));
        assertTrue(html.contains("Reachable From Within"));
    }

    /**
     * Integration test that checks the backend can load real graph data
     * when using the real graph and hashtable.
     */
    @Test
    public void backendLoadGraphIntegrationTest() throws IOException {
        // Create real backend with real graph.
        BackendInterface backend = new Backend(new DijkstraGraph<String, Double>());

        // Load real graph data.
        backend.loadGraphData("europeanRail.dot");

        // Check loaded location list.
        assertNotNull(backend.getListOfAll());
        assertTrue(backend.getListOfAll().size() > 0);
    }

    /**
     * Integration test that checks reachable locations work through the
     * frontend with the real backend, graph, and hashtable.
     */
    @Test
    public void reachableResponseIntegrationTest() throws IOException {
        // Create real backend with real graph.
        BackendInterface backend = new Backend(new DijkstraGraph<String, Double>());

        // Load real graph data.
        backend.loadGraphData("europeanRail.dot");

        // Create frontend using the real backend.
        Frontend frontend = new Frontend(backend);

        // Use a huge time limit so reachable locations are likely returned.
        String html = frontend.generateReachableFromWithinResponseHTML("Paris", 1000000.0);

        // Check response was generated.
        assertNotNull(html);
        assertTrue(html.length() > 0);
    }
}
