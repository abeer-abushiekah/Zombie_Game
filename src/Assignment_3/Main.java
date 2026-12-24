package Assignment_3;

import java.io.FileNotFoundException;

public class Main {
    public static void main(String[] args) {
        // Creating and calling the files
        String mapFile = args.length > 0 ? args[0] : "map.txt";
        String peopleFile = args.length > 1 ? args[1] : "people.txt";
        String eventsFile = args.length > 2 ? args[2] : "events.txt";

        // Creating the game and loading files in
        Simulation game = new Simulation();
        try {
            game.loadMap(mapFile);
            game.loadPeople(peopleFile);
            game.loadEvents(eventsFile);
        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + e.getMessage());
            return;
        }
        game.run();
    }
}

