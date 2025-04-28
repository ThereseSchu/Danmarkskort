package com.example.danmarkskort.MapObjects.SpacePartitioning;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class RTree {
    private RTreeNode root;
    private final int maxEntries = 65;
    private final int minEntries = 25;

    public RTree() {
        this.root = new RTreeNode(true);
    }

    public void insert(Rectangle rect, Object data) {
        Entry newEntry = new Entry(rect, data, true);
        RTreeNode leaf = chooseLeaf(root, newEntry);

        newEntry.setParentNode(leaf);  // Optionally track parent node for tracing
        leaf.entries.add(newEntry);

        if (leaf.entries.size() > maxEntries) {
            splitNode(leaf);
        }
    }

    private RTreeNode chooseLeaf(RTreeNode root, Entry entry) {
        if (root.isLeaf()) {
            return root;
        }

        RTreeNode best = null;
        float minEnlargement = Float.MAX_VALUE;

        for (Entry e : root.entries) {
            float enlargement = e.getMBR().sizeOfCombined(entry.getMBR());
            if (enlargement < minEnlargement) {
                minEnlargement = enlargement;
                best = (RTreeNode) e.nodeOrData;
            }
        }
        return chooseLeaf(best, entry);
    }

    private void splitNode(RTreeNode node) {
        List<Entry> allEntries = new ArrayList<>(node.getEntries());
        node.getEntries().clear();

        // 1. Find the two worst entries (seed pair)
        Entry seed1 = null, seed2 = null;
        float maxWaste = -1;

        for (int i = 0; i < allEntries.size(); i++) {
            for (int j = i + 1; j < allEntries.size(); j++) {
                Entry e1 = allEntries.get(i);
                Entry e2 = allEntries.get(j);
                Rectangle combined = e1.getMBR().combine(e1.getMBR(), e2.getMBR());
                float waste = combined.calcArea() - e1.getMBR().calcArea() - e2.getMBR().calcArea();

                if (waste > maxWaste) {
                    maxWaste = waste;
                    seed1 = e1;
                    seed2 = e2;
                }
            }
        }

        // 2. Create new groups
        RTreeNode group1 = new RTreeNode(node.isLeaf());
        group1.setParent(node.getParent());
        RTreeNode group2 = new RTreeNode(node.isLeaf());
        group2.setParent(node.getParent());
        group1.entries.add(seed1);
        group2.entries.add(seed2);

        allEntries.remove(seed1);
        allEntries.remove(seed2);

        // 3. Distribute remaining entries
        while (!allEntries.isEmpty()) {
            if (group1.entries.size() + allEntries.size() == minEntries) {
                group1.entries.addAll(allEntries);
                break;
            }
            if (group2.entries.size() + allEntries.size() == minEntries) {
                group2.entries.addAll(allEntries);
                break;
            }

            Entry next = null;
            float maxDiff = -1;
            boolean toGroup1 = false;

            for (Entry e : allEntries) {
                Rectangle r1 = combineGroup(group1, e);
                Rectangle r2 = combineGroup(group2, e);
                float diff = Math.abs(r1.calcArea() - r2.calcArea());

                if (diff > maxDiff) {
                    maxDiff = diff;
                    next = e;
                    toGroup1 = r1.calcArea() < r2.calcArea();
                }
            }

            if (toGroup1) {
                group1.entries.add(next);
            } else {
                group2.entries.add(next);
            }
            allEntries.remove(next);
        }

        // 4. Replace node – handle root split
        if (node == root) {
            RTreeNode newRoot = new RTreeNode(false);
            newRoot.entries.add(new Entry(group1.getMBR(), group1, false));
            newRoot.entries.add(new Entry(group2.getMBR(), group2, false));
            group1.setParent(newRoot);
            group2.setParent(newRoot);
            this.root = newRoot;
        } else {
            RTreeNode parent = node.getParent();

            // Safely remove the old entry from the parent
            Iterator<Entry> iterator = parent.entries.iterator();
            while (iterator.hasNext()) {
                Entry e = iterator.next();
                if (e.nodeOrData == node) {
                    iterator.remove();
                    break;
                }
            }

            Entry entry1 = new Entry(group1.getMBR(), group1, node.isLeaf());
            Entry entry2 = new Entry(group2.getMBR(), group2, node.isLeaf());

            group1.setParent(parent);
            group2.setParent(parent);

            parent.entries.add(entry1);
            parent.entries.add(entry2);

            if (parent.entries.size() > maxEntries) {
                splitNode(parent);  // recursively split upwards
            }
        }
    }

    private Rectangle combineGroup(RTreeNode group, Entry e) {
        Rectangle mbr = group.entries.get(0).getMBR();
        for (int i = 1; i < group.entries.size(); i++) {
            mbr = mbr.combine(mbr, group.entries.get(i).getMBR());
        }
        return mbr.combine(mbr, e.getMBR());
    }


    public static void main(String[] args) {
        // Create a new RTree
        RTree rTree = new RTree();

        // Test 1: Insert some rectangles into the R-tree
        System.out.println("Inserting rectangles into the RTree...");

        rTree.insert(new Rectangle(0, 10, 0, 10), "Rectangle 1");
        rTree.insert(new Rectangle(5, 15, 5, 15), "Rectangle 2");
        rTree.insert(new Rectangle(10, 20, 10, 20), "Rectangle 3");
        rTree.insert(new Rectangle(20, 30, 20, 30), "Rectangle 4");
        rTree.insert(new Rectangle(15, 25, 15, 25), "Rectangle 5");

        // Test 2: Print the structure of the tree (root and child nodes)
        printRTree(rTree);
    }

    // Method to print the structure of the RTree
    public static void printRTree(RTree rTree) {
        System.out.println("Printing RTree structure:");
        RTreeNode root = rTree.root;

        // Print the MBR of the root node
        System.out.println("Root MBR: " + (root.getMBR() != null ? root.getMBR() : "null"));

        // Print the MBRs of child nodes (entries)
        System.out.println("Entries in the root node:");
        for (Entry entry : root.getEntries()) {
            if (entry.nodeOrData instanceof RTreeNode) {
                RTreeNode childNode = (RTreeNode) entry.nodeOrData;
                System.out.println("  Child Node MBR: " + (childNode.getMBR() != null ? childNode.getMBR() : "null"));
                System.out.println("  Number of entries in child node: " + childNode.getEntries().size());
            } else {
                // If it's not a node, it's data.
                System.out.println("  Data: " + entry.nodeOrData + " with MBR: " + entry.getMBR());
            }
        }
    }
}
