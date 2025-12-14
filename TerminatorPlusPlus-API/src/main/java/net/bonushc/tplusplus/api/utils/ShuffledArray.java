package net.bonushc.tplusplus.api.utils;

import java.util.Random;

public class ShuffledArray<T> {
    // I could easily convert this to a ShuffledList, whose elements are modifyable,
    // but I really just don't need that functionality

    /** actual array elements */
    private T[] arr1;
    /** index array that's actually shuffled */
    private int[] arr2;
    private int counter;
    private Random rand;

    @SuppressWarnings("null") // lol!
    public ShuffledArray(T[] base) {
        // Shallow copy array
        if (base == null || base.length < 1)
            System.out.println("it'll be throwing an exception pretty soon. base array has to be non-null and be of length > 0");
        this.arr1 = base;
        this.arr2 = new int[base.length];
        for (int i = 0; i < base.length; i++)
            this.arr2[i] = i;
        // Initialize the randomizer...
        this.rand = new Random();
        // but don't actually randomize it until it's required to
        this.counter = Integer.MAX_VALUE;
    }
    
    public int length() { return arr1.length; }

    // This is worst-case O(n), but amortized it's O(1)
    public T getNext() {
        if (counter >= arr2.length)
            this.Shuffle(counter - 1);
        return arr1[arr2[counter++]];
    }
    
    /** this also resets the counter variable */
    private void Shuffle(int lastUsedIndex) {
        int lastUsedOGIndex = lastUsedIndex < 0 || lastUsedIndex >= arr2.length ? -1 : arr2[lastUsedIndex];
        int temp;
        int j;
        // Shuffle all elements
        // (how is there not a more elegant way to do this?)
        for (int i = 0; i < arr2.length; ++i) {
            j = rand.nextInt(0, arr2.length);
            temp = arr2[j];
            arr2[j] = arr2[i];
            arr2[i] = temp;
        }
        // Shuffle first up element to somewhere else if it was just pulled
        if (arr2[0] == lastUsedOGIndex && arr2.length > 1) {
            j = rand.nextInt(1, arr2.length);
            temp = arr2[j];
            arr2[j] = arr2[0];
            arr2[0] = temp;
        }
        // Queue up the first one
        this.counter = 0;

        // // print the values for debugging!
        // StringBuilder sb = new StringBuilder("shuffled indicies: ");
        // for (int i = 0; i < arr2.length; ++i) {
        //     sb.append(arr2[i]);
        //     if (i != arr2.length - 1)
        //         sb.append(", ");
        // }
        // System.out.println(sb.toString());
    }
}
