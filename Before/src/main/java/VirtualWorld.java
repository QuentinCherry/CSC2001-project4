import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

import processing.core.*;

public final class VirtualWorld extends PApplet {
    private static String[] ARGS;

    public static final int VIEW_WIDTH = 640;
    public static final int VIEW_HEIGHT = 480;
    public static final int TILE_WIDTH = 32;
    public static final int TILE_HEIGHT = 32;

    public static final int VIEW_COLS = VIEW_WIDTH / TILE_WIDTH;
    public static final int VIEW_ROWS = VIEW_HEIGHT / TILE_HEIGHT;

    public static final String IMAGE_LIST_FILE_NAME = "imagelist";
    public static final String DEFAULT_IMAGE_NAME = "background_default";
    public static final int DEFAULT_IMAGE_COLOR = 0x808080;

    private String loadFile = "world.sav";
    private long startTimeMillis = 0;

    private ImageStore imageStore;
    private WorldModel world;
    private WorldView view;
    private EventScheduler scheduler;

    public void settings() {
        size(VIEW_WIDTH, VIEW_HEIGHT);
    }

    /*
       Processing entry point for "sketch" setup.
    */
    public void setup() {
        parseCommandLine(ARGS);
        loadImages(IMAGE_LIST_FILE_NAME);
        loadWorld(loadFile, this.imageStore);

        this.view = new WorldView(VIEW_ROWS, VIEW_COLS, this, world, TILE_WIDTH, TILE_HEIGHT);
        this.scheduler = new EventScheduler();
        this.startTimeMillis = System.currentTimeMillis();
        this.scheduleActions(this.world, this.scheduler, this.imageStore);
    }

    public void draw() {
        double appTime = (System.currentTimeMillis() - this.startTimeMillis) * 0.001;
        double frameTime = (appTime - this.scheduler.getCurrentTime());
        this.update(frameTime);
        this.view.drawViewport();
    }

    public void update(double frameTime){
        this.scheduler.updateOnTime(frameTime);
    }

    // Just for debugging and for P5
    // Be sure to refactor this method as appropriate
    public void mousePressed() {
        Point pressed = mouseToPoint();
        System.out.println("CLICK! " + pressed.x + ", " + pressed.y);
        Entity dam = new Entity(EntityKind.DAM, "dam_" + pressed.x + "_" + pressed.y, pressed, imageStore.getImageList("dam"),
                0,0,0,0,0,0);
        /* fix this and add the rest of the parameters **/
        Entity fire = Entity.createFire("fire", pressed, Entity.FIRE_SPREAD_TIME, Entity.FIRE_ANIMATION_PERIOD, imageStore.getImageList("fire"), Entity.FIRE_DEFAULT_HEALTH);
        Optional<Entity> entityOptional = world.getOccupant(pressed);
        if(entityOptional.isPresent() && entityOptional.get().getKind() == EntityKind.OBSTACLE) {
            this.world.removeEntityAt(pressed);
            this.world.addEntity(dam);
            Set<Point> visited = new HashSet<>();
            if(riverBlocked(visited)) {
                System.out.println("blocked");
                reduceWater(visited);
            } else {
                System.out.println("open");
            }

        } else if (entityOptional.isPresent() && !(entityOptional.get().getKind() == EntityKind.OBSTACLE) && !(entityOptional.get().getKind() == EntityKind.DIRT) && !(entityOptional.get().getKind() == EntityKind.DAM)) {

            Entity entity = entityOptional.get();
            System.out.println(entity.getId() + ": " + entity.getClass());
            world.removeEntity(scheduler,entity);
            this.world.addEntity(fire);
            fire.startFire(world, imageStore, scheduler);
            fire.fireBurntTime=0;
        }
        else if(entityOptional.isEmpty()){
            this.world.addEntity(fire);
            fire.startFire(world, imageStore, scheduler);
            fire.fireBurntTime=0;
        }
    }

    public boolean riverBlocked(Set<Point> visited) {
        for (int y = 0; y < world.getRows(); y++) {
            if (!blocked(new Point(0, y), visited)) {
                return false;
            }
        }
        return true;
    }

