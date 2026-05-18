package report;

import java.util.Map;
import core.DTNHost;
import core.Message;
import core.MessageListener;
import core.Tuple;

public class EachNodeDel extends Report implements MessageListener  {

    private Map<DTNHost, Tuple<Integer, Integer>> delEachNode;

    private int nrofEachDr;
    private int nrofEachRm;

    public EachNodeDel() {
        init();
    }

    @Override
    protected void init() {
        super.init();
        this.delEachNode = new java.util.HashMap<DTNHost, Tuple<Integer, Integer>>();

    }

    public void messageDeleted(Message m, DTNHost where, boolean dropped) {
        if (isWarmupID(m.getId())) {
            return;
        }

        Tuple<Integer, Integer> count = delEachNode.getOrDefault(where, new Tuple<>(0, 0));
        this.nrofEachDr = count.getKey();
        this.nrofEachRm = count.getValue();
        if (dropped) {
            this.nrofEachDr++;

        } else {
            this.nrofEachRm++;

        }

        delEachNode.put(where, new Tuple<>(this.nrofEachDr, this.nrofEachRm));
    }

    @Override
    public void newMessage(Message m) {

    }

    @Override
    public void messageTransferStarted(Message m, DTNHost from, DTNHost to) {

    }

    @Override
    public void messageTransferAborted(Message m, DTNHost from, DTNHost to) {

    }

    @Override
    public void messageTransferred(Message m, DTNHost from, DTNHost to, boolean firstDelivery) {

    }

    @Override
    public void done() {
        write("node,dropped,removed");
        for (Map.Entry<DTNHost, Tuple<Integer, Integer>> entry : delEachNode.entrySet()) {
            Tuple<Integer, Integer> count = entry.getValue();
            write(entry.getKey() + "," + count.getKey() + "," + count.getValue());
        }
        super.done();
    }

}
