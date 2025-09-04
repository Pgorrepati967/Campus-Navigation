import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.util.List;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.ArrayList;

public class BackendTests {

  /**
   * Test loading graph data into the backend. Ensures no exceptions are thrown, the graph is
   * populated, and the correct number of nodes is loaded.
   */
  @Test
  public void backendTest1() {
    Graph_Placeholder graph = new Graph_Placeholder();
    Backend backend = new Backend(graph);

    // Ensure no exceptions are thrown when loading data
    assertDoesNotThrow(() -> backend.loadGraphData("campus.dot"),
        "Loading graph data should not throw an exception");

    // Ensure graph is not empty after loading data
    assertFalse(graph.getAllNodes().isEmpty(), "Graph should not be empty after loading data");

    // Check the number of nodes in the graph
    assertEquals(4, graph.getAllNodes().size());
  }

  /**
   * Test finding locations on the shortest path between two locations. Validates the correctness of
   * the shortest path between Union South and Weeks Hall for Geological Sciences.
   */
  @Test
  public void backendTest2() throws IOException {
    Graph_Placeholder graph = new Graph_Placeholder();
    Backend backend = new Backend(graph);
    backend.loadGraphData("campus.dot");

    // Find the shortest path
    List<String> path =
        backend.findLocationsOnShortestPath("Union South", "Weeks Hall for Geological Sciences");

    // Define the expected path
    List<String> expected = Arrays.asList("Union South", "Computer Sciences and Statistics",
        "Weeks Hall for Geological Sciences");

    // Validate the shortest path
    assertNotNull(path, "Shortest path should not be null");
    assertFalse(path.isEmpty(), "Shortest path should contain at least one node");
    assertEquals(expected, path);
  }

  /**
   * Test finding travel times on the shortest path. Verifies that travel times for segments on the
   * shortest path are correctly retrieved.
   */
  @Test
  public void backendTest3() throws IOException {
    Graph_Placeholder graph = new Graph_Placeholder();
    Backend backend = new Backend(graph);
    backend.loadGraphData("campus.dot");

    // Find the travel times on the shortest path
    List<Double> travelTimes =
        backend.findTimesOnShortestPath("Union South", "Weeks Hall for Geological Sciences");

    // Validate travel times
    assertNotNull(travelTimes, "Travel times list should not be null");
    assertFalse(travelTimes.isEmpty(), "Travel times list should not be empty");
    assertEquals(2, travelTimes.size(), "There should be travel times for two segments");
  }

  /**
   * Test listing all locations in the graph. Ensures that all locations are retrieved and validated
   * against an expected list.
   */
  @Test
  public void backendTest4() throws IOException {
    Graph_Placeholder graph = new Graph_Placeholder();
    Backend backend = new Backend(graph);
    backend.loadGraphData("campus.dot");

    // Get list of all locations
    List<String> locations = backend.getListOfAllLocations();

    // Define the expected list of locations
    List<String> expected = Arrays.asList("Union South", "Computer Sciences and Statistics",
        "Weeks Hall for Geological Sciences", "Memorial Union");

    // Validate the list of locations
    assertNotNull(locations, "List of locations should not be null");
    assertFalse(locations.isEmpty(), "There should be at least one location in the graph");
    assertEquals(expected, locations);
  }

  /**
   * Test getting the closest destination from all start locations. Ensures the closest destination
   * is correctly identified based on start locations.
   */
  @Test
  public void backendTest5() throws IOException {
    Graph_Placeholder graph = new Graph_Placeholder();
    Backend backend = new Backend(graph);
    backend.loadGraphData("campus.dot");

    // Define a list of start locations
    List<String> startLocations = Arrays.asList("Union South", "Computer Sciences and Statistics");

    // Get the closest destination from all start locations
    String closestDestination = backend.getClosestDestinationFromAll(startLocations);

    // Validate the closest destination
    assertNotNull(closestDestination, "Closest destination should not be null");
    assertTrue(graph.getAllNodes().contains(closestDestination),
        "Closest destination should be a valid node in the graph");
    assertEquals("Weeks Hall for Geological Sciences", closestDestination);
  }

