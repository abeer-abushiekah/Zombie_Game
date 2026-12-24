package Assignment_3;
import java.util.ArrayList;

public class RadioSCC {
    
   // Attributes
   private ArrayList<Location> locations = new ArrayList<>();
   private int[] disc;
   private int[] low;
   private boolean[] onStack;
   private ArrayList<Location> stack = new ArrayList<>();
   private int timer;
   private ArrayList<ArrayList<Location>> components = new ArrayList<>();
   
   // Constructor
   RadioSCC(ArrayList<Location> locations) {
       this.locations = locations;
   } 
   
   // Entry point to partition all locations into Strongly Connected Components.
   public ArrayList<ArrayList<Location>> findComponents() {
       int n = locations.size();
       disc = new int[n];
       low = new int[n];
       onStack = new boolean[n];
       stack = new ArrayList<>();
       components = new ArrayList<>();
       timer = 0;
       
       for(int i = 0; i<n; i++) {
           disc[i]=-1;
       }
       
       for (Location location: locations) {
           if (disc[location.getIndex()] == -1) {
               strongConnect(location);
           }
       }
       return components; 
   }
   
   // Recursive DFS helper that computes discovery/low-link values and extracts an SCC once its root node finishes exploring.
   private void strongConnect(Location location) {
       int vi = location.getIndex();
       disc[vi] = timer;
       low[vi] = timer;
       timer++;
       stack.add(location);
       onStack[vi] = true;
       
       for(Location loc : location.getRadioLinks()) {
           int wi = loc.getIndex();
            if (disc[wi] == -1) {
                strongConnect(loc);
                low[vi] = Math.min(low[vi], low[wi]);
            }
            else if (onStack[wi]) {
                low[vi] = Math.min(low[vi], disc[wi]);
            }
        }
       
       if(low[vi] == disc[vi]) {
            ArrayList<Location> group = new ArrayList<>();
            Location popped;
            do {
                popped = stack.remove(stack.size() - 1);
                onStack[popped.getIndex()] = false;
                group.add(popped);
            } while (popped != location);
            components.add(group);
       }
   }
}
