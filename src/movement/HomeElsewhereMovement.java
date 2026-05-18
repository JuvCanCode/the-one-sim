package movement;

import core.Coord;
import core.Settings;

public class HomeElsewhereMovement extends MovementModel {

    // =========================
    // STATE
    // =========================
    private enum State {
        HOME, GATHERING, ELSEWHERE
    }

    private State currentState;

    private Coord lastWaypoint;

    // =========================
    // AREA (HOME)
    // =========================
    private double homeMinX, homeMaxX, homeMinY, homeMaxY;

    // =========================
    // AREA (GATHERING)
    // =========================
    private double gatherMinX, gatherMaxX, gatherMinY, gatherMaxY;

    // =========================
    // PROBABILITIES
    // =========================
    private double pHG = 0.4; // home -> gathering
    private double pHE = 0.3; // home -> elsewhere

    private double pGH = 0.5;
    private double pGE = 0.3;

    private double pEH = 0.4;
    private double pEG = 0.3;

    // =========================
    // SETTINGS KEYS
    // =========================
    public static final String HOME_MIN_X = "sectorminX";
    public static final String HOME_MAX_X = "sectormaxX";
    public static final String HOME_MIN_Y = "sectorminY";
    public static final String HOME_MAX_Y = "sectormaxY";

    public static final String GATHER_MIN_X = "gatherminX";
    public static final String GATHER_MAX_X = "gathermaxX";
    public static final String GATHER_MIN_Y = "gatherminY";
    public static final String GATHER_MAX_Y = "gathermaxY";

    // =========================
    // CONSTRUCTOR
    // =========================
    public HomeElsewhereMovement(Settings s) {
        super(s);

        // HOME
        homeMinX = s.getDouble(HOME_MIN_X);
        homeMaxX = s.getDouble(HOME_MAX_X);
        homeMinY = s.getDouble(HOME_MIN_Y);
        homeMaxY = s.getDouble(HOME_MAX_Y);

        // GATHERING
        gatherMinX = s.getDouble(GATHER_MIN_X);
        gatherMaxX = s.getDouble(GATHER_MAX_X);
        gatherMinY = s.getDouble(GATHER_MIN_Y);
        gatherMaxY = s.getDouble(GATHER_MAX_Y);

        currentState = State.HOME;
    }

    protected HomeElsewhereMovement(HomeElsewhereMovement proto) {
        super(proto);

        this.homeMinX = proto.homeMinX;
        this.homeMaxX = proto.homeMaxX;
        this.homeMinY = proto.homeMinY;
        this.homeMaxY = proto.homeMaxY;

        this.gatherMinX = proto.gatherMinX;
        this.gatherMaxX = proto.gatherMaxX;
        this.gatherMinY = proto.gatherMinY;
        this.gatherMaxY = proto.gatherMaxY;

        this.currentState = State.HOME;
    }

    // =========================
    // INITIAL POSITION = HOME
    // =========================
    @Override
    public Coord getInitialLocation() {
        Coord c = randomIn(homeMinX, homeMaxX, homeMinY, homeMaxY);
        this.lastWaypoint = c;
        return c;
    }

    // =========================
    // CORE LOGIC
    // =========================
    @Override
    public Path getPath() {

        Path p = new Path(generateSpeed());
        p.addWaypoint(lastWaypoint.clone());

        State next = nextState();

        Coord target;

        switch (next) {
            case HOME:
                target = randomIn(homeMinX, homeMaxX, homeMinY, homeMaxY);
                break;

            case GATHERING:
                target = randomIn(gatherMinX, gatherMaxX, gatherMinY, gatherMaxY);
                break;

            default:
                target = randomElsewhere();
        }

        p.addWaypoint(target);

        this.lastWaypoint = target;
        this.currentState = next;

        return p;
    }

    // =========================
    // STATE TRANSITION
    // =========================
    private State nextState() {
        double r = rng.nextDouble();

        switch (currentState) {

            case HOME:
                if (r < pHG) return State.GATHERING;
                else if (r < pHG + pHE) return State.ELSEWHERE;
                else return State.HOME;

            case GATHERING:
                if (r < pGH) return State.HOME;
                else if (r < pGH + pGE) return State.ELSEWHERE;
                else return State.GATHERING;

            case ELSEWHERE:
                if (r < pEH) return State.HOME;
                else if (r < pEH + pEG) return State.GATHERING;
                else return State.ELSEWHERE;
        }

        return State.HOME;
    }

    // =========================
    // RANDOM HELPERS
    // =========================
    private Coord randomIn(double minX, double maxX, double minY, double maxY) {
        return new Coord(
            minX + rng.nextDouble() * (maxX - minX),
            minY + rng.nextDouble() * (maxY - minY)
        );
    }

    private Coord randomElsewhere() {
        double x, y;

        while (true) {
            x = rng.nextDouble() * getMaxX();
            y = rng.nextDouble() * getMaxY();

            boolean inHome =
                x >= homeMinX && x <= homeMaxX &&
                y >= homeMinY && y <= homeMaxY;

            boolean inGather =
                x >= gatherMinX && x <= gatherMaxX &&
                y >= gatherMinY && y <= gatherMaxY;

            if (!inHome && !inGather) break;
        }

        return new Coord(x, y);
    }

    @Override
    public MovementModel replicate() {
        return new HomeElsewhereMovement(this);
    }
}