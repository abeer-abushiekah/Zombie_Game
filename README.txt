CSC301 - Data Structures and Algorithms
Group Assignment 3: Zombie Outbreak UAE
=======================================

Section:     103
Group:       2
Member(s):   Abeer Abu Shiekah (ID: 1097512)
Instructor:  Dr. Khiati


1. HOW TO RUN
-------------
All source files are in the package Assignment_3.

Compile (from the folder that contains the Assignment_3 folder):
    javac Assignment_3/*.java

Run with three input files (map, people, events), in this order:
    java Assignment_3.Main map.txt people.txt events.txt

If no arguments are given, the program uses map.txt, people.txt and
events.txt from the working folder. In NetBeans, put the three files in
the project's root folder (the one that contains src) and press Run.

The log is printed to standard output. To save it to a file:
    java Assignment_3.Main map.txt people.txt events.txt > log.txt


2. FILES IN THIS ZIP
--------------------
Source code (Assignment_3 package):
    Main.java          Entry point: loads the three files and runs the simulation
    Simulation.java    Event loop, all command handlers, end-of-run summary
    Graph.java         Map as adjacency lists + Dijkstra (nearestShelter, shortestRoute)
    Location.java      A district or shelter
    Road.java          A two-way road (same object stored at both ends)
    Route.java         Result of Dijkstra: destination, minutes, path
    Survivor.java      A survivor and their status
    Event.java         A timed event, ordered by (time, seq)
    EventTree.java     BST of events: insert, removeMin, range
    ChainHashMap.java  Hash map with separate chaining and rehashing
    Sorter.java        Merge sort with a Comparator
    Trie.java          E3  - prefix search on location names
    RadioSCC.java      M4  - strongly connected components (Tarjan)
    IntervalTree.java  H5  - survivors on the road during a time window

Our input files and output:
    map.txt            18 UAE locations (4 shelters), 26 roads, 11 radio links
    people.txt         22 survivors
    events.txt         34 events covering every command and error case
    log.txt            Output of our program on the three files above

Documents:
    README.txt         This file
    Design.pdf         UML, data structure choices, Dijkstra trace, algorithms,
                       testing, AI log and reflection


3. ASSIGNED ALGORITHMS (Section 103, Group 2)
---------------------------------------------
E3  Trie
    Stores every location name, one character per edge. Finds all
    locations whose name starts with a prefix by walking down the prefix
    and collecting everything below it. Results come out in alphabetical
    (ASCII) order. Matching is case-sensitive.

M4  Strongly connected components (Tarjan's algorithm)
    Uses the one-way RADIO links from the map file. Finds the groups of
    locations where every location can reach every other one by radio
    (directly or by relaying). One depth-first search, O(V + E).

H5  Interval tree
    Every successful evacuation is stored as an interval
    [departure time, arrival time]. Finds the survivors who are on the
    road at any point during a time window. A survivor overlaps the
    window [from, to] when start <= to and end >= from (edges included).

Bonus algorithms: none.


4. COMMANDS FOR OUR ALGORITHMS
------------------------------
These are added to the events file in the same format as the other
commands: <time>|<COMMAND>|<arguments>

FIND - Trie
    Input:   <time>|FIND|<prefix>
    Output:  FIND|<time>|<prefix>|<number of matches>
             MATCH|<location name>          (one line per match)
    Example: 25|FIND|Al
             FIND|25|Al|2
             MATCH|Al Bateen
             MATCH|Al Reem Island

RADIO_GROUPS - Tarjan's SCC
    Input:   <time>|RADIO_GROUPS
    Output:  RADIO_GROUPS|<time>|<number of groups>
             GROUP|<n>|<name>|<name>|...    (one line per group,
                                             in the order Tarjan finds them)
    Example: 70|RADIO_GROUPS
             RADIO_GROUPS|70|5
             GROUP|1|ADU Campus Shelter
             GROUP|2|Khalifa City|Yas Island|Al Reem Island
             ...

ON_ROAD - Interval tree
    Input:   <time>|ON_ROAD|<from>|<to>
    Output:  ON_ROAD|<time>|<from>|<to>|<number of survivors>
             TRAVELLING|<survivor id>       (one line per survivor,
                                             ordered by departure time)
    Example: 40|ON_ROAD|30|35
             ON_ROAD|40|30|35|1
             TRAVELLING|1002

The map file needs RADIO lines for RADIO_GROUPS to find groups larger
than one location:
    RADIO|<from location>|<to location>     (one-way link)


5. NOTES AND DESIGN CHOICES
---------------------------
- Only ArrayList, Scanner and Comparator are used from java.util. All
  other data structures (BST, hash map, trie, interval tree, merge sort,
  graph) are our own.
- Dijkstra uses a linear scan to find the closest unsettled location
  (PriorityQueue is not allowed), so it runs in O(V^2).
- END prints the time of the last event removed from the tree, including
  an INFECT event that was ignored because its target was already
  infected or its road was blocked.
- The output of our program on the sample files from the specification
  matches the expected log in Section 8 line for line.