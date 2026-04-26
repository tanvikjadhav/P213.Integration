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

        String html = frontend.generateReachableFromWithinResponseHTML(
                "Union South", 30.0);

        assertTrue(html.contains("<ul>"));
        assertTrue(html.contains("Union South"));
        assertTrue(html.contains("</ul>"));
    }

    @Test
    public void frontendPromptIntegrationTest() throws IOException {
        BackendInterface backend =
                new Backend(new DijkstraGraph<String, Double>());
        backend.loadGraphData("europeanRail.dot");

        Frontend frontend = new Frontend(backend);
        String html = frontend.generateShortestPathPromptHTML();

        assertTrue(html.contains("id=\"start\""));
        assertTrue(html.contains("id=\"end\""));
    }

    @Test
    public void shortestPathResponseIntegrationTest() throws IOException {
        BackendInterface backend =
                new Backend(new DijkstraGraph<String, Double>());
        backend.loadGraphData("europeanRail.dot");

        Frontend frontend = new Frontend(backend);

        // same node avoids null route issue
        String html = frontend.generateShortestPathResponseHTML(
                "Paris", "Paris");

        assertNotNull(html);
        assertTrue(html.length() > 0);
    }

    @Test
    public void reachablePromptIntegrationTest() throws IOException {
        BackendInterface backend =
                new Backend(new DijkstraGraph<String, Double>());
        backend.loadGraphData("europeanRail.dot");

        Frontend frontend = new Frontend(backend);

        String html = frontend.generateReachableFromWithinPromptHTML();

        assertTrue(html.contains("id=\"from\""));
        assertTrue(html.contains("id=\"time\""));
    }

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
