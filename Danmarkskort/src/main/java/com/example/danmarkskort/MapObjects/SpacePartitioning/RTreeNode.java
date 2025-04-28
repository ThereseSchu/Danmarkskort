package com.example.danmarkskort.MapObjects.SpacePartitioning;

import java.util.ArrayList;
import java.util.List;

public class RTreeNode {
    public List<Entry> entries = new ArrayList<>();
    public boolean isLeaf;
    RTreeNode parent;

    public RTreeNode(boolean isLeaf) {
        this.isLeaf = isLeaf;
    }

    public Rectangle getMBR() {
        if (entries.isEmpty()) return null;

        // Start with the MBR of the first entry.
        Rectangle mbr = entries.get(0).mBR;

        // Combine it with each subsequent entry's MBR.
        for (int i = 1; i < entries.size(); i++) {
            mbr = mbr.combine(mbr, entries.get(i).getMBR());
        }

        return mbr;
    }

    public boolean isLeaf() {
        return isLeaf;
    }

    public void setParent(RTreeNode parent) {
        this.parent = parent;
    }

    public RTreeNode getParent() {
        return parent;
    }

    public List<Entry> getEntries() {
        return entries;
    }
}