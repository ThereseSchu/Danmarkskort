package com.example.danmarkskort.MapObjects.SpacePartitioning;

import java.util.Arrays;

    class KDTreeNode {
    int[] point; // Array to store k dimensional point
    KDTreeNode left, right; // Left and right child

    public KDTreeNode(int[] arr)
    {
        // Copy the point array
        this.point = Arrays.copyOf(arr, 2); //2 fordi 2-dimensionel
        // Initialize children
        this.left = this.right = null;
    }
}
