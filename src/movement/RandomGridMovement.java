package movement;

import core.Coord;
import core.Settings;

/**
 * RandomGridMovement — perpindahan selalu ke grid yang berbeda dari posisi saat ini.
 *
 * Namespace settings:
 *   GridMovement.gridCountX  — jumlah kolom grid (default: 5)
 *   GridMovement.gridCountY  — jumlah baris grid (default: 5)
 *
 * Cara kerja:
 *   - Peta dibagi menjadi (gridCountX × gridCountY) sel.
 *   - Setiap panggilan getPath() memilih sel grid secara acak,
 *     dengan syarat sel tersebut BUKAN sel yang ditempati saat ini.
 *   - Titik tujuan (waypoint) dipilih secara acak di dalam sel terpilih.
 *   - Step berikutnya bebas — termasuk boleh kembali ke sel step sebelumnya.
 */
public class RandomGridMovement extends RandomWaypoint {

    /** Nama namespace untuk membaca settings. */
    public static final String GRID_NS = "GridMovement";

    private static final String SETTING_GRID_X = "gridCountX";
    private static final String SETTING_GRID_Y = "gridCountY";

    private static final int DEFAULT_GRID_COUNT = 5;
    private static final int PATH_LENGTH = 1;

    /** Jumlah sel grid di sumbu X dan Y. */
    private final int gridCountX;
    private final int gridCountY;

    /** Lebar dan tinggi satu sel grid (dihitung saat init). */
    private double cellWidth;
    private double cellHeight;

    /** Indeks sel grid yang sedang ditempati: [kolom, baris]. */
    private int currentGridCol;
    private int currentGridRow;

    // ------------------------------------------------------------------ //
    //  Konstruktor                                                          //
    // ------------------------------------------------------------------ //

    public RandomGridMovement(Settings settings) {
        super(settings);

        Settings gridSettings = new Settings(GRID_NS);

        this.gridCountX = gridSettings.contains(SETTING_GRID_X)
                ? gridSettings.getInt(SETTING_GRID_X)
                : DEFAULT_GRID_COUNT;

        this.gridCountY = gridSettings.contains(SETTING_GRID_Y)
                ? gridSettings.getInt(SETTING_GRID_Y)
                : DEFAULT_GRID_COUNT;

        initCellDimensions();
    }

    /** Copy constructor untuk replicate(). */
    protected RandomGridMovement(RandomGridMovement proto) {
        super(proto);
        this.gridCountX    = proto.gridCountX;
        this.gridCountY    = proto.gridCountY;
        this.cellWidth     = proto.cellWidth;
        this.cellHeight    = proto.cellHeight;
        this.currentGridCol = proto.currentGridCol;
        this.currentGridRow = proto.currentGridRow;
    }

    // ------------------------------------------------------------------ //
    //  Override wajib                                                       //
    // ------------------------------------------------------------------ //

    @Override
    public RandomGridMovement replicate() {
        return new RandomGridMovement(this);
    }

    /**
     * Mengembalikan lokasi awal: titik acak di sembarang sel grid.
     * Juga mencatat sel grid mana yang ditempati pertama kali.
     */
    @Override
    public Coord getInitialLocation() {
        assert rng != null : "MovementModel not initialized!";

        // Pilih sel grid awal secara bebas
        int col = rng.nextInt(gridCountX);
        int row = rng.nextInt(gridCountY);

        Coord c = randomCoordInGrid(col, row);
        this.lastWaypoint   = c;
        this.currentGridCol = col;
        this.currentGridRow = row;
        return c;
    }

    /**
     * Membuat path satu langkah ke grid yang berbeda dari posisi saat ini.
     * Titik tujuan dipilih secara acak di dalam sel grid terpilih.
     */
    @Override
    public Path getPath() {
        Path p = new Path(generateSpeed());
        p.addWaypoint(lastWaypoint.clone());

        Coord next = lastWaypoint;

        for (int i = 0; i < PATH_LENGTH; i++) {
            // Pilih sel grid yang BUKAN sel saat ini
            int nextCol, nextRow;
            do {
                nextCol = rng.nextInt(gridCountX);
                nextRow = rng.nextInt(gridCountY);
            } while (nextCol == currentGridCol && nextRow == currentGridRow);

            next = randomCoordInGrid(nextCol, nextRow);
            p.addWaypoint(next);

            
            currentGridCol = nextCol;
            currentGridRow = nextRow;
        }

        this.lastWaypoint = next;
        return p;
    }

   
    private void initCellDimensions() {
        
        this.cellWidth  = getMaxX() / gridCountX;
        this.cellHeight = getMaxY() / gridCountY;
    }

    /**
     * Mengembalikan koordinat acak di dalam sel grid (col, row).
     *
     * @param col indeks kolom grid (0 s/d gridCountX-1)
     * @param row indeks baris grid (0 s/d gridCountY-1)
     */
    private Coord randomCoordInGrid(int col, int row) {
        double minX = col * cellWidth;
        double minY = row * cellHeight;

        double x = minX + rng.nextDouble() * cellWidth;
        double y = minY + rng.nextDouble() * cellHeight;

        return new Coord(x, y);
    }
}