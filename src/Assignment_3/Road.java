package Assignment_3;
public class Road {
    
    // Attributes
    private Location a;
    private Location b;
    private int minutes;
    private int vehiclesPerHour;
    private boolean blocked;
    
    // Constructor
    public Road(Location a, Location b, int minutes, int vehiclesPerHour) {
        this.a = a;
        this.b = b;
        this.minutes = minutes;
        this.vehiclesPerHour = vehiclesPerHour;
    }
    
    // Returning the road the other way round
    public Location other(Location from) {
        if(from == getA()) 
            return getB();
        else if (from == getB()) 
            return getA();
        return null;
    }
    
    // Getters and setters
    public Location getA() {return a;}
    public Location getB() {return b;}
    public int getMinutes() {return minutes;}
    public int getVehiclesPerHour() {return vehiclesPerHour;}
    public boolean isBlocked() {return blocked;}
    
    public void setBlocked(boolean blocked) {this.blocked=blocked;}
}
