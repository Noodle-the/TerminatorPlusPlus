package net.nuggetmc.tplus.api.utils;

import java.util.ArrayList;
import java.util.List;

import kotlin.random.Random;

public class WeightedList<T> {
    public static class Pair<T1, T2> {
        public T1 key;
        public T2 value;
        public Pair(T1 key, T2 value) {
            this.key = key;
            this.value = value;
        }
    }
    private List<Pair<T, Integer>> list;
    private int totalWeight;

    public WeightedList() {
        this(10);
    }
    public WeightedList(int capacity) {
        list = new ArrayList<Pair<T, Integer>>(capacity);
        totalWeight = 0;
    }
    public WeightedList(@SuppressWarnings("unchecked") Pair<T, Integer>... contents) {
        list = new ArrayList<Pair<T, Integer>>(contents.length);
        totalWeight = 0;
        // I'm beyond caring about inefficiency
        for (var p : contents)
            this.addValue(p.key, p.value);
    }

    public int size() { return list.size(); }
    public boolean isEmpty() { return list.isEmpty(); }
    public int getTotalWeight() { return totalWeight; }
    public T get(int i) { return list.get(i).key; }
    public int getWeight(int i) { return list.get(i).value; }

    // These operations are O(n). Don't look at me like that.
    public T getRandom() {
        int i = getByCumulativeWeightI((int)(Math.random() * (totalWeight + 1)));
        if (i == -1) return null;
        return list.get(i).key;
    }
    public T getRandom(Random rand) {
        int i = getByCumulativeWeightI(rand.nextInt(totalWeight + 1));
        if (i == -1) return null;
        return list.get(i).key;
    }
    public int getRandomI() {
        return getByCumulativeWeightI((int)(Math.random() * (totalWeight + 1)));
    }
    public int getRandomI(Random rand) {
        return getByCumulativeWeightI(rand.nextInt(totalWeight + 1));
    }
    public int getByCumulativeWeightI(int cweight) {
        if (cweight < 0)
            return -1;
        int weightSum = 0;
        int i;
        for (i = 0; i < list.size(); i++) {
            weightSum += list.get(i).value;
            if (cweight <= weightSum)
                return i;
        }
        return i - 1; // just return the final one if the weight is too big
    }
    // These operations are O(log(n)), yay!
    public boolean removeElement(T ref, int weight) {
        totalWeight -= weight;
        return list.remove(binarySearch(weight, ref)) != null;
    }
    public void changeWeight(T ref, int originalWeight, int newWeight) {
        // Update weight totals
        totalWeight -= originalWeight;
        totalWeight += newWeight;
        // Remove & re-insert element in list
        var pair = list.remove(binarySearch(originalWeight, ref));
        pair.value = newWeight;
        list.add(binarySearch(newWeight), pair);
    }
    public boolean addValue(T value, int weight) {
        if (weight <= 0)
            return false;
        totalWeight += weight;
        list.add(binarySearch(weight), new Pair<T, Integer>(value, weight));
        return true;
    }
    // Returns the leftmost index (or where it should be )
    public int binarySearch(int weight, T val) {
        int i = binarySearch(weight);
        // StringBuilder sb = new StringBuilder();
        // for (int j = 0; j < list.size(); j++)
        //     sb.append("[").append(j).append(",").append(list.get(j).value).append("], ");
        // TerminatorPlusPlus.log(Level.INFO, "-- desired weight: " + weight + ", leftmost index: " + i + ", \nlist: " + sb.toString());
        while (i < list.size() && list.get(i).value.equals(weight)) {
            // TerminatorPlusPlus.log(Level.INFO, "--- list key: " + list.get(i).key.getClass().getName() + ", tested value: " + val.getClass().getName());
            if (list.get(i).key.equals(val))
                return i;
            i++;
        }
        return -1;
    }
    private int binarySearch(int weight) {
        if (list.size() == 0)
            return 0;

        int min = 0, max = list.size(), mid, comp;
        do {
            mid = (min + max) / 2;
            comp = Integer.compare(weight, list.get(mid).value);
            if (comp > 0)
                min = mid + 1;
            else
                max = mid;
        } while (max > min);
        return min;
    }
    public void removeAt(int i) {
        totalWeight -= list.get(i).value;
        list.remove(i);
    }
}
