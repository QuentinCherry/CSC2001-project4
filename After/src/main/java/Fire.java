import java.util.List;

import processing.core.PImage;

public class Fire extends ActiveAnimatedEntity {

    public static final String FIRE_KEY = "fire";
    public static final int FIRE_ACTION_PERIOD = 5;
    public double animationPeriod;
    private double health;



    public Fire(String id, Point position, List<PImage> images, double actionPeriod, double animationPeriod, double health) {
        super(id, position, images, actionPeriod, animationPeriod);
        this.health = health;
    }

    @Override
    public void executeActivity(WorldModel world, ImageStore imageStore, EventScheduler scheduler) {
        spreadFire(world, getPosition());
        health--;
        if(health <= 0){
            world.removeEntity(scheduler, this);
        }
        scheduler.scheduleEvent(this, new Activity(this, world, imageStore), this.getActionPeriod());
    }

    private void spreadFire(WorldModel world, Point point){
        spreadFireDirectional(world, new Point(point.x,point.y+1));
        spreadFireDirectional(world, new Point(point.x,point.y-1));
        spreadFireDirectional(world, new Point(point.x+1,point.y));
        spreadFireDirectional(world, new Point(point.x-1,point.y));
    }

    private void spreadFireDirectional(WorldModel world, Point point){
        double intensity = switch (world.getOccupant(point).get().getId()){
            case "class Fire" -> this.health = 0;
            case "class Tree" -> this.health +1;
            case "class Obstacle" -> 0;
            case "class House" -> this.health;
            default -> this.health - 1;
        };
        if(intensity!=0){
            Fire fire = new Fire(FIRE_KEY, point, getImages(), FIRE_ACTION_PERIOD, getActionPeriod(), intensity);
        }
    }



}
