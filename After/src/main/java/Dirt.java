import processing.core.PImage;

import java.util.List;

public class Dirt extends Entity {
    public static final String DIRT_KEY = "dirt";
    public static final int DIRT_NUM_PROPERTIES = 0;

    public Dirt(String id, Point position, List<PImage> images) {
        super(id, position, images);
    }
}