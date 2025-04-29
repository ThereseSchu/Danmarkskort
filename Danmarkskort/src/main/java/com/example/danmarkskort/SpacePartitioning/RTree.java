package com.example.danmarkskort.SpacePartitioning;

import com.example.danmarkskort.MapObjects.MapObject;
import javafx.scene.canvas.GraphicsContext;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class RTree {
    private RTreeNode root;
    private final int maxEntries = 65;
    private final int minEntries = 25;
    private List<Entry> visibleObjects;

    public RTree() {
        this.root = new RTreeNode(true);
    }

    public void insert(Rectangle rect, MapObject data) {
        Entry newEntry = new Entry(rect, data, true);
        RTreeNode leaf = chooseLeaf(root, newEntry);

        newEntry.setParentNode(leaf); //Har vi brug for dette?
        leaf.getEntries().add(newEntry);

        if (leaf.getEntries().size() > maxEntries) {
            splitNode(leaf);
        }
    }

    private RTreeNode chooseLeaf(RTreeNode root, Entry entry) {
        if (root.isLeaf()) {
            return root;
        }

        RTreeNode best = null;
        float minEnlargement = Float.MAX_VALUE;

        for (Entry e : root.getEntries()) {
            float enlargement = e.getMBR().sizeOfCombined(entry.getMBR());
            if (enlargement < minEnlargement) {
                minEnlargement = enlargement;
                best = (RTreeNode) e.getChildOrData();
            }
        }
        return chooseLeaf(best, entry);
    }

    private void splitNode(RTreeNode node) {
        List<Entry> allEntries = new ArrayList<>(node.getEntries());
        node.getEntries().clear();

        //Finds the two worst entries (the ones with the most waste!)
        Entry worstEntryOne = null, worstEntryTwo = null;
        float maxWaste = -1;

        for (int i = 0; i < allEntries.size(); i++) {
            for (int j = i + 1; j < allEntries.size(); j++) {
                Entry entryOne = allEntries.get(i);
                Entry entryTwo = allEntries.get(j);
                Rectangle combined = entryOne.getMBR().combine(entryOne.getMBR(), entryTwo.getMBR());
                float waste = combined.calcArea() - entryOne.getMBR().calcArea() - entryTwo.getMBR().calcArea();

                if (waste > maxWaste) {
                    maxWaste = waste;
                    worstEntryOne = entryOne;
                    worstEntryTwo = entryTwo;
                }
            }
        }


        RTreeNode groupOne = node;  // beholder den gamle node
        groupOne.getEntries().clear(); //Sletter alle entries i den gamle node så den kan bruges igen :D

        RTreeNode groupTwo = new RTreeNode(node.isLeaf());
        groupTwo.setParent(node.getParent());

        groupOne.getEntries().add(worstEntryOne);
        groupTwo.getEntries().add(worstEntryTwo);

        allEntries.remove(worstEntryOne);
        allEntries.remove(worstEntryTwo);

        //Distribute remaining entries
        while (!allEntries.isEmpty()) {
            //Optimering, hvis de resten af entriesene kan fylde den op til min entries gør den det:)
            if (groupOne.getEntries().size() + allEntries.size() == minEntries) {
                groupOne.getEntries().addAll(allEntries);
                break;
            }
            if (groupTwo.getEntries().size() + allEntries.size() == minEntries) {
                groupTwo.getEntries().addAll(allEntries);
                break;
            }

            Entry next = null;
            float maxDiff = -1;
            boolean toGroupOne = false;
            //Ellers kigger vi gennem alle entries
            for (Entry entry : allEntries) {
                Rectangle rectangleOne = combineGroup(groupOne, entry);
                Rectangle rectangleTwo = combineGroup(groupTwo, entry);
                float diff = Math.abs(rectangleOne.calcArea() - rectangleTwo.calcArea());

                if (diff > maxDiff) {
                    maxDiff = diff;
                    next = entry;
                    toGroupOne = rectangleOne.calcArea() < rectangleTwo.calcArea(); //Finder ud af hvor entrien skal være for at få MBR
                }
            }

            if (toGroupOne) {
                groupOne.getEntries().add(next);
            } else {
                groupTwo.getEntries().add(next);
            }
            allEntries.remove(next);
        }

        //Replace node – handle root split
        if (node == root) {
            RTreeNode newRoot = new RTreeNode(false);
            newRoot.getEntries().add(new Entry(groupOne.getMBR(), groupOne, false));
            newRoot.getEntries().add(new Entry(groupTwo.getMBR(), groupTwo, false));
            groupOne.setParent(newRoot);
            groupTwo.setParent(newRoot);
            this.root = newRoot;
        } else {
            RTreeNode parent = node.getParent();

            //fjerner det gamle entry hos forælderen med en iterator så vi ikke får fejl:)
            Iterator<Entry> iterator = parent.getEntries().iterator();
            while (iterator.hasNext()) {
                Entry entry = iterator.next();
                if (entry.getChildOrData() == node) {
                    iterator.remove();
                    break;
                }
            }

            Entry entryOne = new Entry(groupOne.getMBR(), groupOne, node.isLeaf());
            Entry entryTwo = new Entry(groupTwo.getMBR(), groupTwo, node.isLeaf());

            groupOne.setParent(parent);
            groupTwo.setParent(parent);

            parent.getEntries().add(entryOne);
            parent.getEntries().add(entryTwo);

            //Hvis dette forårsager at parents overgår sine entries:
            if (parent.getEntries().size() > maxEntries) {
                splitNode(parent);  // recursively split upwards
            }
        }
    }

    private Rectangle combineGroup(RTreeNode group, Entry e) {
        Rectangle mbr = group.getEntries().getFirst().getMBR();
        for (int i = 1; i < group.getEntries().size(); i++) {
            mbr = mbr.combine(mbr, group.getEntries().get(i).getMBR());
        }
        return mbr.combine(mbr, e.getMBR());
    }

    public List<Entry> search(Rectangle query) {
        List<Entry> results = new ArrayList<>();
        search(root, query, results);
        return results;
    }

    private void search(RTreeNode node, Rectangle query, List<Entry> results) {
        // If it's a leaf node, check all entries
        if (node.isLeaf()) {
            for (Entry entry : node.getEntries()) {
                if (entry.getMBR().isIntersecting(query)) {
                    results.add(entry);  // Add the entry if it intersects with the query rectangle
                }
            }
        } else {
            // If it's not a leaf node, check the children
            for (Entry entry : node.getEntries()) {
                RTreeNode childNode = (RTreeNode) entry.getChildOrData();
                if (childNode.getMBR().isIntersecting(query)) {
                    search(childNode, query, results);  // Recurse into the child node if it intersects
                }
            }
        }
    }

    public Entry findNearestNeighbor(Rectangle query) {
        // We start from the root of the tree
        return findNearestNeighbor(root, query, null, Float.MAX_VALUE);
    }

    // Recursive method to search for the nearest neighbor
    private Entry findNearestNeighbor(RTreeNode node, Rectangle query, Entry bestEntry, float bestDistance) {
        // If the node is a leaf node, check the entries for the nearest neighbor
        if (node.isLeaf()) {
            for (Entry entry : node.getEntries()) {
                float distance = distanceBetweenRectangles(query, entry.getMBR());
                if (distance < bestDistance) {
                    bestDistance = distance;
                    bestEntry = entry;
                }
            }
        } else {
            // If it's not a leaf node, check the children
            for (Entry entry : node.getEntries()) {
                RTreeNode childNode = (RTreeNode) entry.getChildOrData();
                // Calculate the minimum distance from the query rectangle to the node's MBR (bounding box)
                float distance = distanceBetweenRectangles(query, childNode.getMBR());
                if (distance < bestDistance) {
                    bestEntry = findNearestNeighbor(childNode, query, bestEntry, bestDistance);
                }
            }
        }

        return bestEntry;
    }

    // Helper function to calculate the Euclidean distance between the center of two rectangles
    private float distanceBetweenRectangles(Rectangle a, Rectangle b) {
        float aCenterX = (a.getBoundingBox()[0] + a.getBoundingBox()[2]) / 2;
        float aCenterY = (a.getBoundingBox()[1] + a.getBoundingBox()[3]) / 2;
        float bCenterX = (b.getBoundingBox()[0] + b.getBoundingBox()[2]) / 2;
        float bCenterY = (b.getBoundingBox()[1] + b.getBoundingBox()[3]) / 2;

        return (float) Math.sqrt(Math.pow(aCenterX - bCenterX, 2) + Math.pow(aCenterY - bCenterY, 2));
    }

    public void drawInView(GraphicsContext graphicsContext, float[] viewport, int levelOfDetail) {
        visibleObjects = search(new Rectangle(viewport));
        for (Entry entry : visibleObjects) {
            if (entry.isLeafEntry()) {
                //entry.draw(graphicsContext, levelOfDetail);
            }
        }
    }


    /*
    public void drawVisibleTiles(GraphicsContext graphicsContext, float[] viewport, int levelOfDetail) {
        if (levelOfDetail < 1) zoomedOutTile.draw(graphicsContext, levelOfDetail);
        else {
            visibleObjects = search(new Rectangle(viewport));
            for (Entry entry : visibleObjects) {
                entry.draw(graphicsContext, levelOfDetail); //MÅSKE SKAL RTREE KALDE TEGNEMETODERNE
            }
        }
    }

     */
/*
    // Method to print the structure of the RTree
    public static void main(String[] args) {
        // Step 1: Create a new RTree
        RTree rTree = new RTree();

        // Step 2: Insert rectangles into the tree
        System.out.println("Inserting rectangles...");
        rTree.insert(new Rectangle(new float[]{0, 10, 0, 10}), "Rectangle 1");
        rTree.insert(new Rectangle(new float[]{5, 15, 5, 15}), "Rectangle 2");
        rTree.insert(new Rectangle(new float[]{10, 20, 10, 20}), "Rectangle 3");
        rTree.insert(new Rectangle(new float[]{20, 30, 20, 30}), "Rectangle 4");
        rTree.insert(new Rectangle(new float[]{15, 25, 15, 25}), "Rectangle 5");
        rTree.insert(new Rectangle(new float[]{25, 35, 25, 35}), "Rectangle 6");

        // Step 3: Print the structure of the RTree
        printRTreeStructure(rTree);

        // Step 4: Perform a search query (find all rectangles within a given region)
        System.out.println("\nSearch Query: Finding rectangles within region (5, 5, 25, 25)...");
        Rectangle querySearch = new Rectangle(new float[]{5, 25, 5, 25}); // Search region
        List<Entry> searchResults = rTree.search(querySearch);
        System.out.println("Found rectangles in search query:");
        for (Entry entry : searchResults) {
            System.out.println("  " + entry.nodeOrData + " with MBR: " + entry.getMBR());
        }

        // Step 5: Perform a nearest neighbor search
        System.out.println("\nNearest Neighbor Search: Finding nearest rectangle to (12, 12)...");
        Rectangle queryNN = new Rectangle(new float[]{12, 12, 12, 12}); // Point near Rectangle 2
        Entry nearestEntry = rTree.findNearestNeighbor(queryNN);
        System.out.println("Nearest neighbor: " + nearestEntry.nodeOrData);

        // Step 6: Insert more rectangles to trigger node splits
        System.out.println("\nInserting more rectangles to trigger node splits...");
        rTree.insert(new Rectangle(new float[]{30, 40, 30, 40}), "Rectangle 7");
        rTree.insert(new Rectangle(new float[]{40, 50, 40, 50}), "Rectangle 8");
        rTree.insert(new Rectangle(new float[]{50, 60, 50, 60}), "Rectangle 9");

        // Step 7: Print the updated structure of the RTree
        printRTreeStructure(rTree);
    }

    // Method to print the structure of the RTree (root and child nodes)
    public static void printRTreeStructure(RTree rTree) {
        System.out.println("\nPrinting RTree structure:");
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

 */
    public RTreeNode getRoot() {
        return this.root;
    }

}
