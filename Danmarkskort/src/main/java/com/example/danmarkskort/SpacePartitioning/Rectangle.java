package com.example.danmarkskort.SpacePartitioning;

import com.example.danmarkskort.MapObjects.MapObject;
import javafx.scene.canvas.GraphicsContext;

public class Rectangle implements MapObject {
    /**
     * [0] = minX
     * [1] = minY
     * [2] = maxX
     * [3] = maxY
     */
    private final float[] boundingBox;

    public Rectangle(float[] boundingBox) {
        this.boundingBox = new float[4];
        this.boundingBox[0] = boundingBox[0];
        this.boundingBox[1] = boundingBox[1];
        this.boundingBox[2] = boundingBox[2];
        this.boundingBox[3] = boundingBox[3];
    }

    public float calcArea() {
        return (boundingBox[2] - boundingBox[0]) * (boundingBox[3] - boundingBox[1]);
    }

    public Rectangle combine(Rectangle a, Rectangle b) {
        return new Rectangle(new float[]{Math.min(a.getBoundingBox()[0], a.getBoundingBox()[0]), Math.max(a.getBoundingBox()[2], a.getBoundingBox()[2]), Math.min(a.getBoundingBox()[1], a.getBoundingBox()[1]), Math.max(a.getBoundingBox()[3], a.getBoundingBox()[3])});
    }

    public float sizeOfCombined(Rectangle other) {
        Rectangle combined = combine(this, other);
        return combined.calcArea() - this.calcArea();
    }

    public boolean isIntersecting(Rectangle other) {
        return !(this.getBoundingBox()[2] < other.getBoundingBox()[0] || this.getBoundingBox()[0] > other.getBoundingBox()[2] ||
                this.getBoundingBox()[3] < other.getBoundingBox()[1] || this.getBoundingBox()[1] > other.getBoundingBox()[3]);
    }



    @Override
    public void draw(GraphicsContext graphicsContext) {
        //TO BE MADE?
    }

    /** Returns an array of type double, of length 4. This is the bounding box of the mapObject
     * [0] = minX
     * [1] = minY
     * [2] = maxX
     * [3] = maxY
     */
    @Override
    public float[] getBoundingBox() {
        return boundingBox;
    }
}
