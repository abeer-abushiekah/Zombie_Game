package Assignment_3;
public class Event implements Comparable<Event> {
    
    // Attributes
    private int time;
    private int seq;
    private String type;
    private String[] args;
    private Location target;
    private Location source;
    private Road road;
    private Survivor survivor;
    private Location shelter; 
    
    // Constructor
    public Event(int time, String type, String[] args) {
        this.time = time;
        this.type = type;
        this.args = args;
    }
    
    // Comparator
    @Override
    public int compareTo(Event other) {
        if(this.time != other.time) {
            return Integer.compare(this.time, other.time);
        }
        return Integer.compare(this.seq, other.seq);
    }
    
    // Getters and setters
    public int getTime() {return time;}
    public int getSeq() {return seq;}
    public String getType() {return type;}
    public String[] getArgs() {return args;}
    public Location getTarget() {return target;}
    public Location getSource() {return source;}
    public Road getRoad() {return road;}
    public Survivor getSurvivor() {return survivor;}
    public Location getShelter() {return shelter;}
    
    public void setSeq(int seq) {this.seq = seq;}
    public void setTarget(Location target) {this.target=target;}
    public void setSource(Location source) {this.source=source;}
    public void setRoad(Road road) {this.road = road;}
    public void setSurvivor(Survivor survivor) {this.survivor=survivor;}
    public void setShelter(Location shelter) {this.shelter=shelter;}
}
