package com.camelgames.doomsdayserver.sso.service.proxy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.apache.mina.core.service.IoHandler;
import org.apache.mina.core.session.IdleStatus;
import org.apache.mina.core.session.IoSession;

import com.camelgames.doomsdayserver.sso.service.LoggerService;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.messages.internalrpc.RPCCheckServerStatus;

public class ProxyTcpHandler implements IoHandler {
    public static ProxyTcpHandler instance = new ProxyTcpHandler();
    ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    /**
     * 每个周期发送了定时检查消息的session列表，如果收到正确回答会被移除
     * 需要注意针对sessions和removeList的操作需要用锁保证操作的原子性
     */
    List<IoSession> sessions = Collections.synchronizedList(new ArrayList<IoSession>());
    /**
     * 本周期检查完毕需要删除的session列表
     */
    List<IoSession> removeList = Collections.synchronizedList(new ArrayList<IoSession>());

    public ProxyTcpHandler() {
        executor.scheduleWithFixedDelay(new Runnable() {
            @Override
            public void run() {
                update();
            }

        }, 0, 1000, TimeUnit.MILLISECONDS);
    }

    @Override
    public void sessionCreated(IoSession session) throws Exception {
        LoggerService.debug("create proxy session {}", session);

    }

    @Override
    public void sessionOpened(IoSession session) throws Exception {

    }

    @Override
    public void sessionClosed(IoSession session) throws Exception {
        LoggerService.debug("close proxy session {}", session);
        ProxyItem proxyItem = (ProxyItem) session.getAttribute("proxy");
        if (proxyItem != null) {
            proxyItem.setTcpProxyOk(false);
            LoggerService.debug("session closed host {} port {} session {} ", proxyItem.getIp(), proxyItem.getPort(), session);
            synchronized (this) {
                removeList.add(session);
            }
        }
    }

    @Override
    public void sessionIdle(IoSession session, IdleStatus status) throws Exception {

    }

    @Override
    public void exceptionCaught(IoSession session, Throwable cause) throws Exception {
        LoggerService.error("session error " + session.toString(), cause);
    }

    @Override
    public void messageReceived(IoSession session, Object message) throws Exception {
        try {
            byte[] data = (byte[]) message;
            RPCCheckServerStatus.Response response = MyMessagePack.getInstance().read(data, RPCCheckServerStatus.Response.class);
            ProxyItem proxyItem = (ProxyItem) session.getAttribute("proxy");
            if (proxyItem != null) {
                proxyItem.setTcpProxyOk(response.statusOK);
                LoggerService.debug("check proxy host {} port {} session {} success", proxyItem.getIp(), proxyItem.getPort(), session);
                synchronized (this) {
                    removeList.add(session);
                }
            }
        } catch (Exception e) {
            LoggerService.error("proxy handler receive error data", e.getMessage());
        }
    }

    @Override
    public void messageSent(IoSession session, Object message) throws Exception {

    }

    @Override
    public void inputClosed(IoSession session) throws Exception {

    }

    public void checkSession(ProxyItem proxyItem) {
        IoSession ioSession = proxyItem.getProxyIoSession();
        ioSession.setAttribute("proxy", proxyItem);
        ioSession.setAttribute("time", System.currentTimeMillis());
        RPCCheckServerStatus.Request message = new RPCCheckServerStatus.Request();
        ioSession.write(message);
        sessions.add(ioSession);
        LoggerService.debug("checkSession add session {} to sessions!", ioSession);
    }

    private void update() {
        try {
            if (sessions.size() == 0 && removeList.size() == 0) {
                return;
            }
            synchronized (this) {
                sessions.removeAll(removeList); //可以把已经有返回的先去掉，避免状态被错误设置为false
                removeList.clear();

                for (int i = 0; i < sessions.size(); i++) {
                    IoSession session = sessions.get(i);
                    Long time = (Long) session.getAttribute("time");
                    ProxyItem proxyItem = (ProxyItem) session.getAttribute("proxy");

                    if (time != null && time < System.currentTimeMillis() - 6000) {
                        removeList.add(session);
                        proxyItem.setTcpProxyOk(false);
                        LoggerService.debug("session timeout host {} port {} session {} ", proxyItem.getIp(), proxyItem.getPort(), session);
                    }
                }

                //下面的操作只有在锁操作的情况下才安全，否则有并发报错或者逻辑错误(在clear之前有新的元素加入,导致session没有正确remove)
                sessions.removeAll(removeList);
                removeList.clear();
            }
        } catch (Exception e) {
            LoggerService.error("ProxyHandler update error!", e);
        }
    }
}
