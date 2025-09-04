import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.ArrayList;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 * Backend class implementing BackendInterface to handle graph-based shortest path computations.
 */
public class Backend implements BackendInterface {
  private GraphADT<String, Double> graph;

  /**
   * Constructor to initialize the backend with a graph object.
   * 
   * @param graph object to store the backend's graph data
   */
  public Backend(GraphADT<String, Double> graph) {
    this.graph = graph; // Initialize the graph object
  }

  /**
   * Loads graph data from a dot file. If a graph was previously loaded, this method should first
   * delete the contents (nodes and edges) of the existing graph before loading a new one.
   * 
   * @param filename the path to a dot file to read graph data from
   * @throws IOException if there was any problem reading from this file
   */
  @Override
  public void loadGraphData(String filename) throws IOException {
    // Clears all existing edges from the graph data
    // Get all nodes (cache the result to avoid redundant calls)
    List<String> allNodes = graph.getAllNodes();

    // Remove all edges
    for (String pred : allNodes) {
      for (String succ : allNodes) {
        if (graph.containsEdge(pred, succ)) {
            graph.removeEdge(pred, succ); // Remove edge from graph
        }
      }
    }

    // Remove all nodes
    for (String node : allNodes) {
      graph.removeNode(node); // Assuming there's a removeNode method
    }

    // Read all lines from the DOT file
    try {
      List<String> lines = Files.readAllLines(Paths.get(filename));
      Pattern pattern = Pattern
          .compile("\\s*\"([^\"]+)\"\\s*->\\s*\"([^\"]+)\"\\s*\\[seconds=([0-9\\.]+)\\]\\s*;");
      // Regex to match DOT format

      for (String line : lines) {
        Matcher matcher = pattern.matcher(line); // Apply the patterns to see which string  match the expression/format of what was expected

        if (matcher.matches()) { // If line matches the pattern, extract details
          String fromNode = matcher.group(1); // Extract from-node
          String toNode = matcher.group(2); // Extract to-node
          double weight = Double.parseDouble(matcher.group(3)); // Extract weight (travel time)

          // Add nodes if they don't already exist in the graph
          if (!graph.containsNode(fromNode)) {
            graph.insertNode(fromNode); // Insert from-node
          }
          if (!graph.containsNode(toNode)) {
            graph.insertNode(toNode); // Insert to-node
          }

          // Insert edge if it doesn’t already exist
          if (!graph.containsEdge(fromNode, toNode)) {
            graph.insertEdge(fromNode, toNode, weight); // Insert edge with weight
          }
        }
      }
    } catch (IOException e) {
      throw new IOException("File Could not be Properly read"); // throw exception if file reading fails
    }
  }

  /**
   * Returns a list of all locations (node data) available in the graph.
   * 
   * @return list of all location names
   */
  @Override
  public List<String> getListOfAllLocations() {
    return new ArrayList<>(graph.getAllNodes()); // Return a copy of all nodes in the graph
  }

  /**
   * Return the sequence of locations along the shortest path from startLocation to endLocation, or
   * an empty list if no such path exists.
   * 
   * @param startLocation the start location of the path
   * @param endLocation   the end location of the path
   * @return a list with the nodes along the shortest path from startLocation to endLocation, or an
   *         empty list if no such path exists
   */
  @Override
  public List<String> findLocationsOnShortestPath(String startLocation, String endLocation) {
    try {
      return graph.shortestPathData(startLocation, endLocation); // Find shortest path using graph's
                                                                 // method
    } catch (NoSuchElementException e) {
      return new ArrayList<>(); // Return empty list if no path exists
    }
  }

  /**
   * Return the walking times in seconds between each two nodes on the shortest path from
   * startLocation to endLocation, or an empty list of no such path exists.
   * 
   * @param startLocation the start location of the path
   * @param endLocation   the end location of the path
   * @return a list with the walking times in seconds between two nodes along the shortest path from
   *         startLocation to endLocation, or an empty list if no such path exists
   */
  @Override
  public List<Double> findTimesOnShortestPath(String startLocation, String endLocation) {
    List<Double> times = new ArrayList<>(); // List to store travel times

    // Get the shortest path between locations
    List<String> path = findLocationsOnShortestPath(startLocation, endLocation);

    if (path == null || path.isEmpty()) { // If no path exists, return an empty list
        return times;
    }

    // If start and end are the same, return an empty list of times
    if (startLocation.equals(endLocation)) {
        return times;
    }

    // Iterate through the path to get travel times for each segment
    for (int i = 0; i < path.size() - 1; i++) {
        try {
            // Add a valid fetched travel time/edge weight to the list
            times.add(graph.getEdge(path.get(i), path.get(i + 1)));  // Fixed closing parenthesis
        } catch (NoSuchElementException e) {
            // Handle the case where no edge exists between the two locations
            return new ArrayList<>();
        }
    }

    return times; // Return the list of travel times
  }

  /**
   * Returns the location can be reached from all of the specified start locations in the shortest
   * total time: minimizing the sum of the travel times from each start locations.
   * 
   * @param startLocations the list of locations to minimize travel time from
   * @return the location that can be reached in the shortest total time from all of the specified
   *         start locations
   * @throws NoSuchElementException if there is no destination that can be reached from all of the
   *                                start locations, or if any of the start locations does not exist
   *                                within the graph
   */
  @Override
  public String getClosestDestinationFromAll(List<String> startLocations)
      throws NoSuchElementException {
    String bestLocation = null;
    double minTotalTime = Double.MAX_VALUE; // Initialize minimum total time as infinity

    // Loop through all locations in the graph
    for (String location : getListOfAllLocations()) {
      double totalTime = 0; // Reset total time for each location
      boolean valid = true; // Flag to indicate if all start locations can reach this location

      // Calculate the total time from all start locations to the current location
      for (String start : startLocations) {
        try {
          if(!graph.containsNode(start)){
               throw new NoSuchElementException("location " + start+ " is not included in the graph");
          }
          double time = graph.shortestPathCost(start, location); // Get time to the current location
          totalTime += time; // Add to the total time
        } catch (NoSuchElementException e) {
          valid = false; // Mark as invalid if any start location cannot reach the location
          break; // Stop checking if the location is unreachable from any start
        }
      }

      // If this location is valid and has a shorter total time, update the best location
      if (valid && totalTime < minTotalTime) {
        minTotalTime = totalTime;
        bestLocation = location;
      }
    }

    // Throw an exception if no valid destination was found
    if (bestLocation == null) {
      throw new NoSuchElementException("No reachable destination from all start locations.");
    }
    return bestLocation; // Return the closest destination
  }
}
