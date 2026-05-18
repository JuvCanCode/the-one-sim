package routing;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import core.Connection;
import core.DTNHost;
import core.Message;
import core.Settings;
import core.Tuple;

/**
 * GRTR basic with threshold (controlled forwarding)
 * based on ProphetRouter
 */
public class ProphetRouterQmodeGRTRbscMofo extends ProphetRouter {

    private static final double THRESHOLD = 0.1;

    public ProphetRouterQmodeGRTRbscMofo(Settings s) {
        super(s);
    }

    protected ProphetRouterQmodeGRTRbscMofo(ProphetRouterQmodeGRTRbscMofo r) {
        super(r);
    }

    @Override
    public ProphetRouterQmodeGRTRbscMofo replicate() {
        return new ProphetRouterQmodeGRTRbscMofo(this);
    }

    /**
     * Override update because tryOtherMessages() in parent is private
     */
    @Override
    public void update() {
        super.update();

        if (!canStartTransfer() || isTransferring()) {
            return;
        }

        // try direct delivery first
        if (exchangeDeliverableMessages() != null) {
            return;
        }

        tryOtherMessagesCustom();
    }
    @Override
    protected Message getOldestMessage(boolean excludeMsgBeingSent) {
       Collection<Message> messages = this.getMessageCollection();
		Message oldest = null;
		for (Message m : messages) {
			
			if (excludeMsgBeingSent && isSending(m.getId())) {
				continue; // skip the message(s) that router is sending
			}
			
			if (oldest == null ) {
				oldest = m;
			}
			else if (oldest.getHopCount() < m.getHopCount()) {
				oldest = m;
			}
		}
		
		return oldest;
    }

    /**
     * Custom GRTR with threshold
     */
    protected Tuple<Message, Connection> tryOtherMessagesCustom() {
        List<Tuple<Message, Connection>> messages = new ArrayList<>();

        for (Connection con : getConnections()) {
            DTNHost other = con.getOtherNode(getHost());

            if (!(other.getRouter() instanceof ProphetRouterQmodeGRTRbscMofo)) {
                continue;
            }

            ProphetRouterQmodeGRTRbscMofo othRouter = (ProphetRouterQmodeGRTRbscMofo) other.getRouter();

            if (othRouter.isTransferring()) {
                continue;
            }

            for (Message m : getMessageCollection()) {

                if (othRouter.hasMessage(m.getId())) {
                    continue;
                }

                // OPTIONAL: kalau versi The ONE kamu support ini
                try {
                    if (othRouter.getFreeBufferSize() < m.getSize()) {
                        continue;
                    }
                } catch (Exception e) {
                    // skip kalau API tidak ada
                }

                double pA = getPredFor(m.getTo());
                double pB = othRouter.getPredFor(m.getTo());
                double diff = pB - pA;

                if (diff > THRESHOLD) {
                    messages.add(new Tuple<>(m, con));
                }
            }
        }

        if (messages.isEmpty()) {
            return null;
        }

        Collections.sort(messages, new TupleComparator());
        return tryMessagesForConnected(messages);
    }

    /**
     * GRTRSort comparator (based on diff)
     */
    private class TupleComparator implements Comparator<Tuple<Message, Connection>> {

        @Override
        public int compare(Tuple<Message, Connection> t1,
                Tuple<Message, Connection> t2) {

            ProphetRouterQmodeGRTRbscMofo r1 = (ProphetRouterQmodeGRTRbscMofo) t1.getValue()
                    .getOtherNode(getHost()).getRouter();

            ProphetRouterQmodeGRTRbscMofo r2 = (ProphetRouterQmodeGRTRbscMofo) t2.getValue()
                    .getOtherNode(getHost()).getRouter();

            double diff1 = r1.getPredFor(t1.getKey().getTo()) -
                    getPredFor(t1.getKey().getTo());

            double diff2 = r2.getPredFor(t2.getKey().getTo()) -
                    getPredFor(t2.getKey().getTo());

            int res = Double.compare(diff2, diff1); // descending

            if (res == 0) {
                return compareByQueueMode(t1.getKey(), t2.getKey());
            }

            return res;
        }
    }
}