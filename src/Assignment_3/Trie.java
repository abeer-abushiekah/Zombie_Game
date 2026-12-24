package Assignment_3;
import java.util.ArrayList;

public class Trie {
    
    // Private class for a node
    private class TrieNode {
        TrieNode[] children = new TrieNode[128];
        Location location;
    }
    
    // Attributes
    private TrieNode root;

    // Constructor
    public Trie() {
        root = new TrieNode();
    }

    // Insert method
    public void insert(String name, Location location) {
        if (name == null) return;
        
        TrieNode curr = root;
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c >= 128) continue;

            if (curr.children[c] == null) {
                curr.children[c] = new TrieNode();
            }
            curr = curr.children[c];
        }
        curr.location = location;
    }

    // Search method
    public ArrayList<Location> search(String prefix) {
        ArrayList<Location> results = new ArrayList<>();
        if (prefix == null) return results;

        TrieNode curr = root;
        for (int i = 0; i < prefix.length(); i++) {
            char c = prefix.charAt(i);
            if (c >= 128 || curr.children[c] == null) {
                return results; 
            }
            curr = curr.children[c];
        }

        collect(curr, results);
        return results;
    }

    // Collect all search results
    private void collect(TrieNode node, ArrayList<Location> out) {
        if (node == null) return;

        if (node.location != null) {
            out.add(node.location);
        }

        for (TrieNode child : node.children) {
            if (child != null) {
                collect(child, out);
            }
        }
    }
}