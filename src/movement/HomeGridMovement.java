package movement;

import core.Coord;
import core.Settings;

public class HomeGridMovement extends RandomWaypoint {

    public static final String MIN_X = "minX";
    public static final String MAX_X = "maxX";
    public static final String MIN_Y = "minY";
    public static final String MAX_Y = "maxY";

    private double minX, maxX, minY, maxY;

    public HomeGridMovement(Settings settings) {
        super(settings);

        this.minX = settings.getDouble(MIN_X);
        this.maxX = settings.getDouble(MAX_X);
        this.minY = settings.getDouble(MIN_Y);
        this.maxY = settings.getDouble(MAX_Y);
    }

    protected HomeGridMovement(HomeGridMovement proto) {
        super(proto);
        this.minX = proto.minX;
        this.maxX = proto.maxX;
        this.minY = proto.minY;
        this.maxY = proto.maxY;
    }

    @Override
    protected Coord randomCoord() {
       
        double x = minX + rng.nextDouble() * (maxX - minX);
        double y = minY + rng.nextDouble() * (maxY - minY);
        return new Coord(x, y);
    }

    @Override
    public HomeGridMovement replicate() {
        return new HomeGridMovement(this);
    }
}