package com.example.danmarkskort.SpacePartitioning;

import com.example.danmarkskort.MapObjects.*;
import javafx.scene.canvas.GraphicsContext;

import java.util.HashSet;
import java.util.Set;

public class Entry {
    public Rectangle mBR;
    private MapObject nodeOrData;
    public boolean isLeafEntry;
    private RTreeNode parent;

    public Entry(Rectangle mBR, MapObject nodeOrData, boolean isLeafEntry) {
        this.mBR = mBR;
        this.nodeOrData = nodeOrData; //Node er child???
        this.isLeafEntry = isLeafEntry;
    /*
        Set<MapObject> predefinedRelations, motorway, trunk, primary, secondary, tertiary, unclassified, residential, defaultRoad, buildings, area, coastline;
        Set<Node> nodes;
        Set<Road> roads;
        Set<POI> POIs;

        //region Initialization of MapObject sets
        predefinedRelations = new HashSet<>();
        motorway = new HashSet<>();
        trunk = new HashSet<>();
        primary = new HashSet<>();
        secondary = new HashSet<>();
        tertiary = new HashSet<>();
        unclassified = new HashSet<>();
        residential = new HashSet<>();
        defaultRoad = new HashSet<>();
        buildings = new HashSet<>();
        area = new HashSet<>();
        coastline = new HashSet<>();
        nodes = new HashSet<>();
        POIs = new HashSet<>();
        roads = new HashSet<>();
        //endregion

     */
    }
/*
    public void draw(GraphicsContext graphicsContext, int levelOfDetail) {
        //Tegner tilet
        //graphicsContext.setStroke(Color.DARKORANGE);
        //graphicsContext.strokeRect(bounds[0],bounds[1], tileSize, tileSize);

        //HUSK: Altid tegn farve/baggrund før du tegner road på hvert level
        drawMotorway(graphicsContext);
        drawTrunk(graphicsContext);
        drawCoastline(graphicsContext);
        if (levelOfDetail > 0) {
            drawPrimary(graphicsContext);
            if (levelOfDetail > 1) {
                drawSecondary(graphicsContext);
                if (levelOfDetail > 2) {
                    drawTertiary(graphicsContext);
                    drawUnclassified(graphicsContext);
                    drawResidential(graphicsContext);
                    drawDefaultRoad(graphicsContext);
                    if (levelOfDetail > 3) {
                        drawArea(graphicsContext);
                        drawBuildings(graphicsContext);
                        drawPOIs(graphicsContext);
                        draw(graphicsContext, levelOfDetail - 1);
                    }
                }
            }
        }
    }

    //region Private draw-methods
    ///All big Motorways
    private void drawMotorway(GraphicsContext graphicsContext) {
        for (MapObject mapObject : motorway) {
            mapObject.draw(graphicsContext);
        }
    }
    ///All important roads that aren't motorways
    private void drawTrunk(GraphicsContext graphicsContext) {
        for (MapObject mapObject : trunk) {
            mapObject.draw(graphicsContext);
        }
    }
    ///All next important roads (Big town to big town)
    private void drawPrimary(GraphicsContext graphicsContext) {
        for (MapObject mapObject : primary) {
            mapObject.draw(graphicsContext);
        }
    }
    ///All next most important roads (town to town)
    private void drawSecondary(GraphicsContext graphicsContext) {
        for (MapObject mapObject : secondary) {
            mapObject.draw(graphicsContext);
        }
    }
    ///All next most important roads
    private void drawTertiary(GraphicsContext graphicsContext) {
        for (MapObject mapObject : tertiary) {
            mapObject.draw(graphicsContext);
        }
    }
    ///Least most important roads
    private void drawUnclassified(GraphicsContext graphicsContext) {
        for (MapObject mapObject : unclassified) {
            mapObject.draw(graphicsContext);
        }
    }
    ///Roads which serve acces to housing
    private void drawResidential(GraphicsContext graphicsContext) {
        for (MapObject mapObject : residential) {
            mapObject.draw(graphicsContext);
        }
    }

    ///Roads without a type
    private void drawDefaultRoad(GraphicsContext graphicsContext) {
        for (MapObject mapObject : defaultRoad) {
            mapObject.draw(graphicsContext);
        }
    }

    ///Buildings
    private void drawBuildings(GraphicsContext graphicsContext) {
        for (MapObject mapObject : buildings) {
            mapObject.draw(graphicsContext);
        }
    }

    ///Area colors
    private void drawArea(GraphicsContext graphicsContext) {
        for (MapObject mapObject : area) {
            mapObject.draw(graphicsContext);
        }
    }

    ///Area colors
    private void drawCoastline(GraphicsContext graphicsContext) {
        for (MapObject mapObject : coastline) {
            mapObject.draw(graphicsContext);
        }
    }

    private void drawNodes(GraphicsContext graphicsContext) {
        for (MapObject mapObject : nodes) {
            mapObject.draw(graphicsContext);
        }
    }

    private void drawPOIs(GraphicsContext graphicsContext) {
        for (com.example.danmarkskort.MapObjects.POI POI : POIs) {
            POI.draw(graphicsContext);
        }
    }

    public void initializeDrawMethods() {
        for (MapObject mapObject : rTree.search(this.getMBR())) {
            if (mapObject instanceof Road road) {
                String roadType = road.getType();
                roads.add(road);
                switch (roadType) {
                    case "motorway" -> motorway.add(mapObject);
                    case "trunk" -> trunk.add(mapObject);
                    case "primary" -> primary.add(mapObject);
                    case "secondary" -> secondary.add(mapObject);
                    case "tertiary" -> tertiary.add(mapObject);
                    case "unclassified" -> unclassified.add(mapObject);
                    case "residential" -> residential.add(mapObject);
                    case "coastline" -> coastline.add(mapObject);
                    default -> defaultRoad.add(mapObject);
                }
            } else if (mapObject instanceof Polygon polygon) {
                String polygonType = polygon.getType();
                switch (polygonType) {
                    case "building" -> buildings.add(mapObject);
                    default -> area.add(mapObject);
                }
            } else if (mapObject instanceof Node node) {
                nodes.add(node);
            }
        }
    }
    */
    //endregion



    public boolean isLeafEntry() {
        return isLeafEntry;
    }

    public Rectangle getMBR() {
        return mBR;
    }

    public MapObject getNodeOrData() {
        return nodeOrData;
    }

    public void setParentNode(RTreeNode parentNode) {
        this.parent = parentNode;
    }
}