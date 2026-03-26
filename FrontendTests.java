import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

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
}
