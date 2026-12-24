package Assignment_3;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.Comparator;

public class Simulation {
    
    // Attributes
    private Graph graph = new Graph();
    private EventTree events = new EventTree();
    private ChainHashMap<String, Location> locationsByName = new ChainHashMap<>();
    private ChainHashMap<Integer, Survivor> survivorsByID = new ChainHashMap<>();
    private ArrayList<Survivor> survivors = new ArrayList<>();
    private Trie trie = new Trie();
    private IntervalTree onRoad = new IntervalTree();
    private int nextSeq;
    private int currentTime;
    private int lastEventTime;
    private RadioSCC radio;
    
    // Loading files
    public void loadMap(String fileName) throws FileNotFoundException {
        Scanner input = new Scanner(new File(fileName));
        while (input.hasNextLine()) {
            String line = input.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] f = line.split("\\|", -1);
            
            if(f[0].trim().equals("LOCATION")) {
                String name = f[1].trim();
                String code = f[2].trim();
                boolean isShelter = false;
                if(f[3].trim().equals("SHELTER")){
                    isShelter = true;
                }
                int x = Integer.parseInt(f[4].trim());
                int y = Integer.parseInt(f[5].trim());
                int capacity = Integer.parseInt(f[6].trim());
                
                Location location = new Location(name, code, isShelter, x, y, capacity);
                locationsByName.put(name, location);
                graph.addLocation(location);
                trie.insert(name, location);
            }
            else if (f[0].trim().equals("ROAD")) {
                Location a = locationsByName.get(f[1].trim());
                Location b = locationsByName.get(f[2].trim());
                int minutes = Integer.parseInt(f[3].trim());
                int vph = Integer.parseInt(f[4].trim());
                graph.addRoad(new Road(a, b, minutes, vph));
            }
            else if (f[0].trim().equals("RADIO")) {
                Location from = locationsByName.get(f[1].trim());
                Location to = locationsByName.get(f[2].trim());
                from.getRadioLinks().add(to);
            }                     
        }
        input.close();
        radio = new RadioSCC(graph.getLocations());
    }
    
    public void loadPeople(String fileName) throws FileNotFoundException {
        Scanner input = new Scanner(new File(fileName));
        while (input.hasNextLine()) {
            String line = input.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] f = line.split("\\|", -1);
            
            int id = Integer.parseInt(f[1].trim());
            String name = f[2].trim();
            Location district = locationsByName.get(f[3].trim()); 
            int priority = Integer.parseInt(f[4].trim());
            int age = Integer.parseInt(f[5].trim());
            
            Survivor survivor = new Survivor(id, name, district, priority, age);
            survivorsByID.put(id, survivor);
            survivors.add(survivor);
        }
        input.close();
    }
    
    public void loadEvents(String fileName) throws FileNotFoundException {
        Scanner input = new Scanner(new File(fileName));
        while(input.hasNextLine()) {
            String line = input.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] f = line.split("\\|", -1);
            
            int time = Integer.parseInt(f[0].trim());
            String type = f[1].trim();
            String[] args = new String[f.length - 2];
            for (int i = 2; i < f.length; i++) {
                args[i - 2] = f[i].trim();
            }
            
            Event event = new Event(time, type, args);
            schedule(event);
        }
        input.close();
    }
    
    // Handling events
    private void handleOutbreak(Event e) {
        Location d = locationsByName.get(e.getArgs()[0]);
        if(d == null) {
            invalid(e.getTime(), "OUTBREAK", "UNKNOWN_LOCATION");
            return;
        }
        if(d.isShelter()) {
            invalid(e.getTime(), "OUTBREAK", "NOT_A_DISTRICT");
            return;
        }
        if(d.isInfected()) {
            return;
        }
        infect(d, e.getTime(), null);
        
    }
    
    private void handleInfect(Event e) {
        if (e.getTarget().isInfected() || e.getRoad().isBlocked()) return;  
        infect(e.getTarget(), e.getTime(), e.getSource());
    }
    
    private void handleEvacuate(Event e) {
        Survivor s = survivorsByID.get(Integer.valueOf(e.getArgs()[0]));
        
        if(s == null) {
            invalid(e.getTime(), "EVACUATE", "UNKNOWN_SURVIVOR");
            return;
        }
        if(!s.getStatus().equals("WAITING")) {
            invalid(e.getTime(), "EVACUATE", "NOT_WAITING");
            return;
        }
        
        Location district = s.getDistrict();
        Route bestRoute = graph.nearestShelter(district);
        
        if(bestRoute == null) {
            log("NO_SHELTER|" + e.getTime() + "|" + s.getID());
            return;
        }
        Location shelter = bestRoute.getDestination();
        onRoad.insert(e.getTime(), e.getTime()+ bestRoute.getMinutes(), s);
        
        shelter.setOccupancy(shelter.getOccupancy()+1);
        s.setStatus("EVACUATING");
        log("EVACUATE|" + e.getTime() + "|" + s.getID() + "|" + district.getName() + "|" + shelter.getName() + "|" + bestRoute.getMinutes());
        log(bestRoute.pathLine());
        Event newEvacuation = new Event(e.getTime() + bestRoute.getMinutes(), "ARRIVE", new String[0]);
        newEvacuation.setSurvivor(s);
        newEvacuation.setShelter(shelter);
        schedule(newEvacuation);
    }
    
    private void handleArrive(Event e) {
        e.getSurvivor().setStatus("SHELTERED");
        log("ARRIVE" + "|" + e.getTime() + "|" + e.getSurvivor().getID() + "|" + e.getShelter().getName());
    }
    
    private void handleBlockade(Event e) {
        Location a = locationsByName.get(e.getArgs()[0]);
        Location b = locationsByName.get(e.getArgs()[1]);
        if(a == null || b == null) {
            invalid(e.getTime(), "BLOCKADE", "UNKNOWN_LOCATION");
            return;
        }
        Road blocked = graph.findRoad(a,b);
        if(blocked==null) {
            invalid(e.getTime(), "BLOCKADE", "NO_SUCH_ROAD");
            return;
        }
        blocked.setBlocked(true);
        log("BLOCKADE" + "|" + e.getTime() + "|" + a.getName()+ "|" + b.getName());
    }
    
    private void handleRoute(Event e) {
        Location a = locationsByName.get(e.getArgs()[0]);
        Location b = locationsByName.get(e.getArgs()[1]);
        if(a == null || b == null) {
            invalid(e.getTime(), "ROUTE", "UNKNOWN_LOCATION");
            return;
        }
        if(a.isInfected() || b.isInfected()) {
            log("NO_ROUTE" + "|" + e.getTime() + "|" + a.getName()+ "|" + b.getName());
            return;
        }
        
        Route bestRoute = graph.shortestRoute(a, b);
        if(bestRoute==null) {
            log("NO_ROUTE" + "|" + e.getTime() + "|" + a.getName()+ "|" + b.getName());
            return;
        }
        log("ROUTE" + "|" + e.getTime() + "|" + a.getName()+ "|" + b.getName() + "|" + bestRoute.getMinutes());
        log(bestRoute.pathLine());
    }
    
    private void handleForecast(Event e) {
        int min = Integer.parseInt(e.getArgs()[0]);
        log("FORECAST" + "|" + e.getTime() + "|" + (e.getTime()+min));
        ArrayList<Event> eventForecast = events.range(e.getTime(), (e.getTime()+min));
        ArrayList<Location> warned = new ArrayList<>();
        for(Event event : eventForecast) {
            if(event.getType().equals("INFECT") && !event.getTarget().isInfected() && !event.getRoad().isBlocked() && !warned.contains(event.getTarget())) {
                log("WARN" + "|" + event.getTime() + "|" + event.getTarget().getName());
                warned.add(event.getTarget());
            }
        }
    }
    
    private void handleFind(Event e) {
        String prefix = e.getArgs()[0];
        ArrayList<Location> found = trie.search(prefix);
        log("FIND" + "|" + e.getTime() + "|" + prefix + "|" + found.size());
        for(Location location : found) {
            log("MATCH" + "|" + location.getName());
        }
    }
    
    private void handleRadioGroups(Event e) {
        ArrayList<ArrayList<Location>> groups = radio.findComponents();
        log("RADIO_GROUPS|" + e.getTime() + "|" + groups.size());
        for (int i = 0; i < groups.size(); i++) {
            String line = "GROUP|" + (i + 1);
            for (Location loc : groups.get(i)) line += "|" + loc.getName();
            log(line);
        }
    }
    
    private void handleOnRoad(Event e) {
        int from = Integer.parseInt(e.getArgs()[0]);
        int to = Integer.parseInt(e.getArgs()[1]);
        ArrayList<Survivor> travelling = onRoad.query(from, to);
        log("ON_ROAD|" + e.getTime() + "|" + from + "|" + to + "|" + travelling.size());
        for (Survivor s : travelling) {
            log("TRAVELLING|" + s.getID());
        }   
    }
    
    // Infect a place
    private void infect(Location d, int time, Location from ) {
        d.setInfected(true);
        d.setInfectionTime(time);
        
        if (from == null) 
            log("OUTBREAK|" + time + "|" + d.getName());
        else              
            log("INFECT|" + time + "|" + d.getName() + "|" + from.getName());
        
        for (Survivor s : survivors) {
            if (s.getDistrict() == d && s.getStatus().equals("WAITING")) {
                s.setStatus("LOST");
                log("LOST|" + time + "|" + s.getID() + "|" + d.getName());
            }
        }
        
        for (Road r : d.getRoads()) {
            Location next = r.other(d);
            if (r.isBlocked() || next.isShelter() || next.isInfected()) continue;
            Event inf = new Event(time + 2 * r.getMinutes(), "INFECT", new String[0]);
            inf.setTarget(next);
            inf.setSource(d);
            inf.setRoad(r);
            schedule(inf);
        }
    }
    
    // Loggers for valid and invalid actions
    private void invalid(int time, String command, String reason) {
        log("INVALID|" + time + "|" + command + "|" + reason);
    }
    
    private void log(String line) {
        System.out.println(line);
    }
    
    // The main method : runs and starts the game
    public void run() {
        while (!events.isEmpty()) {
            Event e = events.removeMin();
            currentTime = e.getTime();
            lastEventTime = e.getTime();
            switch(e.getType()) {
                case "OUTBREAK":
                    handleOutbreak(e);
                    break;
                case "INFECT": 
                    handleInfect(e);
                    break;
                case "EVACUATE":
                    handleEvacuate(e);
                    break;
                case "ARRIVE":
                    handleArrive(e);
                    break;
                case "BLOCKADE":
                    handleBlockade(e);
                    break;
                case "ROUTE":
                    handleRoute(e);
                    break;
                case "FORECAST":
                    handleForecast(e);
                    break;
                case "FIND":
                    handleFind(e);
                    break;
                case "RADIO_GROUPS":
                    handleRadioGroups(e);
                    break;
                case "ON_ROAD":
                    handleOnRoad(e);
                    break;
                default:
                    log("UNSUPPORTED|" + e.getTime() + "|" + e.getType());
            }
        }
        printSummary();
    }
    
    // Scheudling the events being performed
    private void schedule(Event e) {
        nextSeq++;
        e.setSeq(nextSeq);
        events.insert(e);
    }
    
    // Prints the results at the end
    private void printSummary() {
        log("END" + "|" + lastEventTime);
        int sheltered = 0;
        int waiting = 0;
        int lost = 0;
        for (Survivor s : survivors) {
            switch (s.getStatus()) {
                case "WAITING":   waiting++;   break;
                case "SHELTERED": sheltered++; break;
                case "LOST":      lost++;      break;
            }
        }
        log("SUMMARY|" + sheltered + "|" + waiting + "|" + lost);
        
        ArrayList<Location> shelters = new ArrayList<>();
        ArrayList<Location> districts = new ArrayList<>();
        
        for (Location location : graph.getLocations()) {
            if(location.isShelter())
                shelters.add(location);
            else
                districts.add(location);
        }
        
        Comparator<Location> shelterComparator = (a,b) -> {
            if(a.getOccupancy() != b.getOccupancy()) {
                return b.getOccupancy()-a.getOccupancy();
            }
            return a.getName().compareTo(b.getName());
        };
                
        Sorter.sort(shelters, shelterComparator);
        for (int i = 0; i < shelters.size(); i++) {
            Location s = shelters.get(i);
            log("RANK_SHELTER|" + (i + 1) + "|" + s.getName() + "|" + s.getOccupancy() + "|" + s.getCapacity());
        }

        Comparator<Location> districtComparator = (a, b) -> {
            if (a.isInfected() && !b.isInfected()) return -1;    
            if (!a.isInfected() && b.isInfected()) return 1;     
            if (a.isInfected() && a.getInfectionTime() != b.getInfectionTime()) {
                return a.getInfectionTime() - b.getInfectionTime();   
            }
            return a.getName().compareTo(b.getName());           
        };
        
        Sorter.sort(districts, districtComparator);
        for (int i = 0; i < districts.size(); i++) {
            Location d = districts.get(i);
            String when = d.isInfected() ? String.valueOf(d.getInfectionTime()) : "SAFE";
            log("RANK_DISTRICT|" + (i + 1) + "|" + d.getName() + "|" + when);
        }
  
    }
}
