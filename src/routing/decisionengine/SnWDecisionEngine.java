/*
 * @(#)SnFDecisionEngine.java
 *
 * Copyright 2010 by University of Pittsburgh, released under GPLv3.
 * 
 */
package routing.decisionengine;

import java.util.*;
import core.*;
import routing.DecisionEngineRouter;
import routing.MessageRouter;
import routing.RoutingDecisionEngine;

/**
 * An implementation of the Spray and Wait Routing protocol using the
 * Decision Engine framework.
 * 
 * 
 */
public class SnWDecisionEngine implements RoutingDecisionEngine {
    /** identifier for the initial number of copies setting ({@value}) */
    public static final String NROF_COPIES_S = "nrofCopies";
    /** Message property key for the remaining available copies of a message */
    public static final String MSG_COUNT_PROP = "SprayAndWait.copies";
    /**
     * identifier for the difference in timer values needed to forward on a message
     * copy
     */
    public static final String TIMER_THRESHOLD_S = "transitivityTimerThreshold";
    public static final String SNW_NS = "SnWDecisionEngineRouter";

    protected static final double DEFAULT_TIMEDIFF = 300;
    protected static final double defaultTransitivityThreshold = 1.0;

    protected int initialNrofCopies;
    protected double transitivityTimerThreshold;

    /** Stores information about nodes with which this host has come in contact */

    public SnWDecisionEngine(Settings s) {
        initialNrofCopies = s.getInt(NROF_COPIES_S);

        if (s.contains(TIMER_THRESHOLD_S))
            transitivityTimerThreshold = s.getDouble(TIMER_THRESHOLD_S);
        else
            transitivityTimerThreshold = defaultTransitivityThreshold;

    }

    public SnWDecisionEngine(SnWDecisionEngine snw) {
        this.initialNrofCopies = snw.initialNrofCopies;
        this.transitivityTimerThreshold = snw.transitivityTimerThreshold;

    }

    public RoutingDecisionEngine replicate() {
        return new SnWDecisionEngine(this);
    }

    public void connectionDown(DTNHost thisHost, DTNHost peer) {
    }

    public void connectionUp(DTNHost thisHost, DTNHost peer) {
    }

    public void doExchangeForNewConnection(Connection con, DTNHost peer) {
        SnWDecisionEngine de = this.getOtherSnWDecisionEngine(peer);
        DTNHost myHost = con.getOtherNode(peer);
        double distBwt = myHost.getLocation().distance(peer.getLocation());
        double mySpeed = myHost.getPath() == null ? 0 : myHost.getPath().getSpeed(),
                peerSpeed = peer.getPath() == null ? 0 : peer.getPath().getSpeed(),
                myTimediff, peerTimediff;

        if (mySpeed == 0.0)
            myTimediff = DEFAULT_TIMEDIFF;
        else
            myTimediff = distBwt / mySpeed;

        if (peerSpeed == 0.0)
            peerTimediff = DEFAULT_TIMEDIFF;
        else
            peerTimediff = distBwt / peerSpeed;

        // Add references to other tables

    }

    public boolean isFinalDest(Message m, DTNHost aHost) {
       

        return m.getTo() == aHost;
    }

    public boolean newMessage(Message m) {
        m.addProperty(MSG_COUNT_PROP, initialNrofCopies);
        return true;
    }

    public boolean shouldDeleteOldMessage(Message m, DTNHost hostReportingOld) {
        return m.getTo() == hostReportingOld;
    }

    public boolean shouldDeleteSentMessage(Message m, DTNHost otherHost) {
        int nrofCopies;

        nrofCopies = (Integer) m.getProperty(MSG_COUNT_PROP);

        if (nrofCopies > 1)
            nrofCopies /= 2;
        else
            return true;

        m.updateProperty(MSG_COUNT_PROP, nrofCopies);

        return false;
    }

    public boolean shouldSaveReceivedMessage(Message m, DTNHost thisHost) {
        return m.getTo() != thisHost;
    }

    
    private SnWDecisionEngine getOtherSnWDecisionEngine(DTNHost h) {
        MessageRouter otherRouter = h.getRouter();
        assert otherRouter instanceof DecisionEngineRouter : "This router only works " +
                " with other routers of same type";

        return (SnWDecisionEngine) ((DecisionEngineRouter) otherRouter).getDecisionEngine();
    }
   
    
   
    @Override
    public boolean shouldSendMessageToHost(Message m, DTNHost otherHost, DTNHost thisHost) {
       if (m.getTo() == otherHost)
            return true;

        int nrofCopies = (Integer) m.getProperty(MSG_COUNT_PROP);
        if (nrofCopies > 1)
            return true;

        return false;
    }

    @Override
    public void update(DTNHost thisHost) {
        
    }
}
