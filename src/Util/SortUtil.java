package Util;

import java.util.Comparator;
import java.util.List;

public class SortUtil {

    private SortUtil() {
    }

    public static <T> List<T> sorted(List<T> items, Comparator<T> cmp) {
        for (int i = 1; i < items.size(); i++) {
            T key = items.get(i);
            int j = i - 1;
            while (j >= 0 && cmp.compare(items.get(j), key) > 0){
                items.set(j + 1 , items.get(j));
                j--;
            }

items.set(j+1, key);

        } return items;
    }
}
