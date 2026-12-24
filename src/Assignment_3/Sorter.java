package Assignment_3;
import java.util.ArrayList;
import java.util.Comparator;

public class Sorter {
    // Recursion method to sort and array
    public static <T> void sort(ArrayList<T> list, Comparator<T> cmp) {
        int length = list.size();
        if (length <= 1) {
            return;
        }

        int midIndex = length / 2;
        ArrayList<T> left = new ArrayList<>(list.subList(0, midIndex));
        ArrayList<T> right = new ArrayList<>(list.subList(midIndex, length));

        sort(left, cmp);
        sort(right, cmp);
        merge(list, left, right, cmp);
    }
    
    // Private method to combine the arrays to one again
    private static <T> void merge(ArrayList<T> list, ArrayList<T> left, ArrayList<T> right, Comparator<T> cmp) {
        int l = 0;
        int r = 0;
        int m = 0;
        
        while (l < left.size() && r < right.size()) {
            if (cmp.compare(left.get(l), right.get(r)) <= 0) {
                list.set(m++, left.get(l++));
            } else {
                list.set(m++, right.get(r++));
            }
        }
        
        while (l < left.size()) {
            list.set(m++, left.get(l++));
        }

        while (r < right.size()) {
            list.set(m++, right.get(r++));
        }
    }
}