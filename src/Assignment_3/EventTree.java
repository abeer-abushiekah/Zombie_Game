package Assignment_3;
import java.util.ArrayList;

public class EventTree {
    
    // Creating a private class for Node
    private class EventNode {
        public Event data;
        public EventNode left;
        public EventNode right;
        
        EventNode(Event data) {
            this.data = data;
        }
    }

    // Attributes
    private EventNode root;
    private int size;
    
    // Insert method
    public void insert(Event e) {
        if (e == null) {
            throw new NullPointerException("Cannot insert an empty event");
        }
        else if(root == null)
            root = new EventNode(e);
        else {
            EventNode parent = null;
            EventNode current = root;
            while(current != null) {
                if(e.compareTo(current.data) < 0) {
                    parent = current;
                    current = current.left;
                }
                else if (e.compareTo(current.data) > 0) {
                    parent = current;
                    current = current.right;
                }
                else {
                    throw new IllegalStateException("Duplicate event key: time/seq not set"); 
                }
            }
            if(e.compareTo(parent.data) < 0) {
                parent.left = new EventNode(e);
            }
            else {
                parent.right = new EventNode(e);
            }
        }          
        size++;        
    }
    
    // Remove minumum 
    public Event removeMin() {
        if(root == null) { //Handling empty trees
            throw new NullPointerException("Tree is Empty!");
        }
        else {
            EventNode parent = null;
            EventNode current = root;
            while(current.left != null) {
                parent = current;
                current = current.left;
            }
            Event removed = current.data;
            if(parent == null) { // Handling if the root is the minimum
                root=root.right;
            }
            else { //Keep the right subtree of the minimum (if any)
                parent.left = current.right;
            }
            size--;
            return removed;  
        }
    }
    
    // Return true/false if tree is empty/not empty
    public boolean isEmpty() {
        return size==0;
    }
    
    // Return tree size
    public int size() {
        return size;
    }
    
    // Return tree height
    public int height() {
        return height(root);
    }
    
    // Private recursive method for height
    private int height(EventNode node) {
        if(node==null)
            return -1;
        return 1 + Math.max(height(node.left), height(node.right));
    }
    
    public ArrayList<Event> range(int from, int to) {
        ArrayList<Event> out = new ArrayList<>();
        range(root, from, to, out);
        return out;
    }
    
    // Return list of events from a specific range
    private void range(EventNode node, int from, int to, ArrayList<Event> out) {
        if (node == null) return;
        if (node.data.getTime() > from)
            range(node.left, from, to, out);
        if (node.data.getTime() >= from && node.data.getTime() <= to)
            out.add(node.data);
        if (node.data.getTime() < to)
            range(node.right, from, to, out);
    }
    
}
