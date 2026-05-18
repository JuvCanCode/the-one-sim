package movement;

import core.Coord;
import core.Settings;

public class HomeGatheringMovement extends MovementModel {
    public static final String HOME_minX = "homeminX";
    public static final String HOME_minY = "homeminY";
    public static final String HOME_maxX = "homemaxX";
    public static final String HOME_maxY = "homemaxY";
    public static final String GATHER_MIN_X = "gatherminX";
    public static final String GATHER_MAX_X = "gathermaxX";
    public static final String GATHER_MIN_Y = "gatherminY";
    public static final String GATHER_MAX_Y = "gathermaxY";

    private enum State {
        HOME, ELSEWHERE, GATHERING
    }

    private double homeMinX, homeMaxX, homeMinY, homeMaxY;
    private double gatherMinX, gatherMaxX, gatherMinY, gatherMaxY;

    private State currentState;

    private Coord lastWaypoint;

    public HomeGatheringMovement(Settings s) {
        super(s);
        homeMinX = s.getDouble(HOME_minX);
        homeMaxX = s.getDouble(HOME_maxX);
        homeMinY = s.getDouble(HOME_minY);
        homeMaxY = s.getDouble(HOME_maxY);
        gatherMinX = s.getDouble(GATHER_MIN_X);
        gatherMaxX = s.getDouble(GATHER_MAX_X);
        gatherMinY = s.getDouble(GATHER_MIN_Y);
        gatherMaxY = s.getDouble(GATHER_MAX_Y);

        currentState = State.HOME;
    }

    protected HomeGatheringMovement(HomeGatheringMovement proto) {
        super(proto);
        this.homeMinX = proto.homeMinX;
        this.homeMaxX = proto.homeMaxX;
        this.homeMinY = proto.homeMinY;
        this.homeMaxY = proto.homeMaxY;
        this.gatherMinX = proto.gatherMinX;
        this.gatherMaxX = proto.gatherMaxX;
        this.gatherMinY = proto.gatherMinY;
        this.gatherMaxY = proto.gatherMaxY;
        this.currentState = proto.currentState;
    }

    private State nextState() {
        double r = rng.nextDouble();

        if (currentState == State.HOME) {
            if (r < 0.8)
                return State.GATHERING;
            else
                return State.ELSEWHERE;
        } else if (currentState == State.GATHERING) {
            return State.ELSEWHERE;
        } else {
            if (r < 0.9)
                return State.HOME;
            else
                return State.ELSEWHERE;
        }
    }

    @Override
    public Path getPath() {
        Path p = new Path(generateSpeed());
        p.addWaypoint(lastWaypoint.clone());

        State next = nextState();
        Coord target;

        if (next == State.HOME) {
            target = randomIn(homeMinX, homeMaxX, homeMinY, homeMaxY);
        } else if (next == State.GATHERING) {
            target = randomIn(gatherMinX, gatherMaxX, gatherMinY, gatherMaxY);

        } else {
            target = randomOutsideAll();
        }

        p.addWaypoint(target);
        this.lastWaypoint = target;
        this.currentState = next;

        return p;
    }

    @Override
    public Coord getInitialLocation() {
        Coord c = randomIn(homeMinX, homeMaxX, homeMinY, homeMaxY);
        this.lastWaypoint = c;
        return c;
    }

    @Override
    public MovementModel replicate() {
        return new HomeGatheringMovement(this);
    }

    private Coord randomIn(double minX, double maxX, double minY, double maxY) {
        return new Coord(
                minX + rng.nextDouble() * (maxX - minX),
                minY + rng.nextDouble() * (maxY - minY));
    }

    private Coord randomOutsideAll() {
        double x, y;

        while (true) {
            x = rng.nextDouble() * getMaxX();
            y = rng.nextDouble() * getMaxY();

            boolean inHome = x >= homeMinX && x <= homeMaxX &&
                    y >= homeMinY && y <= homeMaxY;

            boolean inGather = x >= gatherMinX && x <= gatherMaxX &&
                    y >= gatherMinY && y <= gatherMaxY;

            if (!inHome && !inGather)
                break;
        }

        return new Coord(x, y);
    }

}
