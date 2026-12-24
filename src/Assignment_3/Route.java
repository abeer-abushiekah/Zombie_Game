package Assignment_3;
import java.util.ArrayList;
public class Route {
    
    // Attributes
    private Location destination;
    private int minutes;
    private ArrayList<Location> path;
    
    // Constructor
    public Route(Location destination, int minutes, ArrayList<Location> path) {
        this.destination = destination;
        this.minutes = minutes;
        this.path = path;
    }
    
    // Returning the path line
    public String pathLine() {
        StringBuilder line = new StringBuilder("PATH");
        for (Location loc : path) line.append("|").append(loc.getName());
        return line.toString();
    }
    
    // Getters and setters
    public Location getDestination() {return destination;}
    public int getMinutes() {return minutes;}
    public ArrayList<Location> getPath() {return path;}
}
