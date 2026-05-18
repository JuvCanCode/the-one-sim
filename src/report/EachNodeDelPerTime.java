package report;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import core.DTNHost;
import core.UpdateListener;
import core.MessageListener;
import core.Settings;
import core.SimClock;
import core.Message;

public class EachNodeDelPerTime extends Report 
        implements MessageListener, UpdateListener {

    private Map<DTNHost, Integer> currentCounter; // counter per interval
    private Map<DTNHost, List<Integer>> deleteMatrix; // tabel akhir

    private double lastRecord;
    private int interval;
    private int intervalIndex = 0;

    public EachNodeDelPerTime() {
        super();

        Settings settings = getSettings();
        if (settings.contains("reportInterval")) {
            interval = settings.getInt("reportInterval");
        } else {
            interval = 5000;
        }

        this.lastRecord = 0;
        this.currentCounter = new HashMap<>();
        this.deleteMatrix = new LinkedHashMap<>();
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
        for (DTNHost host : hosts) {

            deleteMatrix.putIfAbsent(host, new ArrayList<>());

            int count = currentCounter.getOrDefault(host, 0);
            deleteMatrix.get(host).add(count);

            // reset counter untuk interval berikutnya
            currentCounter.put(host, 0);
        }
    }

    @Override
    public void messageDeleted(Message m, DTNHost where, boolean dropped) {

        if (isWarmupID(m.getId()))
            return;

        int count = currentCounter.getOrDefault(where, 0);
        currentCounter.put(where, count + 1);
    }

    @Override public void newMessage(Message m) {}
    @Override public void messageTransferStarted(Message m, DTNHost from, DTNHost to) {}
    @Override public void messageTransferAborted(Message m, DTNHost from, DTNHost to) {}
    @Override public void messageTransferred(Message m, DTNHost from, DTNHost to, boolean firstDelivery) {}

    @Override
    public void done() {

        // HEADER
        writeCell("Host");
        for (int i = 0; i < intervalIndex; i++) {
            writeCell("I" + (i + 1));
        }
        endRow();

        // ROW PER HOST
        for (Map.Entry<DTNHost, List<Integer>> entry : deleteMatrix.entrySet()) {

            writeCell(String.valueOf(entry.getKey()));

            for (Integer val : entry.getValue()) {
                writeCell(String.valueOf(val));
            }

            endRow();
        }

        super.done();
    }
}