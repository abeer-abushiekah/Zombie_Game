package Assignment_3;
import java.util.ArrayList;

public class IntervalTree {
    
    // Private class for the interval tree nodes
    private class IntervalNode {
        int start;
        int end;
        int maxEnd;
        Survivor survivor;
        IntervalNode left;
        IntervalNode right;
        
        IntervalNode(int start, int end, Survivor s) {
            this.start = start; this.end = end; this.survivor = s; this.maxEnd = end;
        }
    }
    
    // Attributes
    private IntervalNode root;
    
    
    // Insert method
    public void insert(int start, int end, Survivor s) {
        if(root == null) {
            root = new IntervalNode(start, end, s);
        }
        else {
            IntervalNode parent = null;
            IntervalNode current = root;
            boolean wentLeft = false;

            while (current != null) {
                current.maxEnd = Math.max(current.maxEnd, end);  

                parent = current;
                if (start < current.start || (start == current.start && s.getID() < current.survivor.getID())) {
                    wentLeft = true;
                    current = current.left;
                } else {
                    wentLeft = false;
                    current = current.right;
                }
            }

            if (wentLeft) 
                parent.left = new IntervalNode(start, end, s);
            else          
                parent.right = new IntervalNode(start, end, s);  
        }          
    }
    
    // Finding the max
    private int maxEnd(IntervalNode node) {
        if(node == null) return -1;
        return node.maxEnd;
    }
    
    // Return survivors on the road
    public ArrayList<Survivor> query(int from, int to) {
        ArrayList<Survivor> out = new ArrayList<>();
        query(root, from, to, out);
        return out;
    }
    
    // Recursion of the query method
    private void query(IntervalNode node, int from, int to, ArrayList<Survivor> out) {
        if (node == null) return;
        if (maxEnd(node.left) >= from)
            query(node.left, from, to, out);
        if (node.start <= to && node.end >= from)
            out.add(node.survivor);
        if (node.start <= to)
            query(node.right, from, to, out);
    }
}
