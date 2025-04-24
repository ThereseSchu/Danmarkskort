package com.example.danmarkskort.MapObjects.SpacePartitioning;

import java.util.Arrays;

    class KDTreeNode {
    private static final int K = 2; //2 fordi 2-dimensionel
    float[] point; // Array to store k dimensional point
    KDTreeNode left, right; // Left and right child

    public KDTreeNode(float[] arr)
    {
        // Copy the point array
        this.point = Arrays.copyOf(arr, K);
        // Initialize children
        this.left = this.right = null;
    }
}