    public boolean blocked(Point p, Set<Point> visited) {
        if(!world.withinBounds(p))
            return true;
        if(visited.contains(p))
            return true;
        Optional<Entity> entity = world.getOccupant(p);
        boolean isWater = entity.isPresent() && entity.get().getKind() == EntityKind.OBSTACLE;
        boolean isBridge = world.getBackgroundCell(new Point(p.x, p.y)).getId().equals("bridge");
        if(!isWater && !isBridge)
            return true;
        if(p.x == world.getCols() - 1)
            return false;
        else {
            visited.add(p);
            if(!(blocked(new Point(p.x+1,p.y), visited) &&
                    blocked(new Point(p.x-1,p.y), visited) &&
                    blocked(new Point(p.x,p.y+1), visited) &&
                    blocked(new Point(p.x,p.y-1), visited)))
                return false;
            return true;
        }
    }

    public void reduceWater(Set<Point> visited) {
        for(int i = 0; i < world.getCols(); i++) {
            for(int j = 0; j < world.getRows(); j++) {
                Point p = new Point(i,j);
                Optional<Entity> entity = world.getOccupant(p);

                if(entity.isPresent() && entity.get().getKind() == EntityKind.OBSTACLE && !visited.contains(p)) {
                    world.removeEntity(scheduler, entity.get());
                    world.addEntity(new Entity(EntityKind.DIRT,"dirt" + i + "_" + j, p, imageStore.getImageList("dirt"),
                            0, 0,0,0,0,0));
                }
            }
        }
    }

    public void scheduleActions(WorldModel world, EventScheduler scheduler, ImageStore imageStore) {
        for (Entity entity : world.getEntities()) {
            entity.scheduleActions(scheduler, world, imageStore);
        }
    }

    private Point mouseToPoint() {
        return view.getViewport().viewportToWorld(mouseX / TILE_WIDTH, mouseY / TILE_HEIGHT);
    }

    public void keyPressed() {
        if (key == CODED) {
            int dx = 0;
            int dy = 0;

            switch (keyCode) {
                case UP -> dy -= 1;
                case DOWN -> dy += 1;
                case LEFT -> dx -= 1;
                case RIGHT -> dx += 1;
            }
            view.shiftView(dx, dy);
        }
    }

    public static Background createDefaultBackground(ImageStore imageStore) {
        return new Background(DEFAULT_IMAGE_NAME, imageStore.getImageList(DEFAULT_IMAGE_NAME));
    }

    public static PImage createImageColored(int width, int height, int color) {
        PImage img = new PImage(width, height, RGB);
        img.loadPixels();
        Arrays.fill(img.pixels, color);
        img.updatePixels();
        return img;
    }

    public void loadImages(String filename) {
        this.imageStore = new ImageStore(createImageColored(TILE_WIDTH, TILE_HEIGHT, DEFAULT_IMAGE_COLOR));
        try {
            Scanner in = new Scanner(new File(filename));
            WorldModel.loadImages(in, imageStore,this);
        } catch (FileNotFoundException e) {
            System.err.println(e.getMessage());
        }
    }

    public void loadWorld(String file, ImageStore imageStore) {
        this.world = new WorldModel();
        try {
            Scanner in = new Scanner(new File(file));
            world.load(in, imageStore, createDefaultBackground(imageStore));
        } catch (FileNotFoundException e) {
            Scanner in = new Scanner(file);
            world.load(in, imageStore, createDefaultBackground(imageStore));
        }
    }

    public void parseCommandLine(String[] args) {
        if (args.length != 0) {
            this.loadFile = args[0]; // Instead of the default world.sav
        }
    }

    public static void main(String[] args) {
        VirtualWorld.ARGS = args;
        PApplet.main(VirtualWorld.class);
    }

    public static List<String> headlessMain(String[] args, double lifetime){
        VirtualWorld.ARGS = args;

        VirtualWorld virtualWorld = new VirtualWorld();
        virtualWorld.setup();
        virtualWorld.update(lifetime);

        return virtualWorld.world.log();
    }
}
