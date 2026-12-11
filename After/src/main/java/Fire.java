import java.util.List;
import java.util.Optional;

import processing.core.PImage;

public class Fire extends ActiveAnimatedEntity {

    public static final String FIRE_KEY = "fire";
    public static final int FIRE_ACTION_PERIOD = 1;
    public static final double FIRE_ANIMATION_PERIOD = 0.15;
    public static final int FIRE_DEFAULT_HEALTH = 7;
    public double animationPeriod;
    private int health;
    private int timeAlive;



    public Fire(String id, Point position, List<PImage> images, double actionPeriod, double animationPeriod, int health) {
        super(id, position, images, actionPeriod, animationPeriod);
        this.health = health;
        this.timeAlive = 0;
    }

    public void startFire(WorldModel world, ImageStore imageStore, EventScheduler scheduler) {
        scheduler.scheduleEvent(this, new Animation(this, world, imageStore, 0), getAnimationPeriod());
        executeActivity(world, imageStore, scheduler);
    }

    @Override
    public void executeActivity(WorldModel world, ImageStore imageStore, EventScheduler scheduler) {
        timeAlive++;
        health--;
        if(health <= 0){
            Dirt dirt = new Dirt(Dirt.DIRT_KEY, this.getPosition(), imageStore.getImageList(Dirt.DIRT_KEY));
            world.removeEntity(scheduler, this);
            world.addEntity(dirt);
            return;
        }
        if(timeAlive==2){
            spreadFire(world, getPosition(), health, imageStore,scheduler);
        }
        scheduler.scheduleEvent(this, new Activity(this, world, imageStore), FIRE_ACTION_PERIOD);
    }


    private void spreadFire(WorldModel world, Point point, int health,ImageStore imageStore, EventScheduler scheduler){
        spreadFireDirectional(world, new Point(point.x,point.y+1), health,imageStore,scheduler);
        spreadFireDirectional(world, new Point(point.x,point.y-1), health,imageStore,scheduler);
        spreadFireDirectional(world, new Point(point.x+1,point.y), health,imageStore,scheduler);
        spreadFireDirectional(world, new Point(point.x-1,point.y), health,imageStore,scheduler);
    }

    private void spreadFireDirectional(WorldModel world, Point point, int health, ImageStore imageStore, EventScheduler scheduler){
        String id = "";
        int intensity = health;
        if(world.getOccupant(point).isPresent()){
            Entity entity = world.getOccupant(point).get();

            switch (entity) {
                case Fire fire -> intensity = 0;
                case Tree tree -> intensity = health + 1;
                case House house -> intensity = health + 1;
                case Obstacle obstacle -> intensity = 0;
                case Dirt dirt -> intensity = 0;
                case Dam dam -> intensity = 0;
                default -> {
                }
            }
        }

        if(intensity!=0){
            Fire fire = new Fire(FIRE_KEY, point, getImages(), FIRE_ACTION_PERIOD, FIRE_ANIMATION_PERIOD, intensity);
            world.removeEntityAt(point);
            world.addEntity(fire);
            fire.startFire(world, imageStore, scheduler);

        }
    }

    public double getActionPeriod(){
        return FIRE_ACTION_PERIOD;
    }



}
