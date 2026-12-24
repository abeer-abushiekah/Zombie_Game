package Assignment_3;
public class Survivor {
    
    // Attributes
    private int id;
    private String name;
    private Location district;
    private int priority;
    private int age;
    private String status;
    
    // Constructor
    public Survivor(int id, String name, Location district, int priority, int age) {
        this.id = id;
        this.name = name;
        this.district = district;
        this.priority = priority;
        this.age = age;
        this.status = "WAITING";
    }
    
    // Getters and setters
    public int getID() {return id;}
    public String getName() {return name;}
    public Location getDistrict() {return district;}
    public int getPriority() {return priority;}
    public int getAge() {return age;}
    public String getStatus() {return status;}
    
    public void setStatus(String status) {this.status = status;}
}