  /**
   * Tests that the graph data is successfully loaded and contains expected nodes.
   */
  @Test
  public void IntegrationTest1()throws IOException {
    DijkstraGraph graph = new DijkstraGraph();
    Backend backend = new Backend(graph);
    Frontend frontend = new Frontend(backend);

    // Ensure loading graph data does not throw any exceptions
    assertDoesNotThrow(() -> backend.loadGraphData("campus.dot"),
        "Loading graph data should not throw an exception");

    // Check that the graph has nodes after loading
    assertFalse(graph.getAllNodes().isEmpty(), "Graph should not be empty after loading data");

    // Check the graph contains a specific number of nodes
    assertEquals(160, graph.getAllNodes().size());

    // Validate some of the specific that nodes exist in the graph
    assertTrue(graph.containsNode("Memorial Union"), "Graph should contain Memorial Union");
    assertTrue(graph.containsNode("Humbucker Apartments"),"Graph should contain Humbucker Apartments");
    assertTrue(graph.containsNode("Computer Sciences and Statistics"),"Graph should contain Conputer Science and Statistics");
    assertTrue(graph.containsNode("Vantage Point"),"Graph should contain Vantage Point");
    assertTrue(graph.containsNode("Mosse Humanities Building"),"Graph shoul,d contain Mosse Humanities Building");
  }

  /**
   * Tests shortest path response generation with valid start and end points.
   */
  @Test
  public void IntegrationTest2() throws IOException {
    DijkstraGraph graph = new DijkstraGraph();
    Backend backend = new Backend(graph);
    Frontend frontend = new Frontend(backend);
    backend.loadGraphData("campus.dot");

    String start = "Chadbourne Residence Hall";
    String end = "University Club";

    // Generate HTML for the shortest path result
    String html = frontend.generateShortestPathResponseHTML(start, end);

    // Validate that HTML includes path description and listed nodes
    assertTrue(html.contains("<p>Start to end location: Chadbourne Residence Hall to University Club</p>"),
        "HTML should describe the path from start to destination.");
    assertTrue(html.contains("<ol>"), "HTML should contain an ordered list for the path.");
    assertTrue(html.contains("<li>Chadbourne Residence Hall</li>"),"HTML should contain Chadbourne Residence Hall");
    assertTrue(html.contains("<li>Mosse Humanities Building</li>"),"HTML should contain Mosse Humanities Building");
    assertTrue(html.contains("<li>University Club</li>"),"HTML should contain University Club");
    assertTrue(html.contains("<p>Total travel time: 285.0</p>"),
        "HTML should display the correct total travel time.");
  }

  /**
   * Tests shortest path generation when destination is not in the graph.
   */
  @Test
  public void IntegrationTest3() throws IOException {
    DijkstraGraph graph = new DijkstraGraph();
    Backend backend = new Backend(graph);
    Frontend frontend = new Frontend(backend);
    backend.loadGraphData("campus.dot");

    String start = "fakeStartLocation"; // invalid Start Location
    String end = "fakeDestination"; // Invalid destination

    String html = frontend.generateShortestPathResponseHTML(start, end);

    // Should indicate some kind of error or fallback response
    assertTrue(html.contains("<p>No path from " + start + " to "+ end + ".</p>"),
        "indicate the kind of problem encountered\n");
  }

  /**
   * Tests closest destination calculation and HTML output from multiple start points.
   */
  @Test
  public void IntegrationTest4() throws IOException{
    DijkstraGraph graph = new DijkstraGraph();
    Backend backend = new Backend(graph);
    Frontend frontend = new Frontend(backend);
    backend.loadGraphData("campus.dot");

    String startLocations = "Chadbourne Residence Hall, Memorial Union,Education Building";

    String html = frontend.generateClosestDestinationsFromAllResponseHTML(startLocations);

    // Verify listed start locations are present in the HTML output
    assertTrue(html.contains("<li>Chadbourne Residence Hall</li>"),"HTML should contain Chadbourne Residence Hall");
    assertTrue(html.contains("<li>Memorial Union</li>"),"HTML should contain Memorial Union");
    assertTrue(html.contains("<li>Education Building</li>"),"HTML should contain Education Building");

    // Check for calculated optimal destination and total travel time description
    assertTrue(
        html.contains("<p>The destination that is reached most quickly is: Science Hall</p>"),"HTML should describe the destination that is reached most quickly from all of those start locations");
    assertTrue(html
        .contains("<p>The total/summed travel time it takes to reach this destination is: 621.5999999999999</p>"),"HTML should displays the total/summed travel time that it takes to reach this destination from all specified start locations");
  }

  /**
   * Tests response when no valid destination is found from given start locations.
   */
  @Test
  public void IntegrationTest5() throws IOException{
    DijkstraGraph graph = new DijkstraGraph();
    Backend backend = new Backend(graph);
    Frontend frontend = new Frontend(backend);
    backend.loadGraphData("campus.dot");

    String startLocations = "Home"; // Invalid start location

    String html = frontend.generateClosestDestinationsFromAllResponseHTML(startLocations);
    // Expect a response indicating no valid closest destination
    assertTrue(html.contains("<p>No valid closest destination</p>"),
        "HTML should return no destinations.");
  }

}
