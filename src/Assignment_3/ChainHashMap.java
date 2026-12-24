package Assignment_3;
public class ChainHashMap<K,V> {
    private class HashNode {
        public K key;
        public V value;
        public HashNode next;
        
        HashNode(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }
    
    // Attributes
    private HashNode[] table = (HashNode[]) new ChainHashMap.HashNode[8];
    private int size;
    
    // Method to put a key into the table
    public void put(K key, V value) {
        if(key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }
        
        int index = index(key);
        HashNode current = table[index];
        
        while(current != null) {
            if(current.key.equals(key)) {
                current.value = value;
                return;
            }
            current=current.next;
        }
        
        if ((double) size / table.length >= 0.75) {
            rehash();
        }
        append(new HashNode(key, value));
        size++;
    }
    
    // Getting the key
    public V get(K key) {
        if (key == null) {
            return null;
        }

        int index = index(key);
        HashNode current = table[index];

        while (current != null) {
            if (current.key.equals(key)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }
    
    public boolean containsKey(K key) {
        if (key == null) {
            return false;
        }

        int index = index(key);
        HashNode current = table[index];

        while (current != null) {
            if (current.key.equals(key)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }
    
    // Removing the key
    public V remove(K key) {
        if (key == null) {
            return null;
        }

        int index = index(key);
        HashNode current = table[index];
        HashNode prev = null;

        while (current != null) {
            if (current.key.equals(key)) {
                if (prev == null) {
                    table[index] = current.next;
                } else {
                    prev.next = current.next;
                }
                size--;
                return current.value;
            }
            prev = current;
            current = current.next;
        }
        return null;
    }
    
    // Returning the size
    public int size() {
        return size;
    }
    
    
    // Appending the node 
    private void append(HashNode node) {         
        int i = index(node.key);
        node.next = null;
        if (table[i] == null) { table[i] = node; return; }
        HashNode last = table[i];
        while (last.next != null) last = last.next;
        last.next = node;
    }
    
    // Rehash the table
    private void rehash() {
        HashNode[] oldTable = table;
        table = (HashNode[]) new ChainHashMap.HashNode[oldTable.length * 2];

        for (HashNode current : oldTable) {
            while (current != null) {
                HashNode next = current.next;
                append(current);
                current = next;
            }
        }
    }

    // Return the key
    private int index(K key) {
        return Math.floorMod(key.hashCode(), table.length);
    }

}
