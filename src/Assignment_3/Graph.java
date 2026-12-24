package Assignment_3;
import java.util.ArrayList;
public class Graph {
    
    // Private class for djikstra
    private class Entry {
        Location loc;
        int dist = Integer.MAX_VALUE;
        boolean settled = false;
        Location prev = null;
        Entry(Location loc) { this.loc = loc; }
    }
    
    // Attributes
    private ArrayList<Location> locations = new ArrayList<>();
  
    // Add locations to the graph
    public void addLocation(Location location) {
        location.setIndex(locations.size());   
        locations.add(location);
    }

    // Add roads to the graph
    public void addRoad(Road road) {
        road.getA().getRoads().add(road);      
        road.getB().getRoads().add(road);      
    }
    
    // Finding the nearest shelter's route
    public Route nearestShelter(Location start) {
        return dijkstra(start, null); 
    }
    
    // Finding the shortest route
    public Route shortestRoute(Location start, Location end) {
        return dijkstra(start, end);
    }
    
    // Finding a road
    public Road findRoad(Location x, Location y) {
        for (Road road : x.getRoads()) {
            if (road.other(x) == y) {
                return road;
            }
        }
        return null;
    }
    
    // Djikstra
    private Route dijkstra(Location start, Location end) {
        // Setup: one Entry per location
        Entry[] table = new Entry[locations.size()];
        for (Location loc : locations) {
            table[loc.getIndex()] = new Entry(loc);
        }
        table[start.getIndex()].dist = 0;

        for (Entry table1 : table) {
            // STEP 1: pick the unsettled entry with the smallest dist
            Entry current = null;
            for (Entry e : table) {
                if (e.settled || e.dist == Integer.MAX_VALUE) continue;
                if (current == null
                        || e.dist < current.dist
                        || (e.dist == current.dist && e.loc.getName().compareTo(current.loc.getName()) < 0)) {
                    current = e;
                }
            }

            // STEP 2: nothing reachable left
            if (current == null) return null;

            // STEP 3: settle it
            current.settled = true;

            // STEP 4: is this the goal?
            Location here = current.loc;
            boolean found = (end != null) ? here == end
                    : here.isShelter() && here.getOccupancy() < here.getCapacity();
            if (found) {
                ArrayList<Location> path = new ArrayList<>();
                for (Location p = here; p != null; p = table[p.getIndex()].prev) {
                    path.add(0, p);
                }
                return new Route(here, current.dist, path);
            }

            // STEP 5: relax its roads
            for (Road road : here.getRoads()) {
                Location next = road.other(here);
                if (road.isBlocked() || next.isInfected()) continue;
                Entry n = table[next.getIndex()];
                int candidate = current.dist + road.getMinutes();
                if (candidate < n.dist) {
                    n.dist = candidate;
                    n.prev = here;
                }
            }
        }
        return null;
    }
    
    public ArrayList<Location> getLocations() { return locations;}
}
