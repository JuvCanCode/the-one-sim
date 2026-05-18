package report;

import java.util.*;

import core.*;
import routing.*;
import routing.community.CentralityDetectionEngine;

public class GlobalDegreeCentrality24HReport extends Report {

    public GlobalDegreeCentrality24HReport() {
        init();
    }

    @Override
    public void done() {

        List<DTNHost> nodes = SimScenario.getInstance().getHosts();

        Map<DTNHost, int[]> data = new LinkedHashMap<>();
        int maxLen = 0;

        
        for (DTNHost h : nodes) {

            MessageRouter r = h.getRouter();

            if (!(r instanceof DecisionEngineRouter))
                continue;

            RoutingDecisionEngine de =
                    ((DecisionEngineRouter) r).getDecisionEngine();

            if (!(de instanceof CentralityDetectionEngine))
                continue;

            int[] values =
                    ((CentralityDetectionEngine) de).getArrayCentrality();

            data.put(h, values);
            maxLen = Math.max(maxLen, values.length);
        }

       
        for (Map.Entry<DTNHost, int[]> entry : data.entrySet()) {

            StringBuilder sb = new StringBuilder();
            sb.append(entry.getKey());

            int[] arr = entry.getValue();

            for (int i = 0; i < maxLen; i++) {
                if (i < arr.length) {
                    sb.append("\t").append(arr[i]);
                } else {
                    sb.append("\t0");
                }
            }

            write(sb.toString());
        }

        super.done();
    }
}