import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class FrontendTests{


 /**
   * roleTest1 tests the outputs of html fragments from generateShortestPathPromtHTML
   * and generateClosestDestinationFromAllPromptHTML
   */
  @Test
  public void roleTest1(){
    //Initialize Frontend instance using placeholders
    GraphADT<String, Double> graph = new Graph_Placeholder();
    Backend_Placeholder fakeBackend = new Backend_Placeholder(graph);    
    Frontend testFrontend = new Frontend(fakeBackend);
    
    //Specify expected outputs as html fragments
    String expectedOutputSP = 
      "<div>\n" +
      "  <label for = \"start\">Start Location:</label>\n" +
      "  <input type =\"text\" id =\"start\" placeholder=\"Enter starting location\">\n" +
      "</div>\n" +
      "<div>\n" +
      "  <label for = \"end\">Destination:</label>\n" +
      "         <input type =\"text\" id =\"end\" placeholder=\"Enter destination\">\n" +
      "</div>\n" +
      "<div>\n" +
      "  <button type=\"button\">Find Shortest Path</button>\n" +
      "</div>";

    String expectedOutputCD = 
      "<div>\n" +
      "  <label for=\"from\"> Enter start locations as a comma seperated list:</label>\n" +
      "  <input type = \"text\" id=\"from\" name=\"from\" placeholder=\"Locations...\">\n" +
      "</div>\n" +
      "<div>\n" +
      "  <button type=\"button\">Closest From All</button>\n" +
      "</div>";

    //Call specified methods
    String actualOutputSP = testFrontend.generateShortestPathPromptHTML();
    String actualOutputCD = testFrontend.generateClosestDestinationsFromAllPromptHTML();
    
    //Validate outputs and functionality
    assertTrue(actualOutputSP.contains(expectedOutputSP));
    assertTrue(actualOutputCD.contains(expectedOutputCD));
  } 

 /**
   * roleTest2 tests the outputs of html fragments from generateShortestPathResponseHTML 
   */
  @Test
  public void roleTest2(){
    //Initialize Frontend instance using placeholders
    GraphADT<String, Double> graph = new Graph_Placeholder();
    Backend_Placeholder fakeBackend = new Backend_Placeholder(graph);    
    Frontend testFrontend = new Frontend(fakeBackend);

    //Specify expected outputs as html fragment
    String expectedOutput = 
      "<p>Start to end location: Union South to Weeks Hall for Geological Sciences;</p>\n" +
      "<ol>\n" +
      " <li>Union South</li>\n" +
      " <li>Computer Sciences and Statistics</li>\n" +
      " <li>Weeks Hall for Geological Sciences</li>\n" +
      "</ol>\n" +
      "<p>Total travel time: 3.0</p>";
    
    //Call specified method
     String actualOutput = testFrontend.generateShortestPathResponseHTML("Union South",
         "Weeks Hall for Geological Sciences");

    //Validate output and functionality
    assertTrue(actualOutput.contains(expectedOutput));
  }

 /**
   * roleTest3 tests the outputs of html fragments from generateClosestDestinationsFromAllResponseHTML 
   */
  @Test
  public void roleTest3(){
    //Initialize Frontend instance using placeholders
    GraphADT<String, Double> graph = new Graph_Placeholder();
    Backend_Placeholder fakeBackend = new Backend_Placeholder(graph);    
    Frontend testFrontend = new Frontend(fakeBackend); 
    String starts = "Union South,Computer Sciences and Statistics";

    //Specify expected outputs as html fragment 
    String expectedOutput = 
      "<ul>\n" +
      " <li>Union South</li>\n" +
      " <li>Computer Sciences and Statistics</li>\n" +
      "</ul>\n" +
      "<p>The destination that is reached most quickly is: Weeks Hall for Geological Sciences</p>\n" +
      "<p>The total/summed travel time it takes to reach this destination is: 5.0</p>";

    //Call specified method 
    String actualOutput = testFrontend.generateClosestDestinationsFromAllResponseHTML(starts);
    
    //Validate output and functionality
    assertTrue(actualOutput.contains(expectedOutput));
  } 
}
