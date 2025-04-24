package com.example.danmarkskort.MapObjects.SpacePartitioning;
import java.util.Arrays;

    public class KDTree {

        // Antallet af dimensionen
        private static final int K = 2;

        private KDTreeNode root; // Root of the K-D Tree

        public KDTree() {
            root = null; // Initialize the root
        }

        /** Recursive method to insert a new point in the subtree rooted with the given node
         * @param root
         * @param point
         * @param depth
         * @return
         */
        private KDTreeNode insert(KDTreeNode root, float[] point, int depth) {
            if (root == null) { // Base case: If the tree is empty, return a new node
                return new KDTreeNode(point);
            }

            // Calculate current dimension (currentDimension) of comparison
            int currentDimension = depth % K;

            // Compare the new point with the root on current dimension and decide the leftChild or rightChild subtree
            if (point[currentDimension] < root.point[currentDimension]) {
                root.leftChild
                        = insert(root.leftChild, point, depth + 1);
            }
            else {
                root.rightChild
                        = insert(root.rightChild, point, depth + 1);
            }

            return root;
        }

        /** Method to insert a new point in the K-D Tree
         * @param point
         */
        public void insert(float[] point) {
            root = insert(root, point, 0);
        }

        /** Recursive method to search a point in the subtree rooted with the given node
         * @param current
         * @param point
         * @param depth
         * @return
         */
        private boolean search(KDTreeNode current, float[] point, int depth)
        {
            // Base case: The tree is empty HER SKAL DER LAVES MAGI FOR NEAREST NEIGHBOUR
            if (current == null) {
                return false;
            }
            if (Arrays.equals(current.point, point)) { //the point is present at current
                return true;
            }

            // Calculate current dimension (currentDimension)
            int currentDimension = depth % K;

            // Compare the point with the current on current dimension and decide the leftChild or rightChild subtree
            if (point[currentDimension] < current.point[currentDimension]) {
                if (current.leftChild == null) {//HVIS PUNKTET IKKE EKSISTER PRINT NÆRMESTE NABO!
                    System.out.println("Nearest neighbour: " + Arrays.toString(current.point));
                }
                return search(current.leftChild, point, depth + 1);
            } else {
                if (current.rightChild == null) {//HVIS PUNKTET IKKE EKSISTER PRINT NÆRMESTE NABO!
                    System.out.println("Nearest neightbour: " + Arrays.toString(current.point));
                }
                return search(current.rightChild, point, depth + 1);
            }
        }

        /** Method to search a point in the K-D Tree
         * @param point
         * @return
         */
        public boolean search(float[] point) {
            return search(root, point, 0);
        }

        /** Recursive method for range search in the subtree rooted with the given node
         * @param root
         * @param lower
         * @param upper
         * @param depth
         */
        private void rangeSearch(KDTreeNode root, float[] lower, float[] upper, int depth) {
            if (root == null) {
                return;
            }

            // Check if the point of root is in range i samtlige dimensioner
            boolean inside = true;
            for (int i = 0; i < K; i++) {
                if (root.point[i] < lower[i] || root.point[i] > upper[i]) {
                    inside = false;
                    break;
                }
            }

            // If the point is in range, print it
            if (inside) {
                System.out.println(Arrays.toString(root.point));
            }

            // Calculate current dimension (cd)
            int cd = depth % K;

            // Check subtrees if they can have points within the range
            if (lower[cd] <= root.point[cd]) {
                rangeSearch(root.leftChild, lower, upper,
                        depth + 1);
            }
            if (upper[cd] >= root.point[cd]) {
                rangeSearch(root.rightChild, lower, upper,
                        depth + 1);
            }
        }

        /** Method for range search
         * @param lower
         * @param upper
         */
        public void rangeSearch(float[] lower, float[] upper) {
            rangeSearch(root, lower, upper, 0);
        }


        public static void main(String[] args)
        {
            KDTree tree = new KDTree();

            float[][] points
                    = { { 3, 6 }, { 17, 15 }, { 13, 15 }, { 6, 12 },
                    { 9, 1 }, { 2, 7 },   { 10, 19 } };

            // Insert points into the K-D Tree
            for (float[] point : points) {
                tree.insert(point);
            }

            // Search for specific points in the K-D Tree
            System.out.println(tree.search(new float[] { 10, 19 })); // true
            System.out.println(tree.search(new float[] { 12, 19 })); // false

            // Range search for points within the specified range
            float[] lower = { 0, 0 };
            float[] upper = { 10, 10 };

            // Print points within range
            tree.rangeSearch(lower, upper);
        }


    }

