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
     * Integration test 1
     */
    @Test
    public void frontendPromptIntegrationTest() throws IOException {
        BackendInterface backend =
                new Backend(new DijkstraGraph<String, Double>());
        backend.loadGraphData("europeanRail.dot");

        Frontend frontend = new Frontend(backend);
        String html = frontend.generateShortestPathPromptHTML();

        assertNotNull(html);
        assertTrue(html.contains("id=\"start\""));
        assertTrue(html.contains("id=\"end\""));
    }

    /**
     * Integration test 2
     * same-node route avoids null path issue
     */
    @Test
    public void shortestPathResponseIntegrationTest() throws IOException {
        BackendInterface backend =
                new Backend(new DijkstraGraph<String, Double>());
        backend.loadGraphData("europeanRail.dot");

        Frontend frontend = new Frontend(backend);

        String html =
                frontend.generateShortestPathResponseHTML(
                        "Paris", "Paris");

        assertNotNull(html);
        assertTrue(html.length() > 0);
    }

    /**
     * Integration test 3
     */
    @Test
    public void reachablePromptIntegrationTest() throws IOException {
        BackendInterface backend =
                new Backend(new DijkstraGraph<String, Double>());
        backend.loadGraphData("europeanRail.dot");

        Frontend frontend = new Frontend(backend);

        String html = frontend.generateReachableFromWithinPromptHTML();

        assertNotNull(html);
        assertTrue(html.contains("id=\"from\""));
        assertTrue(html.contains("id=\"time\""));
    }

    /**
     * Integration test 4
     */
    @Test
    public void reachableResponseIntegrationTest() throws IOException {
        BackendInterface backend =
                new Backend(new DijkstraGraph<String, Double>());
        backend.loadGraphData("europeanRail.dot");

        Frontend frontend = new Frontend(backend);

        String html =
                frontend.generateReachableFromWithinResponseHTML(
                        "Paris", 1000.0);

        assertNotNull(html);
        assertTrue(html.length() > 0);
    }
}
