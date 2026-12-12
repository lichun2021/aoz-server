package com.camelgames.doomsdayserver.log;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.ByteArrayResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.RPCCrossCommonResponseSync;
import com.camelgames.doomsdayserver.messagepack.messages.RPCCrossForward;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.conf.Conf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.rpc.RPCAction;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import org.apache.commons.lang.StringUtils;
import org.msgpack.type.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class IODebugLogger extends Thread {
    protected JdbcTemplate logJdbcTemplate;
    private boolean tableCreated = false;
    String tableName;
    LinkedBlockingQueue<IODebugItem> logQueue = new LinkedBlockingQueue<IODebugLogger.IODebugItem>();
    public static String create_table_sql = "CREATE TABLE IF NOT EXISTS `%s` (`id` bigint(20) NOT NULL AUTO_INCREMENT, `user_id` bigint(20) DEFAULT NULL,  " +
            "`action` varchar(100) CHARACTER SET utf8mb4 DEFAULT NULL,  `action_id` int(11) DEFAULT NULL,  `error_name` varchar(100) CHARACTER SET utf8mb4 DEFAULT NULL,  `error_id` int(11) DEFAULT NULL,  `io_type` tinyint(4) DEFAULT NULL,  `data` mediumtext CHARACTER SET utf8,  `create_time` datetime DEFAULT NULL, `create_time_mills` bigint(20) DEFAULT NULL, PRIMARY KEY (`id`),  KEY `user` (`user_id`,`create_time`),  KEY `timestamp` (`create_time_mills`)) ENGINE=InnoDB DEFAULT CHARSET=utf8;";

    public static IODebugLogger instance;

    private long lastClearTime = 0;

    final private static long CLEAR_INTERVAL = 8 * 3600 * 1000;

    public IODebugLogger() {
        instance = this;
        start();
    }

    public JdbcTemplate getLogJdbcTemplate() {
        return logJdbcTemplate;
    }

    public void setLogJdbcTemplate(JdbcTemplate logJdbcTemplate) {
        this.logJdbcTemplate = logJdbcTemplate;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getLogTableName() {
        return tableName;
    }

    void createLogTable() {
        try {
            String sql = String.format(create_table_sql, getLogTableName());
            logJdbcTemplate.execute(sql);

            this.tableCreated = true;
        } catch (Exception e) {
            LoggerService.error("create table {} happened error",getLogTableName(), e);
        }
    }

    public void log(long userId, MessageBase msg, long messageTime) {
        Assertion.isTrue(msg instanceof BaseRequestMessage || msg instanceof BaseResponseMessage, "msg type error! msg=%s", msg.getClass().getName());
        if (msg instanceof RPCCrossForward.Response || msg instanceof RPCCrossCommonResponseSync.Response) {
            //这个是在目标服务器转发的消息，不需要记录
            return;
        }
        if (userId == 0 && msg instanceof ByteArrayResponseMessage) { //用于服务器之间通讯的消息，不需要做调试记录
            return;
        }

        /*
        else if (msg instanceof ByteArrayResponseMessage) {
            byte[] data = ((ByteArrayResponseMessage) msg).getDataInternal();
            try {
                int action = MessageBase.parseAction(MyMessagePack.getInstance(), data);
                msg = MyMessagePack.getInstance().read(data, RequestProcessor.getInstance().getResponseClass(RPCAction.get(action)));
            } catch (Exception e) {
                LoggerService.error("error " + msg.toString(), e);
                return;
            }
        }
        */

        IODebugItem item = new IODebugItem();
        item.setUserId(userId);
        item.setCreateTime(new Date(messageTime));
        item.setMsg(msg);

        /*
        item.setIoType(msg instanceof BaseRequestMessage ? 0 : 1);
        item.setActionId(msg.getAction());
        RPCAction action = RPCAction.tryGet(msg.getAction());
        item.setAction(action != null ? action.toString() : "");
        
        if (msg instanceof BaseResponseMessage) {
            BaseResponseMessage response = (BaseResponseMessage) msg;
            item.setErrorId(response.error);
        } else {
            item.setErrorId(0);
        }
        if (item.getErrorId() > 0) {
            RPCErrorType errorType = RPCErrorType.tryGet(item.getErrorId());
            item.setErrorName(errorType != null ? errorType.toString() : "");
        } else {
            item.setErrorName("");
        }
        
        item.setData(getMsgString(msg));
        */
        //        boolean crossForwardSuccess = false;
        //        if (action != null && action == RPCAction.crossForward && (msg instanceof RPCCrossForward.Response)) {
        //            RPCCrossForward.Response crossForwardMsg = (RPCCrossForward.Response) msg;
        //            byte[] data = crossForwardMsg.responseData;
        //            try {
        //                RPCAction realAction = RPCAction.get(crossForwardMsg.action);
        //                ResponseMessage responseMessage = MyMessagePack.getInstance().read(data, RequestProcessor.getInstance().getResponseClass(realAction));
        //                item.setData(getMsgString(responseMessage));
        //                item.setAction(realAction.toString() + "_" + item.getAction());
        //                crossForwardSuccess = true;
        //            } catch (Exception e) {
        //            }
        //        }
        //        if (!crossForwardSuccess) {
        //            item.setData(getMsgString(msg));
        //        }
        this.logQueue.add(item);
    }

    private Entry getMsgpackEntry(Map m, String key) {
        key = '"' + key + '"';
        for (Object object : m.entrySet()) {
            Entry entry = (Entry) object;
            String entryKey = entry.getKey().toString();
            if (entryKey.equals(key)) {
                return entry;
            }
        }
        return null;
    }

    private Object getMsgpackValue(Map m, String key) {
        Entry entry = getMsgpackEntry(m, key);
        return entry != null ? entry.getValue() : null;
    }

    private boolean fillItem(IODebugItem item, MessageBase msg) {
        try {
            item.setIoType(msg instanceof BaseRequestMessage ? 0 : 1);
            Map msgData = null;
            if (msg instanceof ByteArrayResponseMessage) {
                byte[] data = ((ByteArrayResponseMessage) msg).getDataInternal();
                msgData = (Map) MyMessagePack.getInstance().read(data);
            } else {
                msgData = (Map) MyMessagePack.getInstance().unconvert(msg);
            }

            int actionId = 0;
            Object actionObject = getMsgpackValue(msgData, "action");
            if (actionObject != null) {
                actionId = Integer.parseInt(actionObject.toString());
            }
            item.setActionId(actionId);
            RPCAction action = RPCAction.tryGet(actionId);
            item.setAction(action != null ? action.toString() : "");

            int errorId = 0;
            Object errorIdObject = getMsgpackValue(msgData, "err");
            if (errorIdObject != null) {
                errorId = Integer.parseInt(errorIdObject.toString());
            }
            item.setErrorId(errorId);
            if (item.getErrorId() > 0) {
                RPCErrorType errorType = RPCErrorType.tryGet(item.getErrorId());
                item.setErrorName(errorType != null ? errorType.toString() : "");
            } else {
                item.setErrorName("");
            }

            item.setData(getMsgString2(msgData));

            return true;
        } catch (Exception e) {
            LoggerService.error("iodebug exception! msg=" + msg.toString(), e);
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    public List<IODebugItem> getIODebugItem(long userId, int count) {
        List<IODebugItem> items = logJdbcTemplate.query("select * from " + this.getLogTableName() + " where user_id=? order by create_time_mills desc limit 0, ?", new Object[] { userId, count },
                new RowMapper() {

                    @Override
                    public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
                        IODebugItem item = new IODebugItem();
                        item.setId(rs.getLong("id"));
                        item.setUserId(rs.getLong("user_id"));
                        item.setAction(rs.getString("action"));
                        item.setActionId(rs.getInt("action_id"));
                        item.setErrorName(rs.getString("error_name"));
                        item.setErrorId(rs.getInt("error_id"));
                        item.setIoType(rs.getInt("io_type"));
                        item.setCreateTime(new Date(rs.getLong("create_time_mills")));
                        item.setData(rs.getString("data"));
                        return item;
                    }
                });
        return items;
    }

    public void log(long userId, MessageBase msg) {
        log(userId, msg, System.currentTimeMillis());
    }

    /**
     * 把一个底层的msgpack 的map类型转成调试字符串，忽略各种不规范的Json输出
     * 
     * @param m
     * @return
     */
    private String getMsgString2(Map m) {
        //        Object commRespObject = this.getMsgpackValue(m, "commResp");
        //        if (commRespObject != null && commRespObject instanceof Map) {
        //            Map commRespMap = (Map) commRespObject;
        //            Entry entry = this.getMsgpackEntry(commRespMap, "conf");
        //            if (entry != null) {
        //                commRespMap.remove(entry.getKey());
        //            }
        //        }
        Map resultMap = (Map) GameUtility.transferToValidJsonValue("/", "/commResp/conf/", (Value) m);
        return JsonUtils.toString(resultMap);
    }

    private String getMsgString(MessageBase msg) {
        try {
            if (msg instanceof ResponseMessage) {
                ResponseMessage response = (ResponseMessage) msg;
                if (response.commonResponse != null && response.commonResponse.conf != null) { // 为了避免调试数据过大，需要去掉下发的配置信息
                    Conf conf = response.commonResponse.conf;
                    try {
                        response.commonResponse.conf = null;
                        return GameUtility.transferToValidJson(response);
                    } catch (Exception e) {
                        try {
                            GameUtility.saveMessageBase(msg, "logs/error_msg_" + Time.nowLong() + ".log");
                            LoggerService.error("get msg string error!case 1, msg class=" + msg.getClass().getName());
                        } catch (Exception e1) {
                            e1.printStackTrace();
                            LoggerService.error("get msg string error!case 2, msg class=" + msg.getClass().getName());
                        }
                        return msg.toString();
                    } finally {
                        response.commonResponse.conf = conf;
                    }
                } else {
                    return GameUtility.transferToValidJson(msg);
                }
            } else {
                return GameUtility.transferToValidJson(msg);
            }
        } catch (Exception e) {
            e.printStackTrace();
            LoggerService.error("get msg string error!case 3, msg class=" + msg.getClass().getName());
            return msg.toString();
        }

    }

    //    String createLogSql(long battleId, long userId, String action, MessageBase msg) {
    //        StringBuilder sb = new StringBuilder();
    //        sb.append("insert into ");
    //        sb.append(getLogTableName());
    //        sb.append("(battle_id,user_id, action, timestamp, data");
    //
    //        sb.append(") value(" + battleId + "," + userId + ",'" + action + "'," + Time.nowLong() + ",'" + msg.toString() + "'");
    //        sb.append(")");
    //        return sb.toString();
    //    }

    private void clearLog(long timestamp) {
        logJdbcTemplate.execute("delete from " + this.getLogTableName() + " where create_time_mills < " + timestamp);
        LoggerService.debug("clear io debug log before " + new Date(timestamp));
    }

    public void run() {
        while (true) {
            try {
                IODebugItem item = logQueue.poll(1, TimeUnit.SECONDS);
                if (item == null) {
                    continue;
                }
                if (!fillItem(item, item.getMsg())) {
                    continue;
                }
                if (!this.tableCreated) {
                    createLogTable();
                }
                long currentTime = System.currentTimeMillis();
                if (currentTime - this.lastClearTime > CLEAR_INTERVAL) {
                    clearLog(currentTime - CLEAR_INTERVAL);
                    this.lastClearTime = currentTime;
                }

                logJdbcTemplate.update("INSERT INTO " + this.getLogTableName()
                        + " (`user_id`,`action`,`action_id`,`error_name`,`error_id`,`io_type`,`data`,`create_time`,`create_time_mills`) values (?, ?, ? , ? , ? , ? , ? ,?,?);", new Object[] {
                                item.getUserId(), item.getAction(), item.getActionId(), item.getErrorName(), item.getErrorId(), item.getIoType(),
                                item.getEncoderData(), item.getCreateTime(),
                        item.getCreateTime().getTime() });
            } catch (Exception e) {
                LoggerService.error("add log error", e);
            }
        }
    }

    public static class IODebugItem {
        private long userId;
        private String action;
        private int actionId;
        private String errorName;
        private int errorId;
        private int ioType;
        private String data;
        private Date createTime;
        private long id;
        private MessageBase msg;

        public long getUserId() {
            return userId;
        }

        public void setUserId(long userId) {
            this.userId = userId;
        }

        public String getAction() {
            return action;
        }

        public void setAction(String action) {
            this.action = action;
        }

        public int getActionId() {
            return actionId;
        }

        public void setActionId(int actionId) {
            this.actionId = actionId;
        }

        public String getErrorName() {
            return errorName;
        }

        public void setErrorName(String errorName) {
            this.errorName = errorName;
        }

        public int getErrorId() {
            return errorId;
        }

        public void setErrorId(int errorId) {
            this.errorId = errorId;
        }

        public int getIoType() {
            return ioType;
        }

        public void setIoType(int ioType) {
            this.ioType = ioType;
        }

        public String getData() {
            return data;
        }

        //mysql的标准utf-8字符集不支持类似emoji的字符（需要utf-8mb4),入库的时候需要做特殊处理
        public String getEncoderData() {
            try {
                return URLEncoder.encode(this.data, "utf-8");
            } catch (Exception e) {
                return data;
            }
        }

        public void setData(String data) {
            try {
                this.data = data;
                if (!StringUtils.isEmpty(data) && !data.startsWith("{")) {
                    this.data = URLDecoder.decode(this.data, "utf-8");
                }
            } catch (Exception e) {
            }
        }

        public Date getCreateTime() {
            return createTime;
        }

        public void setCreateTime(Date createTime) {
            this.createTime = createTime;
        }

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public MessageBase getMsg() {
            return msg;
        }

        public void setMsg(MessageBase msg) {
            this.msg = msg;
        }

    }
}
