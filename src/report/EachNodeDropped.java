package report;

import java.util.Map;
import core.DTNHost;
import core.Message;
import core.MessageListener;

public class EachNodeDropped extends Report implements MessageListener {

    private Map<DTNHost, Integer> drEachNode;

    private int nrofDropped;
    private int nrofRemoved;
    private int nrofAborted;
    private int nrofEachDl;
    
    

    public EachNodeDropped() {
        init();
    }

    @Override
    protected void init() {
        super.init();
        this.drEachNode = new java.util.HashMap<DTNHost, Integer>();
        this.nrofDropped = 0;
        this.nrofRemoved = 0;
        this.nrofAborted = 0;
    }

    public void messageDeleted(Message m, DTNHost where, boolean dropped) {
        if (isWarmupID(m.getId())) {
            return;
        }

        if (dropped) {
            
            
            this.nrofDropped = drEachNode.getOrDefault(where,nrofEachDl);
            drEachNode.put(where, this.nrofEachDl++);
        } else {
          this.nrofRemoved++;
        }
       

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
        super.done();
        for(Map.Entry<DTNHost, Integer> entry : drEachNode.entrySet()) {
            System.out.println("Host: " + entry.getKey()+ ", Dropped Messages: " + entry.getValue());
        }
    }

  
   
}
