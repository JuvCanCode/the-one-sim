package report;

import core.DTNHost;
import core.Settings;
import core.SimClock;
import core.UpdateListener;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.LinkedHashMap;

public class BfEachNodePerTime extends Report implements UpdateListener {

    public static final String BUFFER_REPORT_INTERVAL = "occupancyInterval";
    public static final int DEFAULT_BUFFER_REPORT_INTERVAL = 500;

    private double lastRecord;
    private int interval;
    private int intervalIndex = 0;

    private Map<DTNHost, List<Double>> occupancyMatrix;

    public BfEachNodePerTime() {
        super();

        Settings settings = getSettings();
        if (settings.contains(BUFFER_REPORT_INTERVAL)) {
            interval = settings.getInt(BUFFER_REPORT_INTERVAL);
        } else {
            interval = DEFAULT_BUFFER_REPORT_INTERVAL;
        }

        this.lastRecord = 0;
        this.occupancyMatrix = new LinkedHashMap<>();
    }

    @Override
    public void updated(List<DTNHost> hosts) {
        double now = SimClock.getTime();

        if (now - lastRecord >= interval) {
            lastRecord = now;
            recordSnapshot(hosts);
            intervalIndex++;
        }
    }

    private void recordSnapshot(List<DTNHost> hosts) {
        for (DTNHost h : hosts) {
            occupancyMatrix.putIfAbsent(h, new ArrayList<>());
            occupancyMatrix.get(h).add(h.getBufferOccupancy());
        }
    }

    @Override
    public void done() {
        
        // HEADER
        writeCell("Host");
        for (int i = 0; i < intervalIndex; i++) {
            writeCell("I" + (i+1));
        }
        endRow();

        // ROW PER HOST
        for (Map.Entry<DTNHost, List<Double>> entry : occupancyMatrix.entrySet()) {

            writeCell(String.valueOf(entry.getKey()));

            for (Double occ : entry.getValue()) {
                writeCell(String.format("%.2f", occ));
            }

            endRow();
        }

        super.done();
    }
}