package com.camelgames.crossmineserver.service;

import java.io.IOException;
import java.text.MessageFormat;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang.StringUtils;

import com.camelgames.crossmineserver.GameStorageManager;
import com.camelgames.crossmineserver.schedule.ReSendMessageEvent;
import com.camelgames.crossmineserver.schedule.RemoveOldMessageEvent;
import com.camelgames.crossmineserver.schedule.ServerOnlineEvent;
import com.camelgames.crossmineserver.world.WorldCrossMineMessage;
import com.camelgames.doomsdayserver.crossmine.bean.CrossMineServerMsgLog;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public class CrossMineMessageService {

    public static CrossMineMessageService instance;

    protected GameStorageManager storageManager;

    protected JdbcDBTool dbTool;

    protected JdbcDBTool crossMineReadDbTool;

    private static final long[] retryIntervals = new long[] { 2 * Time.Minute, 5 * Time.Minute, 5 * Time.Minute, 10 * Time.Minute, 10 * Time.Minute,
            30 * Time.Minute };

    private ScheduledExecutorService scheduleExecutor = Executors.newSingleThreadScheduledExecutor();

    public CrossMineMessageService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public JdbcDBTool getCrossMineReadDbTool() {
        return crossMineReadDbTool;
    }

    public void setCrossMineReadDbTool(JdbcDBTool crossMineReadDbTool) {
        this.crossMineReadDbTool = crossMineReadDbTool;
    }

    public void onBootstrap() {
        scheduleExecutor.scheduleAtFixedRate(new ReSendMessageEvent(), 2, 2, TimeUnit.MINUTES);
        scheduleExecutor.scheduleAtFixedRate(new RemoveOldMessageEvent(), 1, 60, TimeUnit.MINUTES);
    }

    public void addMessageLog(int serverId, CrossResponseMessage message) {
        if (StringUtils.isEmpty(message.msgUUID)) {
            return;
        }
        CrossMineServerMsgLog log = new CrossMineServerMsgLog();
        try {
            byte[] data = MyMessagePack.getInstance().write(message);
            log.setMsgData(data);
        } catch (Exception e) {
            CrossMineLoggerService.error("can not write message to data! message=" + message.toString(), e);
            return;
        }
        log.setMsgUUID(message.msgUUID);
        log.setUserId(message.userId);
        log.setServerId(serverId);
        log.setStatus(0);
        log.setCreateTime(Time.nowLong());
        log.setResponseTime(0);
        log.setRetryCount(0);
        setRetryInterval(log);
        log.setMsgClassName(message.getClass().getName());
        this.dbTool.save(log);
    }

    private void setRetryInterval(CrossMineServerMsgLog log) {
        if (log.getRetryCount() < retryIntervals.length) {
            log.setNextRetryTime(Time.nowLong() + retryIntervals[log.getRetryCount()]);
        } else {
            log.setNextRetryTime(0);
        }
    }

    public void reSendMessage(List<Integer> serverIds) {
        int processCount = 1000;
        CrossMineLoggerService.debug("start resend message server={}", JsonUtils.toString(serverIds));
        String sql = MessageFormat.format(
                "select * from {0} where status=0 and server_id in ({1}) and next_retry_time>0 and next_retry_time < ? order by id limit {2}",
                CrossMineServerMsgLog.EntryTableName, StringUtils.join(serverIds, ","), new Integer(processCount).toString());
        List<CrossMineServerMsgLog> logs = this.crossMineReadDbTool.getList(sql, new Object[] { Time.nowLong() }, CrossMineServerMsgLog.class);
        if (logs.size() > 0) {
            for (CrossMineServerMsgLog log : logs) {
                try {
                    ServerConnection serverConnection = ServerConnectionManager.instance.getServerConnection(log.getServerId());
                    if (serverConnection == null || !serverConnection.isOnline()) {
                        CrossMineLoggerService.error("can not resend message! server={} is not available!", log.getServerId());
                    } else {
                        CrossResponseMessage responseMessage = parseMessage(log.getMsgClassName(), log.getMsgData());
                        if (responseMessage == null) {
                            CrossMineLoggerService.error("parse message error! id={}, className={}", log.getId(), log.getMsgClassName());
                        } else {
                            WorldCrossMineMessage message = new WorldCrossMineMessage(log.getServerId(), responseMessage);
                            ServerConnectionManager.instance.commitToSend(message);
                            CrossMineLoggerService.debug("resend message to user! user={}, serverId={}, msg={}", log.getUserId(), log.getServerId(),
                                    responseMessage.toString());
                        }
                    }
                } catch (Exception e) {
                    CrossMineLoggerService.error("resend message error! log id=" + log.getId() + " messageClassName=" + log.getMsgClassName(), e);
                }
                log.setRetryCount(log.getRetryCount() + 1);
                setRetryInterval(log);
                //直接的storageManager的update实现对byte[]的支持不是很好
                this.dbTool.executeUpdate("update " + CrossMineServerMsgLog.EntryTableName + " set retry_count=?, next_retry_time=? where id=?",
                        new Object[] { log.getRetryCount(), log.getNextRetryTime(), log.getId() });
            }
        }
        CrossMineLoggerService.debug("finish resend message server={}, message size={}", JsonUtils.toString(serverIds), logs.size());
    }

    public void removeOldMessage(List<Integer> serverIds) {
        String sql = MessageFormat.format("delete from {0} where status=1 and server_id in ({1}) and create_time < {2}", CrossMineServerMsgLog.EntryTableName,
                StringUtils.join(serverIds, ","), new Long(Time.nowLong() - 3 * Time.Day).toString());
        int count = this.dbTool.executeUpdate(sql, new Object[] {});
        CrossMineLoggerService.debug("remove {} message , server {}", count, JsonUtils.toString(serverIds));
    }

    @SuppressWarnings("rawtypes")
    private ConcurrentHashMap<String, Class> classNameMap = new ConcurrentHashMap<String, Class>();

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private CrossResponseMessage parseMessage(String msgClassName, byte[] msgData) throws ClassNotFoundException, IOException {
        Class classObject = classNameMap.get(msgClassName);
        if (classObject == null) {
            classObject = Class.forName(msgClassName);
            classNameMap.put(msgClassName, classObject);
        }
        return (CrossResponseMessage) MyMessagePack.getInstance().read(msgData, classObject);
    }

    public void addOnlineServer(int serverId) {
        //服务器连接上以后，自动发送需要重发的消息
        this.scheduleExecutor.schedule(new ServerOnlineEvent(serverId), 15, TimeUnit.SECONDS);
    }

}
