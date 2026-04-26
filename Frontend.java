import java.util.List;
import java.util.NoSuchElementException;

public class Frontend implements FrontendInterface {

    private BackendInterface backend;

    public Frontend(BackendInterface backend) {
        this.backend = backend;
    }

    public String generateShortestPathPromptHTML() {
        return "<p><label for=\"start\">Start Location: </label>"
            + "<input type=\"text\" id=\"start\" name=\"start\"></p>"
            + "<p><label for=\"end\">End Location: </label>"
            + "<input type=\"text\" id=\"end\" name=\"end\"></p>"
            + "<button>Find Shortest Path</button>";
    }

    public String generateShortestPathResponseHTML(String start, String end) {
        List<String> locations = backend.findLocationsOnShortestPath(start, end);
        List<Double> times = backend.findTimesOnShortestPath(start, end);
        if (locations.isEmpty()) {
            return "<p>No path found from " + start + " to " + end + ".</p>";
        }
        String html = "<p>Path from " + start + " to " + end + ":</p>";
        html += "<ol>";
        for (String loc : locations) {
            html += "<li>" + loc + "</li>";
        }
        html += "</ol>";
        double total = 0;
        for (Double t : times) {
            total += t;
        }
        html += "<p>Total time: " + total + " minutes.</p>";
        return html;
    }

    public String generateReachableFromWithinPromptHTML() {
        return "<p><label for=\"from\">Start Location: </label>"
            + "<input type=\"text\" id=\"from\" name=\"from\"></p>"
            + "<p><label for=\"time\">Maximum Time (minutes): </label>"
            + "<input type=\"text\" id=\"time\" name=\"time\"></p>"
            + "<button>Reachable From Within</button>";
    }

    public String generateReachableFromWithinResponseHTML(String start, double maxTime) {
        try {
            List<String> reachable = backend.getReachableFromWithin(start, maxTime);
            if (reachable.isEmpty()) {
                return "<p>No locations reachable from " + start
                    + " within " + maxTime + " minutes.</p>";
            }
            String html = "<p>Locations reachable from " + start
                + " within " + maxTime + " minutes:</p>";
            html += "<ul>";
            for (String loc : reachable) {
                html += "<li>" + loc + "</li>";
            }
            html += "</ul>";
            return html;
        } catch (NoSuchElementException e) {
            return "<p>Error: " + start + " is not a valid location.</p>";
        }
    }
}
