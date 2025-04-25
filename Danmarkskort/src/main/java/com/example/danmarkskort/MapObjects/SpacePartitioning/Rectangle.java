package com.example.danmarkskort.MapObjects.SpacePartitioning;

public class Rectangle {
    public float minX, maxX, minY, maxY;

    Rectangle(float minX, float maxX, float minY, float maxY) {
        this.minX = minX;
        this.maxX = maxX;
        this.minY = minY;
        this.maxY = maxY;
    }

    public float calcArea() {
        return (maxX - minX) * (maxY - minY);
    }

    public Rectangle combine(Rectangle a, Rectangle b) {
        return new Rectangle(Math.min(a.minX, b.minX), Math.max(a.maxX, b.maxX), Math.min(a.minY, b.minY), Math.max(a.maxY, b.maxY)
        );
    }

    public float sizeOfCombined(Rectangle other) {
        Rectangle combined = combine(other, this);
        return combined.calcArea() - this.calcArea();
    }

    public boolean isIntersecting(Rectangle other) {
        return !(this.maxX < other.minX || this.minX > other.maxX ||
                this.maxY < other.minY || this.minY > other.maxY);
    }


}
