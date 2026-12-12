package com.codearena.util;

/**
 * 1D Array searching, sorting, and pass-by-value utilities (Chapters 5, 6, 7).
 */
public final class ArrayAlgorithms {

    private ArrayAlgorithms() {
    }

    /**
     * Linear search over a 1D array of integer IDs. Returns index or -1.
     */
    public static int linearSearch(int[] values, int target) {
        if (values == null) {
            return -1;
        }
        for (int i = 0; i < values.length; i++) {
            if (values[i] == target) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Binary search over a sorted ascending 1D array of integer IDs. Returns index or -1.
     */
    public static int binarySearch(int[] sortedValues, int target) {
        if (sortedValues == null || sortedValues.length == 0) {
            return -1;
        }
        int low = 0;
        int high = sortedValues.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (sortedValues[mid] == target) {
                return mid;
            } else if (sortedValues[mid] < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }

    /**
     * Selection sort returning a new ascending-sorted copy of a 1D integer array
     * so caller's original array remains unchanged unless replaced.
     */
    public static int[] sortAscending(int[] source) {
        if (source == null) {
            return new int[0];
        }
        int[] copy = copyArray(source);
        for (int i = 0; i < copy.length - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < copy.length; j++) {
                if (copy[j] < copy[minIdx]) {
                    minIdx = j;
                }
            }
            if (minIdx != i) {
                int temp = copy[i];
                copy[i] = copy[minIdx];
                copy[minIdx] = temp;
            }
        }
        return copy;
    }

    /**
     * Descending insertion sort for leaderboard score arrays.
     */
    public static int[] sortDescending(int[] source) {
        if (source == null) {
            return new int[0];
        }
        int[] copy = copyArray(source);
        for (int i = 1; i < copy.length; i++) {
            int current = copy[i];
            int k = i - 1;
            while (k >= 0 && copy[k] < current) {
                copy[k + 1] = copy[k];
                k--;
            }
            copy[k + 1] = current;
        }
        return copy;
    }

    public static int[] copyArray(int[] source) {
        int[] result = new int[source.length];
        for (int i = 0; i < source.length; i++) {
            result[i] = source[i];
        }
        return result;
    }

    public static int[] appendScore(int[] scores, int newScore) {
        int len = scores == null ? 0 : scores.length;
        int[] updated = new int[len + 1];
        for (int i = 0; i < len; i++) {
            updated[i] = scores[i];
        }
        updated[len] = newScore;
        return updated;
    }

    /**
     * Pass-by-value demonstration: mutating primitive parameter does not affect caller's variable;
     * computed bonus is returned explicitly.
     */
    public static int previewWithBonus(int baseScore, int bonus) {
        baseScore += bonus;
        return baseScore;
    }
}
