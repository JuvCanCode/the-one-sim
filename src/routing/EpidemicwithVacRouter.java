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
 * Konsep:
 * Setelah message berhasil sampai ke destination,
 * router akan membuat "vaccine message".
 *
 * Vaccine ini akan menyebar secara epidemic juga.
 *
 * Node yang menerima vaccine:
 * - akan menghapus copy message lama
 * - menolak menerima message tersebut lagi
 *
 * Tujuan:
 * Mengurangi flooding yang tidak perlu setelah delivery sukses.
 */
public class EpidemicwithVacRouter extends EpidemicRouter {

    public static final String VACCINE_TTL_S = "vaccineTTL";

    public static final int DEFAULT_VACCINE_TTL = 3600;

    public static final String VACCINE_PREFIX = "VAC_";

    private final Map<String, Double> vaccines = new HashMap<>();

    private final int vaccineTtl;

    public EpidemicwithVacRouter(Settings s) {
        super(s);

        vaccineTtl = s.contains(VACCINE_TTL_S) ? s.getInt(VACCINE_TTL_S) : DEFAULT_VACCINE_TTL;
    }

    protected EpidemicwithVacRouter(EpidemicwithVacRouter r) {
        super(r);

        vaccineTtl = r.vaccineTtl;

    }

    @Override
    public int receiveMessage(Message m, DTNHost from) {

        String id = m.getId();

        if (id.startsWith(VACCINE_PREFIX)) {

            String realId = id.substring(VACCINE_PREFIX.length());

            vaccines.putIfAbsent(realId, SimClock.getTime());

            if (hasMessage(realId))
                deleteMessage(realId, false);

            return DENIED_OLD;
        }

        if (vaccines.containsKey(id)) {

            return DENIED_OLD;
        }

        return super.receiveMessage(m, from);
    }

    @Override
    protected void transferDone(Connection con) {

        Message m = con.getMessage();

        if (m != null && !m.getId().startsWith(VACCINE_PREFIX)
                && con.getOtherNode(getHost()) == m.getTo()) {

            if (vaccines.putIfAbsent(m.getId(),
                    SimClock.getTime()) == null) {

                Message vac = new Message(getHost(),getHost(), VACCINE_PREFIX + m.getId(),   1);

                vac.setTtl(vaccineTtl);

                createNewMessage(vac);
            }
        }
    }

    @Override
    public void update() {

        super.update();

        double now = SimClock.getTime();

        vaccines.entrySet().removeIf(
                e -> now - e.getValue() > vaccineTtl);
    }

    @Override
    public EpidemicwithVacRouter replicate() {
        return new EpidemicwithVacRouter(this);
    }
}