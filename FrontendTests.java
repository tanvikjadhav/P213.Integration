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
     * with the real backend and graph.
     */
    @Test
    public void frontendPromptIntegrationTest() throws IOException {
        BackendInterface backend = new Backend(new DijkstraGraph<String, Double>());
        backend.loadGraphData("europeanRail.dot");

        Frontend frontend = new Frontend(backend);
        String html = frontend.generateShortestPathPromptHTML();

        assertTrue(html.contains("id=\"start\""));
        assertTrue(html.contains("id=\"end\""));
        assertTrue(html.contains("Find Shortest Path"));
    }

    /**
     * Integration test that checks shortest path response works
     * using two real locations from the graph.
     */
    @Test
    public void shortestPathResponseIntegrationTest() throws IOException {
        BackendInterface backend = new Backend(new DijkstraGraph<String, Double>());
        backend.loadGraphData("europeanRail.dot");

        List<String> locations = backend.getListOfAll();
        assertTrue(locations.size() >= 2);

        String start = locations.get(0);
        String end = locations.get(1);

        Frontend frontend = new Frontend(backend);
        String html = frontend.generateShortestPathResponseHTML(start, end);

        assertNotNull(html);
        assertTrue(html.length() > 0);
        assertTrue(html.contains(start));
    }

    /**
     * Integration test that checks reachable prompt works
     * with the real backend and graph.
     */
    @Test
    public void reachablePromptIntegrationTest() throws IOException {
        BackendInterface backend = new Backend(new DijkstraGraph<String, Double>());
        backend.loadGraphData("europeanRail.dot");

        Frontend frontend = new Frontend(backend);
        String html = frontend.generateReachableFromWithinPromptHTML();

        assertTrue(html.contains("id=\"from\""));
        assertTrue(html.contains("id=\"time\""));
        assertTrue(html.contains("Reachable From Within"));
    }

    /**
     * Integration test that checks reachable response works
     * with the real backend and graph.
     */
    @Test
    public void reachableResponseIntegrationTest() throws IOException {
        BackendInterface backend = new Backend(new DijkstraGraph<String, Double>());
        backend.loadGraphData("europeanRail.dot");

        List<String> locations = backend.getListOfAll();
        assertTrue(locations.size() > 0);

        String start = locations.get(0);

        Frontend frontend = new Frontend(backend);
        String html = frontend.generateReachableFromWithinResponseHTML(start, 1000000.0);

        assertNotNull(html);
        assertTrue(html.length() > 0);
        assertTrue(html.contains(start));
    }
}
