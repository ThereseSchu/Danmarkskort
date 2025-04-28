package com.example.danmarkskort.MapObjects.SpacePartitioning;

public class Entry {
    public Rectangle mBR;
    public Object nodeOrData;
    public boolean isLeafEntry;

    public Entry(Rectangle mBR, Object nodeOrData, boolean isLeafEntry) {
        this.mBR = mBR;
        this.nodeOrData = nodeOrData;
        this.isLeafEntry = isLeafEntry;
    }

    public boolean isLeafEntry() {
        return isLeafEntry;
    }

    public Rectangle getMBR() {
        return mBR;
    }

    public void setParentNode(RTreeNode parentNode) {
        this.nodeOrData = parentNode;  // Assign the parent node to the entry's nodeOrData field
    }
}