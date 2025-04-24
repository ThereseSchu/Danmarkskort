package com.example.danmarkskort.MapObjects.SpacePartitioning;

import java.util.Arrays;

    class KDTreeNode {
    private static final int K = 2; //2 fordi 2-dimensionel
    protected float[] point; // Array to store k dimensional point
    protected KDTreeNode leftChild, rightChild; // Left and rightChild child

    public KDTreeNode(float[] arr) {
        // Copy the point array
        this.point = Arrays.copyOf(arr, K);
        // Initialize children
        this.leftChild = this.rightChild = null;
    }
}
