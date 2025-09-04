import java.util.List;
import java.util.ArrayList;
import java.io.IOException;
import java.util.NoSuchElementException;

public class Frontend implements FrontendInterface{

    private BackendInterface backend;

    /**
     * Implementing classes should support the constructor below.
     * @param backend is used for shortest path computations
     */
    public Frontend(BackendInterface backend){
      this.backend = backend; 
    }

    /**
     * Returns an HTML fragment that can be embedded within the body of a
     * larger html page.  This HTML output should include:
     * - a text input field with the id="start", for the start location
     * - a text input field with the id="end", for the destination
     * - a button labelled "Find Shortest Path" to request this computation
     * Ensure that these text fields are clearly labelled, so that the user
     * can understand how to use them.
     * @return an HTML string that contains input controls that the user can
     *         make use of to request a shortest path computation
     */
    @Override
    public String generateShortestPathPromptHTML(){
      return """
             <div>
	       <label for="start">Start Location:</label>
	       <input type="text" id="start" placeholder="Enter starting location">
	     </div>
	     <div>
	       <label for="end">Destination:</label>
               <input type="text" id="end" placeholder="Enter destination">
	     </div>
	     <div>
	       <button type="button">Find Shortest Path</button>
	     </div>
	     """;
   }
    
    /**
     * Returns an HTML fragment that can be embedded within the body of a
     * larger html page.  This HTML output should include:
     * - a paragraph (p) that describes the path's start and end locations
     * - an ordered list (ol) of locations along that shortest path
     * - a paragraph (p) that includes the total travel time along this path
     * Or if there is no such path, the HTML returned should instead indicate 
     * the kind of problem encountered.
     * @param start is the starting location to find a shortest path from
     * @param end is the destination that this shortest path should end at
     * @return an HTML string that describes the shortest path between these
     *         two locations
     */
    public String generateShortestPathResponseHTML(String start, String end){
      if(start == null || end == null){
        return "<p>Error: start or end inputs are not valid</p>";
      }
      List<String> locations; 
      List<Double> times;

      //Considers locations not in the graph, not neccesarily null
      try{
	locations = backend.findLocationsOnShortestPath(start, end);
        times = backend.findTimesOnShortestPath(start, end);
      }catch(NoSuchElementException e){
	return "<p>Error: start or end inputs are not valid locations/names</p>";
      }


      //Considers case when nodes exist but aren't connected
      if(locations == null || locations.isEmpty() || times == null || times.isEmpty()){
	return "<p>No path from " + start + " to " + end + ".</p>"; 
      }

      Double totalTime = 0.0;
      for(Double indivTime : times){
	totalTime += indivTime;
      }

      String htmlFrag = "<p>Start to end location: " + start + " to " + end + "</p>\n";
      htmlFrag += "<ol>\n";
      for(String location : locations){
	htmlFrag += " <li>" + location + "</li>\n";
      }
      htmlFrag += "</ol>\n";
      htmlFrag += "<p>Total travel time: " + totalTime + "</p>\n";
      return htmlFrag;
   }

    /**
     * Returns an HTML fragment that can be embedded within the body of a
     * larger html page.  This HTML output should include:
     * - a text input field with the id="from", for the start locations
     * - a button labelled "Closest From All" to submit this request
     * Ensure that this text field is clearly labelled, so that the user
     * can understand that they should enter a comma separated list of as
     * many locations as they would like into this field
     * @return an HTML string that contains input controls that the user can
     *         make use of to request a ten closest destinations calculation
     */
    public String generateClosestDestinationsFromAllPromptHTML(){
      String htmlFrag = "<div>\n";
      htmlFrag += "  <label for=\"from\"> Enter start locations as a comma separated list:</label>\n";
      htmlFrag += "  <input type = \"text\" id=\"from\" name=\"from\" placeholder=\"Locations...\">\n";
      htmlFrag += "</div>\n";
      htmlFrag += "<div>\n";
      htmlFrag += "  <button type=\"button\">Closest From All</button>\n";
      htmlFrag += "</div>\n";
      return htmlFrag;
    }
    
    /**
     * Returns an HTML fragment that can be embedded within the body of a
     * larger html page.  This HTML output should include:
     * - an unordered list (ul) of the start Locations
     * - a paragraph (p) describing the destination that is reached most 
     *        quickly from all of those start locations (summing travel times)
     * - a paragraph that displays the total/summed travel time that it take
     *        to reach this destination from all specified start locations
     * Or if no such destinations can be found, the HTML returned should 
     * instead indicate the kind of problem encountered.
     * @param starts is the comma separated list of starting locations to 
     *         search from
     * @return an HTML string that describes the closest destinations from the
     *         specified start location.
     */    
    public String generateClosestDestinationsFromAllResponseHTML(String starts){
      // Initialize all starting locations as array and arrayList
      String[] startingLocations = starts.split(",");
      List<String> startingLocationsArrayList = new ArrayList<>();
      for(String locations:startingLocations){
        if(!locations.isEmpty()){
          startingLocationsArrayList.add(locations.trim());
       }
      }

      // Find closest destination from all starting locations   
      String closestDestination;
      try{
        closestDestination = backend.getClosestDestinationFromAll(startingLocationsArrayList);
      }catch(NoSuchElementException e){
        return "<p>No valid closest destination</p>\n";
      }

      // Calculate total/summed travel time
      double time = 0.0;
      for (String startingLocation : startingLocationsArrayList){
	List<Double> initialTimes = backend.findTimesOnShortestPath(startingLocation,closestDestination);
        if(initialTimes != null && !initialTimes.isEmpty()){
	  for (Double indivTime : initialTimes){
	    time += indivTime;
          }
        }
      }
      String htmlFrag = "<ul>\n";
      for(String startingLocation : startingLocations){
        htmlFrag += " <li>" + startingLocation.trim() + "</li>\n";
      }
      htmlFrag += "</ul>\n";
      htmlFrag += "<p>The destination that is reached most quickly is: " + closestDestination + "</p>\n";
      htmlFrag += "<p>The total/summed travel time it takes to reach this destination is: " + time +"</p>\n";
      return htmlFrag;
   }
}
