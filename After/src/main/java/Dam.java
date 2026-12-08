import processing.core.PImage;

import java.util.List;

public class Dam extends Entity {
    public static final String DAM_KEY = "dam";
    public static final int DAM_NUM_PROPERTIES = 0;

    public Dam(String id, Point position, List<PImage> images) {
        super(id, position, images);
    }
}