package com.camelgames.doomsdayserver;

import org.apache.mina.core.session.AbstractIoSession;
import org.apache.mina.core.session.IoEvent;
import org.apache.mina.core.session.IoSession;
import org.apache.mina.filter.executor.IoEventQueueHandler;
import org.apache.mina.filter.executor.OrderedThreadPoolExecutor;

import com.camelgames.doomsdayserver.service.LoggerService;

public class TcpIoEventQueueHandler implements IoEventQueueHandler {

    @Override
    public boolean accept(Object source, IoEvent event) {
        OrderedThreadPoolExecutor executor = (OrderedThreadPoolExecutor) source;
        IoSession session = event.getSession();
        if (session.isClosing() || !session.isConnected()) {
            ((AbstractIoSession) session).suspendRead();
            return false;
        }
        int queueSize = executor.getSessionTaskQueueSize(session);
        if (queueSize > 50000) {
            executor.clearSessionTaskQueue(session);
            session.close(true);
            ((AbstractIoSession) session).suspendRead();
            LoggerService.debug("session {} task queue error, size {}", session.getId(), queueSize);
            LoggerService.error("session {} task queue error, size {}", session.getId(), queueSize);
            return false;
        }
        return true;

    }

    @Override
    public void offered(Object source, IoEvent event) {

    }

    @Override
    public void polled(Object source, IoEvent event) {
        // TODO Auto-generated method stub

    }

}
