package routing.decisionengine;

import routing.RoutingDecisionEngine;
import java.util.Set;

import core.Connection;
import core.DTNHost;
import core.Message;
import core.Settings;
import core.SimClock;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import routing.DecisionEngineRouter;
import routing.MessageRouter;

public class PPDecisionEngine implements RoutingDecisionEngine {
    double d = 0.87;
    int CONTACT_TRESHOLD = 5;
    double peoplerank;
    Set<DTNHost> friends;
    int degree;
    Map<DTNHost, Double> neighboorRanksMap;
    Map<DTNHost, Integer> neighboorDegreesMap;
    Map<DTNHost, Double> lastContactTime;
    Map<DTNHost, Integer> contactcountMap;
    Map<DTNHost, Double> intercontactMap;
    private Map<DTNHost, Double> preds;

    public PPDecisionEngine(PPDecisionEngine de) {
        this.d = de.d;
        this.CONTACT_TRESHOLD = de.CONTACT_TRESHOLD;

        this.peoplerank = de.peoplerank;

        this.friends = new HashSet<>();
        this.neighboorRanksMap = new HashMap<>();
        this.neighboorDegreesMap = new HashMap<>();
        this.lastContactTime = new HashMap<>();
        this.contactcountMap = new HashMap<>();
        this.intercontactMap = new HashMap<>();
        this.preds = new HashMap<>();
    }

    public PPDecisionEngine(Settings s) {
        this.peoplerank = 1.0;
        this.neighboorRanksMap = new HashMap<>();
        this.neighboorDegreesMap = new HashMap<>();
        this.preds = new HashMap<>();
        this.lastContactTime = new HashMap<>();
        this.contactcountMap = new HashMap<>();
        this.intercontactMap = new HashMap<>();
        this.friends = new HashSet<>();
    }

    @Override
    public RoutingDecisionEngine replicate() {
        return new PPDecisionEngine(this);
    }

    @Override
    public void connectionDown(DTNHost thisHost, DTNHost peer) {
        // TODO Auto-generated method stub

    }

    private PPDecisionEngine getOtherDecisionEngine(DTNHost host) {
        MessageRouter r = host.getRouter();
        return (PPDecisionEngine) ((DecisionEngineRouter) r).getDecisionEngine();
    }

    @Override
    public void connectionUp(DTNHost thisHost, DTNHost peer) {
        double curr = SimClock.getTime();
        double last = lastContactTime.getOrDefault(peer, 0.0);
        double ict = curr - last;
        
        intercontactMap.put(peer, ict);
        lastContactTime.put(peer, curr);

        int count = contactcountMap.getOrDefault(peer, 0);
        contactcountMap.put(peer, count + 1);
        if (count + 1 > CONTACT_TRESHOLD) {
            friends.add(peer);
        }
    }

    @Override
    public boolean shouldSendMessageToHost(Message m, DTNHost thisHost, DTNHost peer) {

        // always send to destination
        if (peer == m.getTo()) {
            return true;
        }

        PPDecisionEngine other = getOtherDecisionEngine(peer);

        return other.peoplerank >= this.peoplerank;
    }

    @Override
    public void doExchangeForNewConnection(Connection con, DTNHost peer) {
        DTNHost thiHost = con.getOtherNode(peer);
        PPDecisionEngine other = getOtherDecisionEngine(peer);

        // 1. exchange info
        double otherRank = other.peoplerank;
        int otherDegree = other.degree;

        neighboorRanksMap.put(peer, otherRank);
        neighboorDegreesMap.put(peer, otherDegree);

        // 2. update PeopleRank
        double sum = 0;

        for (DTNHost n : friends) {
            double r = neighboorRanksMap.getOrDefault(n, 0.0);
            int deg = neighboorDegreesMap.getOrDefault(n, 1);
            sum += r / deg;
        }

        peoplerank = (1 - d) + d * sum;

    }

    @Override
    public boolean newMessage(Message m) {
      return true;
    }

    @Override
    public boolean isFinalDest(Message m, DTNHost aHost) {
         return m.getTo() == aHost;
    }


    @Override
    public boolean shouldSaveReceivedMessage(Message m, DTNHost thisHost) {
      return true;
    }

    @Override
    public boolean shouldDeleteSentMessage(Message m, DTNHost otherHost) {
       return false;
    }

    @Override
    public boolean shouldDeleteOldMessage(Message m, DTNHost hostReportingOld) {
       return false;
    }

    @Override
    public void update(DTNHost thisHost) {
        degree = friends.size();
    }

}