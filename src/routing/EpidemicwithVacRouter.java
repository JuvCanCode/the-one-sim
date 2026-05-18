/*
 * Vaccinated Epidemic Router
 * Released under GPLv3. See LICENSE.txt for details.
 */
package routing;

import java.util.HashMap;
import java.util.Map;

import core.Connection;
import core.DTNHost;
import core.Message;
import core.Settings;
import core.SimClock;

/**
 * Epidemic router with vaccine mechanism.
 *
 * After a message reaches its final destination, the destination node marks
 * that message ID as "vaccinated". From that point on, any node that learns
 * of the vaccine (via receiveMessage) immediately drops its copy and refuses
 * future copies — effectively cleaning up all remaining replicas as the
 * vaccine propagates epidemically through the same contacts.
 */
public class EpidemicwithVacRouter extends EpidemicRouter {

    public static final String VACCINE_TTL_S      = "vaccineTTL";
    public static final int    DEFAULT_VACCINE_TTL = 3600;
    public static final String VACCINE_PREFIX      = "VAC_";

    /** msgId -> time vaccine was issued; per-node, not shared on replicate */
    private final Map<String, Double> vaccines = new HashMap<>();
    private final int vaccineTtl;

    // ------------------------------------------------------------------
    // Constructors
    // ------------------------------------------------------------------

    public EpidemicwithVacRouter(Settings s) {
        super(s);
        vaccineTtl = s.contains(VACCINE_TTL_S) ? s.getInt(VACCINE_TTL_S) : DEFAULT_VACCINE_TTL;
    }

    protected EpidemicwithVacRouter(EpidemicwithVacRouter r) {
        super(r);
        vaccineTtl = r.vaccineTtl;
        // vaccines NOT copied: each node starts with a clean slate
    }

    // ------------------------------------------------------------------
    // 1. Block vaccinated messages on arrival + absorb vaccine pseudo-msgs
    // ------------------------------------------------------------------

    @Override
    public int receiveMessage(Message m, DTNHost from) {
        String id = m.getId();

        if (id.startsWith(VACCINE_PREFIX)) {
            // Absorb vaccine: record locally, drop real msg if still held
            String realId = id.substring(VACCINE_PREFIX.length());
            vaccines.putIfAbsent(realId, SimClock.getTime());
            if (hasMessage(realId)) deleteMessage(realId, false);
            return DENIED_OLD;           // don't store the pseudo-msg itself
        }

        if (vaccines.containsKey(id)) {
            return DENIED_OLD;           // already vaccinated, refuse new copy
        }

        return super.receiveMessage(m, from);
    }

    // ------------------------------------------------------------------
    // 2. Trigger vaccine the moment delivery is confirmed (sender side).
    //    transferDone() is the ActiveRouter hook called right after a
    //    connection reports isMessageTransferred() == true.
    // ------------------------------------------------------------------

    @Override
    protected void transferDone(Connection con) {
        Message m = con.getMessage();
        if (m != null && !m.getId().startsWith(VACCINE_PREFIX)
                && con.getOtherNode(getHost()) == m.getTo()) {
            // Real message just delivered to final destination → vaccinate
            if (vaccines.putIfAbsent(m.getId(), SimClock.getTime()) == null) {
                // First time: create pseudo-msg so EpidemicRouter floods it
                Message vac = new Message(getHost(), getHost(),
        VACCINE_PREFIX + m.getId(), 0);
                vac.setTtl(vaccineTtl);
                createNewMessage(vac);
            }
        }
    }

    // ------------------------------------------------------------------
    // 3. Expire stale vaccine entries — piggyback on existing update() cycle
    // ------------------------------------------------------------------

    @Override
    public void update() {
        super.update(); // epidemic spreading + TTL drops (ActiveRouter)
        double now = SimClock.getTime();
        vaccines.entrySet().removeIf(e -> now - e.getValue() > vaccineTtl);
    }

    // ------------------------------------------------------------------

    @Override
    public EpidemicwithVacRouter replicate() {
        return new EpidemicwithVacRouter(this);
    }
}