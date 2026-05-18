/* 
 * Copyright 2010 Aalto University, ComNet
 * Released under GPLv3. See LICENSE.txt for details. 
 */
package routing;

import core.Settings;

import java.util.Collection;

import core.Message;

import routing.RoutingDecisionEngine;
/**
 * Epidemic message router with drop-oldest buffer and only single transferring
 * connections at a time.
 */
public class EpidemicSoalGPTRouter extends ActiveRouter {

    /**
     * Constructor. Creates a new message router based on the settings in
     * the given Settings object.
     * 
     * @param s The settings object
     */
    public EpidemicSoalGPTRouter(Settings s) {
        super(s);
        // TODO: read&use epidemic router specific settings (if any)
    }

    /**
     * Copy constructor.
     * 
     * @param r The router prototype where setting values are copied from
     */
    protected EpidemicSoalGPTRouter(EpidemicSoalGPTRouter r) {
        super(r);  
    }
    
    @Override   
    public void update() {
        super.update();
        if (isTransferring() || !canStartTransfer()) {
            return; // transferring, don't try other connections yet
        }

        // Try first the messages that can be delivered to final recipient
        if (exchangeDeliverableMessages() != null) {
            return; // started a transfer, don't try others (yet)
        }

        // then try any/all message to any/all connection
        this.tryAllMessagesToAllConnections();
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
			else if ((oldest.getHopCount() < m.getHopCount()) || (oldest.getTtl() < m.getTtl())||(oldest.getSize() < m.getSize()) ) {
				oldest = m;
			}
		}
		
		return oldest;
    }

    @Override
    public EpidemicSoalGPTRouter replicate() {
        return new EpidemicSoalGPTRouter(this);
    }

}