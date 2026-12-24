# Zombie Outbreak UAE

**An event-driven zombie outbreak simulation set in Abu Dhabi, built on hand-written trees, hash maps and graph algorithms.**

<img width="1858" height="1018" alt="image" src="https://github.com/user-attachments/assets/e93dfc70-08e2-4d82-8553-f945633dfa1c" />


## Overview

An outbreak simulation is a natural fit for data structures. The map is a weighted graph, the timeline is a constantly changing queue of events, and survivors need to be looked up instantly by ID. For this data structures assignment, I built a simulation in which an infection spreads along real Abu Dhabi roads (Corniche, Al Reem Island, Saadiyat, Yas Island, Khalifa City, Mussafah and more) while survivors are evacuated to the nearest shelter with free space. Every structure is implemented from scratch: the only classes used from `java.util` are `ArrayList`, `Scanner` and `Comparator`.

## Highlights

* Map, survivors and events all loaded from pipe-separated config files, so new scenarios can be created without changing any code.
* Dijkstra's algorithm sends each survivor to the nearest shelter with space. It avoids infected districts and blocked roads, and passes through full shelters.
* An event timeline stored in a binary search tree ordered by time and sequence number. Running an event can create new ones, such as an infection spreading to a neighbouring district or a survivor arriving at a shelter.
* Infection spread along every open road, taking twice the road's travel time. Survivors still waiting in an infected district are lost.
* `FORECAST` uses a BST range query to warn which districts will be infected in the next few minutes, and `BLOCKADE` closes a road to both traffic and the infection.
* Three extra algorithms: a trie for prefix search on location names (`FIND`), Tarjan's algorithm to find groups of locations that can all reach each other over one-way radio links (`RADIO_GROUPS`), and an interval tree to find which survivors are on the road during a time window (`ON_ROAD`).
* Structured, deterministic event log (`OUTBREAK`, `INFECT`, `EVACUATE`, `PATH`, `ARRIVE`, `LOST`, `WARN`, …) ending with a summary and rankings of shelters by occupancy and districts by infection time.

## My Role

I built the whole project on my own:

* `Graph`, `Location`, `Road` and `Route`, including Dijkstra's algorithm for both nearest-shelter and shortest-route searches
* `EventTree` (BST with `insert`, `removeMin` and `range`) and `Event`, ordered by time and then sequence number
* `ChainHashMap`, a generic hash map with separate chaining and rehashing at a 0.75 load factor
* `Sorter`, a generic merge sort that takes a `Comparator`
* `Trie`, `RadioSCC` (Tarjan's strongly connected components) and `IntervalTree`
* `Simulation`, the event loop with every command handler, and `Main`

## Skills Demonstrated

* Implementing a BST, a hash map with rehashing, a trie and an interval tree from scratch
* Graph algorithms: Dijkstra's shortest path with custom rules, and Tarjan's strongly connected components
* Using a BST as a priority queue, and range queries that skip whole subtrees
* Augmenting a tree (the interval tree's `maxEnd`) to prune searches
* Deterministic tie-breaking so the simulation always produces the same log
* Parsing config files and validating commands, with `INVALID` and `UNSUPPORTED` lines instead of crashes

## Tech Stack

Java · NetBeans (Ant)

## Getting Started

Prerequisites: a Java Development Kit (JDK)

```
git clone https://github.com/abeer-abushiekah/Zombie-Outbreak-UAE.git
cd Zombie-Outbreak-UAE
javac -d out src/Assignment_3/*.java
java -cp out Assignment_3.Main map.txt people.txt events.txt
```

Pass the map, people and events files in that order. If you pass no arguments, the program uses `map.txt`, `people.txt` and `events.txt` from the working folder. The log is printed to the console; add `> log.txt` to save it.

To create a new scenario, edit the three files. Each line is a pipe-separated (`|`) record:

* `map.txt`: `LOCATION|name|code|DISTRICT or SHELTER|x|y|capacity`, `ROAD|from|to|minutes|vehicles per hour` and `RADIO|from|to`
* `people.txt`: `SURVIVOR|id|name|district|priority|age`
* `events.txt`: `time|COMMAND|arguments`, for example `10|OUTBREAK|Mussafah` or `20|EVACUATE|2015`

The included scenario has 18 Abu Dhabi locations (4 shelters), 26 roads, 22 survivors and 34 events.

## Testing

* Run the included scenario. The output should match `log.txt` line for line.
* Evacuate survivor 2015 from Al Reem Island at minute 20. With Zayed Sports City and Khalifa University full, they should go to Etihad Arena (32 minutes, via Saadiyat and Yas).
* Evacuate a survivor when every shelter is full. The log should show `NO_SHELTER`.
* Block the only road an infection would use. The `INFECT` line for that district should disappear.
* Run `FIND|Al`, `ON_ROAD|20|40` and `RADIO_GROUPS`. They should list the matching locations, the survivors travelling in that window, and 12 radio groups.
* Use an unknown survivor ID, an unknown location or a made-up command. The log should show an `INVALID` or `UNSUPPORTED` line instead of crashing.

## Team

* Abeer Abu Shiekah
