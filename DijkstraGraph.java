// === CS400 File Header Information ===
// Name: Praneeth Gorrepati
// Email: pgorrepati@wisc.edu
// Group and Team: P2.3809
// Lecturer: Florian Heimerl

import java.util.PriorityQueue;
import java.util.List;
import java.util.LinkedList;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * This class extends the BaseGraph data structure with additional methods for
 * computing the total cost and list of node data along the shortest path
 * connecting a provided starting to ending nodes. This class makes use of
 * Dijkstra's shortest path algorithm.
 */
public class DijkstraGraph<NodeType, EdgeType extends Number>
        extends BaseGraph<NodeType, EdgeType>
        implements GraphADT<NodeType, EdgeType> {

    /**
     * While searching for the shortest path between two nodes, a SearchNode
     * contains data about one specific path between the start node and another
     * node in the graph. The final node in this path is stored in its node
     * field. The total cost of this path is stored in its cost field. And the
     * predecessor SearchNode within this path is referenced by the predecessor
     * field (this field is null within the SearchNode containing the starting
     * node in its node field).
     *
     * SearchNodes are Comparable and are sorted by cost so that the lowest cost
     * SearchNode has the highest priority within a java.util.PriorityQueue.
     */
    protected class SearchNode implements Comparable<SearchNode> {
        public Node node;
        public double cost;
        public SearchNode predecessor;

        public SearchNode(Node node, double cost, SearchNode predecessor) {
            this.node = node;
            this.cost = cost;
            this.predecessor = predecessor;
        }

        public int compareTo(SearchNode other) {
            if (cost > other.cost)
                return +1;
            if (cost < other.cost)
                return -1;
            return 0;
        }
    }

    /**
     * Constructor that sets the map that the graph uses.
     */
    public DijkstraGraph() {
        super(new HashtableMap<>());
    }

    /**
     * This helper method creates a network of SearchNodes while computing the
     * shortest path between the provided start and end locations. The
     * SearchNode that is returned by this method is represents the end of the
     * shortest path that is found: it's cost is the cost of that shortest path,
     * and the nodes linked together through predecessor references represent
     * all of the nodes along that shortest path (ordered from end to start).
     *
     * @param start the data item in the starting node for the path
     * @param end   the data item in the destination node for the path
     * @return SearchNode for the final end node within the shortest path
     * @throws NoSuchElementException when no path from start to end is found
     *                                or when either start or end data do not
     *                                correspond to a graph node
     */
    protected SearchNode computeShortestPath(NodeType start, NodeType end) {
        // Check if both start and end nodes exist
        if (!nodes.containsKey(start) || !nodes.containsKey(end)) {
            throw new NoSuchElementException("Start or end node not found in the graph.");
        }

        Node startNode = nodes.get(start);
        Node endNode = nodes.get(end);

        // Priority queue to select the next node with the smallest cost
        PriorityQueue<SearchNode> frontier = new PriorityQueue<>();

        // Map to keep track of visited nodes and their costs
        HashtableMap<Node, Double> visited = new HashtableMap<>();

        // Start from the start node with 0 cost
        frontier.add(new SearchNode(startNode, 0.0, null));

        while (!frontier.isEmpty()) {
            // Get the node with the lowest cost
            SearchNode current = frontier.poll();

            // Skip if already visited
            if (visited.containsKey(current.node)) {
                continue;
            }

            // Mark the node as visited
            visited.put(current.node, current.cost);

            // If we reached the destination, return the final node
            if (current.node == endNode) {
                return current;
            }

            // Explore neighboring edges
            for (Edge edge : current.node.edgesLeaving) {
                if (!visited.containsKey(edge.successor)) {
                    double newCost = current.cost + edge.data.doubleValue();
                    // Add the neighbor to the frontier
                    frontier.add(new SearchNode(edge.successor, newCost, current));
                }
            }
        }

        // If destination not reachable
        throw new NoSuchElementException("No path from start to end found.");
    }

    /**
     * Returns the list of data values from nodes along the shortest path
     * from the node with the provided start value through the node with the
     * provided end value. This list of data values starts with the start
     * value, ends with the end value, and contains intermediary values in the
     * order they are encountered while traversing this shortest path. This
     * method uses Dijkstra's shortest path algorithm to find this solution.
     *
     * @param start the data item in the starting node for the path
     * @param end   the data item in the destination node for the path
     * @return list of data item from node along this shortest path
     */
    public List<NodeType> shortestPathData(NodeType start, NodeType end) {
        // Compute shortest path
        SearchNode endNode = computeShortestPath(start, end);

        // Reconstruct the path by backtracking from endNode to start
        LinkedList<NodeType> path = new LinkedList<>();
        SearchNode currentNode = endNode;
        while (currentNode != null) {
            path.addFirst(currentNode.node.data);
            currentNode = currentNode.predecessor;
        }

        return path;
    }

    /**
     * Returns the cost of the path (sum over edge weights) of the shortest
     * path from the node containing the start data to the node containing the
     * end data. This method uses Dijkstra's shortest path algorithm to find
     * this solution.
     *
     * @param start the data item in the starting node for the path
     * @param end   the data item in the destination node for the path
     * @return the cost of the shortest path between these nodes
     */
    public double shortestPathCost(NodeType start, NodeType end) {
        // Use the computeShortestPath helper to get the cost
        SearchNode endNode = computeShortestPath(start, end);
        return endNode.cost;
    }

    @Test
    /**
     * Test the shortest path between nodes in the graph (example from the lecture).
     * This test verifies that the correct path and cost are calculated between
     * nodes "A" and "D" in the graph.
     */
    public void testShortestPath_ExampleFromLecture() {
        DijkstraGraph<String, Integer> graph = new DijkstraGraph<>();

        // Insert nodes into the graph
        graph.insertNode("A");
        graph.insertNode("B");
        graph.insertNode("C");
        graph.insertNode("D");
        graph.insertNode("E");
        graph.insertNode("F");
        graph.insertNode("G");
        graph.insertNode("H");

        // Insert edges with weights into the graph
        graph.insertEdge("A", "B", 4);
        graph.insertEdge("A", "C", 2);
        graph.insertEdge("A", "E", 15);
        graph.insertEdge("B", "D", 1);
        graph.insertEdge("B", "E", 10);
        graph.insertEdge("C", "D", 5);
        graph.insertEdge("D", "E", 3);
        graph.insertEdge("D", "F", 0);
        graph.insertEdge("F", "D", 2);
        graph.insertEdge("F", "H", 4);
        graph.insertEdge("G", "H", 4);

        // Shortest path from A to D: A -> B -> D
        List<String> path = graph.shortestPathData("A", "D");
        assertEquals(List.of("A", "B", "D"), path);  // Assert that the correct path is returned

        // Check the total cost of the shortest path from A to D
        double cost = graph.shortestPathCost("A", "D");
        assertEquals(5, cost); // A->B (4) + B->D (1) = 5
    }

    @Test
    /**
     * Test the shortest path between different nodes in the same graph.
     * This test verifies that the correct path and cost are calculated between
     * nodes "B" and "E" in the graph.
     */
    public void testShortestPath_SameGraph_DifferentNodes() {
        DijkstraGraph<String, Integer> graph = new DijkstraGraph<>();

        // Insert nodes into the graph
        graph.insertNode("A");
        graph.insertNode("B");
        graph.insertNode("C");
        graph.insertNode("D");
        graph.insertNode("E");
        graph.insertNode("F");
        graph.insertNode("G");
        graph.insertNode("H");

        // Insert edges with weights into the graph
        graph.insertEdge("A", "B", 4);
        graph.insertEdge("A", "C", 2);
        graph.insertEdge("A", "E", 15);
        graph.insertEdge("B", "D", 1);
        graph.insertEdge("B", "E", 10);
        graph.insertEdge("C", "D", 5);
        graph.insertEdge("D", "E", 3);
        graph.insertEdge("D", "F", 0);
        graph.insertEdge("F", "D", 2);
        graph.insertEdge("F", "H", 4);
        graph.insertEdge("G", "H", 4);

        // Shortest path from B to E: B -> D -> E
        List<String> path = graph.shortestPathData("B", "E");
        assertEquals(List.of("B", "D", "E"), path);  // Assert that the correct path is returned

        // Check the total cost of the shortest path from B to E
        double cost = graph.shortestPathCost("B", "E");
        assertEquals(4, cost); // B->D (1) + D->E (3) = 4
    }

    @Test
    /**
     * Test case where no path exists between two nodes.
     * This test verifies that an exception is thrown when attempting to find the
     * shortest path between nodes "X" and "Z" when no path exists in the graph.
     */
    public void testNoPathBetweenNodes() {
        DijkstraGraph<String, Integer> graph = new DijkstraGraph<>();

        // Insert nodes into the graph
        graph.insertNode("X");
        graph.insertNode("Y");
        graph.insertNode("Z");

        // Insert an edge between X and Y
        graph.insertEdge("X", "Y", 3);

        // Check that no path exists from X to Z, expect an exception
        assertThrows(NoSuchElementException.class, () -> graph.shortestPathData("X", "Z"));
    }
    /**
     * Test case for when the start and end node are the same.
     * 
     * This test checks the behavior when the start and end node in the shortest path query are the same.
     * The expected result is that the shortest path consists of only the start node with a cost of 0.
     */
    @Test
    public void testStartAndEndNodeAreTheSame() {
        // Create a graph with nodes A, B, C
        DijkstraGraph<String, Integer> graph = new DijkstraGraph<>();
        graph.insertNode("A");
        graph.insertNode("B");
        graph.insertNode("C");

        // Insert edges between the nodes
        graph.insertEdge("A", "B", 4);
        graph.insertEdge("B", "C", 2);

        // Test when start and end node are the same ("A" to "A")
        List<String> path = graph.shortestPathData("A", "A");
        assertEquals(List.of("A"), path);  // The path should only contain "A"

        // The cost from a node to itself should be 0
        double cost = graph.shortestPathCost("A", "A");
        assertEquals(0, cost);  // The cost is 0 since the start and end are the same
    }

    /**
     * Test case for an empty graph.
     * 
     * This test verifies that when the graph is empty, any path query should throw a NoSuchElementException,
     * as there are no nodes or edges in the graph.
     */
    @Test
    public void testEmptyGraph() {
        // Create an empty graph
        DijkstraGraph<String, Integer> graph = new DijkstraGraph<>();

        // Test that attempting to find a path in an empty graph throws an exception
        assertThrows(NoSuchElementException.class, () -> graph.shortestPathData("A", "B"));
    }

    /**
     * Test case for multiple shortest paths with equal costs.
     * 
     * This test checks the scenario where multiple shortest paths exist between two nodes, all with the same cost.
     * The graph is constructed with multiple paths from "A" to "D", all with the same cost. 
     * The test verifies that either of the valid paths is returned, and the cost is correct.
     */
    @Test
    public void testMultipleEqualCostPaths() {
        // Create a graph with nodes A, B, C, D
        DijkstraGraph<String, Integer> graph = new DijkstraGraph<>();
        graph.insertNode("A");
        graph.insertNode("B");
        graph.insertNode("C");
        graph.insertNode("D");

        // Insert edges with cost 1
        graph.insertEdge("A", "B", 1);
        graph.insertEdge("A", "C", 1);
        graph.insertEdge("B", "D", 1);
        graph.insertEdge("C", "D", 1);

        // Shortest paths from A to D: A -> B -> D 
        List<String> path = graph.shortestPathData("A", "D");

        // Check that the result is either A -> B -> D 
        assertTrue(path.equals(List.of("A", "B", "D")));

        // Verify that the cost for both paths is 2
        double cost = graph.shortestPathCost("A", "D");
        assertEquals(2, cost);  // Cost is the same for both paths
    }
}
