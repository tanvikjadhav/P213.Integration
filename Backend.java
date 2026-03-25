import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Backend class that loads graph data from a dot file and provides
 * shortest path and reachable-location functionality through GraphADT.
 */
public class Backend implements BackendInterface {

    private GraphADT<String, Double> graph;
    private List<String> locations;

    /**
     * Creates a new backend that uses the provided graph object.
     *
     * @param graph graph used to store locations and routes
     */
    public Backend(GraphADT<String, Double> graph) {
        this.graph = graph;
        this.locations = new ArrayList<String>();
    }

    /**
     * Loads graph data from a dot file. Any previously loaded nodes are removed
     * before the new file contents are added.
     *
     * @param filename path to the dot file
     * @throws IOException if the file cannot be read
     */
    @Override
    public void loadGraphData(String filename) throws IOException {
        for (int i = 0; i < locations.size(); i++) {
            graph.removeNode(locations.get(i));
        }
        locations.clear();

        File file = new File(filename);
        Scanner scnr = new Scanner(file);

        while (scnr.hasNextLine()) {
            String line = scnr.nextLine().trim();

            if (line.length() == 0 || line.startsWith("//") || line.equals("{")
                    || line.equals("}") || line.startsWith("digraph")) {
                continue;
            }

            if (line.contains("->")) {
                String from = getQuotedString(line, 0);
                String to = getQuotedString(line, 1);
                double weight = getFirstNumber(line);

                if (from != null && to != null) {
                    addLocationIfMissing(from);
                    addLocationIfMissing(to);
                    graph.insertEdge(from, to, weight);
                }
            } else {
                String location = getQuotedString(line, 0);
                if (location != null) {
                    addLocationIfMissing(location);
                }
            }
        }

        scnr.close();
    }

    /**
     * Returns all loaded locations.
     *
     * @return list of all location names
     */
    @Override
    public List<String> getListOfAll() {
        return new ArrayList<String>(locations);
    }

    /**
     * Returns the locations along the shortest path from start to end.
     * Returns an empty list if no path exists.
     *
     * @param start start location
     * @param end end location
     * @return locations on shortest path, or empty list if none exists
     */
    @Override
    public List<String> findLocationsOnShortestPath(String start, String end) {
        try {
            return new ArrayList<String>(graph.shortestPathData(start, end));
        } catch (NoSuchElementException e) {
            return new ArrayList<String>();
        }
    }

    /**
     * Returns the travel times between consecutive locations on the shortest
     * path from start to end. Returns an empty list if no path exists.
     *
     * @param start start location
     * @param end end location
     * @return list of edge weights on the shortest path
     */
    @Override
    public List<Double> findTimesOnShortestPath(String start, String end) {
        List<Double> times = new ArrayList<Double>();
        List<String> path = findLocationsOnShortestPath(start, end);

        if (path.size() < 2) {
            return times;
        }

        for (int i = 0; i < path.size() - 1; i++) {
            try {
                times.add(graph.getEdge(path.get(i), path.get(i + 1)));
            } catch (NoSuchElementException e) {
                return new ArrayList<Double>();
            }
        }

        return times;
    }

    /**
     * Returns all locations reachable from start in maxTime minutes or fewer.
     *
     * @param start starting location
     * @param maxTime maximum allowed path cost
     * @return list of reachable locations
     * @throws NoSuchElementException if start does not exist
     */
    @Override
    public List<String> getReachableFromWithin(String start, double maxTime)
            throws NoSuchElementException {
        if (!graph.containsNode(start)) {
            throw new NoSuchElementException();
        }

        List<String> reachable = new ArrayList<String>();

        for (int i = 0; i < locations.size(); i++) {
            String current = locations.get(i);
            try {
                double cost = graph.shortestPathCost(start, current);
                if (cost <= maxTime) {
                    reachable.add(current);
                }
            } catch (NoSuchElementException e) {
                // skip unreachable locations
            }
        }

        return reachable;
    }

    /**
     * Adds a location to both the graph and the local list if it is not already
     * present.
     *
     * @param location location to add
     */
    private void addLocationIfMissing(String location) {
        if (!locations.contains(location)) {
            graph.insertNode(location);
            locations.add(location);
        }
    }

    /**
     * Returns the nth quoted string from a line, where index 0 is the first
     * quoted string.
     *
     * @param line line to search
     * @param index which quoted string to return
     * @return quoted string contents, or null if not found
     */
    private String getQuotedString(String line, int index) {
        int count = 0;
        int start = -1;

        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) == '"') {
                if (start == -1) {
                    start = i;
                } else {
                    if (count == index) {
                        return line.substring(start + 1, i);
                    }
                    count++;
                    start = -1;
                }
            }
        }

        return null;
    }

    /**
     * Extracts the first positive number appearing in a line.
     *
     * @param line line to search
     * @return first number found
     */
    private double getFirstNumber(String line) {
        String number = "";

        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);

            if ((current >= '0' && current <= '9') || current == '.') {
                number += current;
            } else if (number.length() > 0) {
                return Double.parseDouble(number);
            }
        }

        if (number.length() > 0) {
            return Double.parseDouble(number);
        }

        return 1.0;
    }
}
