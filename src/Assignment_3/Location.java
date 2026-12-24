package Assignment_3;
import java.util.ArrayList;
public class Location {
    
    //Attributes
    private int index;
    private String name;
    private String code;
    private boolean isShelter;
    private int x;
    private int y;
    private int capacity;
    private int occupancy;
    private boolean infected;
    private int infectionTime;
    private ArrayList<Road> roads = new ArrayList<>();
    private ArrayList<Location> radioLinks = new ArrayList<>();
    
    //Constructor
    public Location(String name, String code, boolean isShelter, int x, int y, int capacity) {
        this.name = name;
        this.code = code;
        this.isShelter = isShelter;
        this.x = x;
        this.y = y;
        this.capacity = capacity;
        
    }
    
    //Getters and setters
    public int getIndex() {return index;}
    public String getName() {return name;}
    public String getCode() {return code;}
    public boolean isShelter() {return isShelter;}
    public int getX() {return x;}
    public int getY() {return y;}
    public int getCapacity() {return capacity;}
    public int getOccupancy() {return occupancy;}
    public boolean isInfected() {return infected;}
    public int getInfectionTime() {return infectionTime;}
    public ArrayList<Road> getRoads() {return roads;}
    public ArrayList<Location> getRadioLinks() {return radioLinks;}

    public void setIndex(int index) {this.index = index;}
    public void setOccupancy(int occupancy) {this.occupancy = occupancy;}
    public void setInfected(boolean infected) {this.infected = infected;}
    public void setInfectionTime(int infectionTime) {this.infectionTime = infectionTime;}
}
