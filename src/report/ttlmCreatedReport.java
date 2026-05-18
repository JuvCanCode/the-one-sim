package report;

import core.Message;
import core.MessageListener;
import core.DTNHost;

import java.util.Map;
import java.util.HashMap;

public class ttlmCreatedReport extends Report implements MessageListener {

    private Map<DTNHost, Integer> nrofCreatedEachNode;

    public ttlmCreatedReport() {
        super();
        this.nrofCreatedEachNode = new HashMap<>();
    }

    @Override
    public void newMessage(Message m) {

        if (isWarmupID(m.getId())) {
            return;
        }

        DTNHost creator = m.getFrom();

        int count = nrofCreatedEachNode.getOrDefault(creator, 0);
        nrofCreatedEachNode.put(creator, count + 1);
    }

    @Override
    public void messageDeleted(Message m, DTNHost where, boolean dropped) {}

    @Override
    public void messageTransferStarted(Message m, DTNHost from, DTNHost to) {}

    @Override
    public void messageTransferAborted(Message m, DTNHost from, DTNHost to) {}

    @Override
    public void messageTransferred(Message m, DTNHost from, DTNHost to, boolean success) {}

    @Override
    public void done() {

        writeCell("Host");
        writeCell("TotalCreated");
        endRow();

        for (Map.Entry<DTNHost, Integer> entry : nrofCreatedEachNode.entrySet()) {

            writeCell(String.valueOf(entry.getKey().getAddress()));
            writeCell(String.valueOf(entry.getValue()));
            endRow();
        }

        super.done();
    }
}