package com.camelgames.slg.gmtools.service;

import java.io.File;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.StorageService;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.UserAccount;
import com.camelgames.slg.gmtools.bean.configs.ConstantsSql;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.report.Stat1;
import com.camelgames.slg.gmtools.thread.AutoRefundRecord;
import com.camelgames.slg.gmtools.thread.ScheduleEventManager;
import com.camelgames.tools.FileUtils;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.MD5;
import com.camelgames.tools.ServerUtility;
import commontools.StringTool;

public class PaymentService {

    public static PaymentService instance;
    JdbcTemplate jdbcTemplate;
    private ScheduleEventManager scheduleEventManager;

    public PaymentService() {
        instance = this;
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void init() {
        if (Constants.isMainManager()) {
            AutoRefundRecord newRecord = new AutoRefundRecord();
            newRecord.setStartTime(System.currentTimeMillis() + 120 * 1000);
            ScheduleEventManager.instance.submitOnCommit(newRecord);
        }

    }

    public List<Map> queryPaymentRecordByUserId(int workingGroupId, long userId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupPaymentDbTemplate(workingGroupId);
        List<Map> paymentRecords = (List<Map>) jdbcTemplate.query(ConstantsSql.query_slg_payment_by_user, new Object[] { userId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> records = new ArrayList();
                while (rs.next()) {
                    Map record = processRowToPaymentRecord(rs);

                    records.add(record);
                }
                return records;
            }
        });
        return paymentRecords;
    }

    private Map processRowToPaymentRecord(ResultSet rs) throws SQLException {
        Map record = new HashMap();
        record.put("id", rs.getLong("id"));
        record.put("server_id", rs.getInt("server_id"));
        record.put("payment_channel", rs.getString("payment_channel"));
        record.put("source_order_id", rs.getString("source_order_id"));
        record.put("game_order_id", rs.getString("game_order_id"));
        record.put("amount", rs.getFloat("amount"));
        record.put("mojo", rs.getInt("mojo"));
        record.put("free_mojo", rs.getInt("free_mojo"));
        record.put("total_mojo", rs.getInt("total_mojo"));
        record.put("create_time", rs.getLong("create_time"));
        record.put("user_id", rs.getLong("user_id"));

        record.put("user_name", rs.getString("user_name"));
        record.put("level", rs.getInt("level"));
        record.put("city_level", rs.getInt("city_level"));
        record.put("country_code", rs.getString("country_code"));
        record.put("user_channel", rs.getString("user_channel"));
        record.put("rewards", rs.getString("rewards"));
        record.put("gid", rs.getInt("gid"));
        record.put("source", rs.getString("source"));
        record.put("total_free_mojo", rs.getInt("total_free_mojo"));
        return record;
    }

    public List<Map> queryPaymentRecordByOrderId(int workingGroupId, String orderId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupPaymentDbTemplate(workingGroupId);
        List<Map> paymentRecords = (List<Map>) jdbcTemplate.query(ConstantsSql.query_slg_payment_by_order, new Object[] { orderId, orderId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> records = new ArrayList();
                while (rs.next()) {
                    Map record = processRowToPaymentRecord(rs);
                    records.add(record);
                }
                return records;
            }
        });
        return paymentRecords;
    }

    public List<Map> queryAllPaymentRecordDetail(int workingGroupId, long startTime, long endTime) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupPaymentDbTemplate(workingGroupId);
        List<Map> paymentRecords = (List<Map>) jdbcTemplate.query(ConstantsSql.get_all_payment_record_detail, new Object[] { startTime, endTime }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> records = new ArrayList();
                while (rs.next()) {
                    Map record = new HashMap();
                    record.put(GMToolServerProtocol.server_name, rs.getString(1));
                    record.put(GMToolServerProtocol.source_order_id, rs.getString(2));
                    record.put(GMToolServerProtocol.user_id, rs.getLong(3));
                    record.put(GMToolServerProtocol.source, rs.getString(4));
                    record.put(GMToolServerProtocol.amount, rs.getFloat(5));
                    record.put(GMToolServerProtocol.mojo, rs.getInt(6));
                    record.put(GMToolServerProtocol.free_mojo, rs.getInt(7));
                    record.put(GMToolServerProtocol.time, rs.getLong(8));
                    record.put(GMToolServerProtocol.currency, rs.getString(9));
                    record.put(GMToolServerProtocol.original_amount, rs.getFloat(10));
                    record.put(GMToolServerProtocol.server_id, rs.getInt(11));
                    record.put(GMToolServerProtocol.channel, rs.getString(12));
                    record.put(GMToolServerProtocol.user_name, rs.getString(13));
                    record.put(GMToolServerProtocol.level, rs.getInt(14));
                    record.put(GMToolServerProtocol.country_code, rs.getString(15));
                    record.put(GMToolServerProtocol.mojo_total, rs.getInt(16));
                    record.put(GMToolServerProtocol.free_mojo_total, rs.getInt(17));
                    records.add(record);
                }
                return records;
            }
        });
        return paymentRecords;
    }

    public List<Map> queryAllPaymentSummarry(int workingGroupId, long startTime, long endTime) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupPaymentDbTemplate(workingGroupId);
        List<Map> paymentRecords = (List<Map>) jdbcTemplate.query(ConstantsSql.get_all_payment_summary, new Object[] { startTime, endTime, startTime, endTime, startTime, endTime },
                new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<Map> records = new ArrayList();
                        while (rs.next()) {
                            Map record = new HashMap();
                            record.put(GMToolServerProtocol.server_id, rs.getString(1));
                            record.put(GMToolServerProtocol.source, rs.getString(2));
                            record.put(GMToolServerProtocol.paid_user_count, rs.getInt(3));
                            record.put(GMToolServerProtocol.order_count, rs.getInt(4));
                            record.put(GMToolServerProtocol.amount, rs.getFloat(5));
                            records.add(record);
                        }
                        return records;
                    }
                });
        return paymentRecords;
    }

    public String getPayResultSign(float currencyAmount, String source, String sourceOrderId, String gameOrderId) {
        String key = "scfoodforthought";
        BigDecimal b = new BigDecimal(currencyAmount);
        float amount = b.setScale(2, BigDecimal.ROUND_HALF_UP).floatValue();
        String signResult = MD5.Encoder(String.valueOf(amount) + source + sourceOrderId + gameOrderId + key);
        return signResult;
    }

    public List<Map> getUserAllOrder(int groupId, int serverId, long userId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getGameServerDataDbTemplate(groupId, serverId);
        List<Map> orders = (List<Map>) jdbcTemplate.query("select u.name,p.* from payment_order p,user_info u where u.id =p.user_id and u.id=? order by p.create_time desc", new Object[] { userId },
                new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<Map> orders = new ArrayList();
                        while (rs.next()) {
                            Map order = new HashMap();
                            order.put("act_name", rs.getString("act_name"));
                            order.put(GMToolServerProtocol.user_id, rs.getLong("user_id"));
                            order.put(GMToolServerProtocol.name, rs.getString("name"));
                            order.put(GMToolServerProtocol.gid, rs.getLong("gid"));
                            order.put(GMToolServerProtocol.game_order_id, rs.getString("order_id"));
                            order.put(GMToolServerProtocol.channel, rs.getString("payment_channel"));
                            order.put(GMToolServerProtocol.time, rs.getLong("create_time"));
                            order.put(GMToolServerProtocol.source, rs.getString("source"));
                            order.put(GMToolServerProtocol.source_order_id, rs.getString("source_order_id"));
                            order.put(GMToolServerProtocol.status, rs.getLong("status"));
                            order.put("ammount", rs.getFloat("ammount"));
                            orders.add(order);
                        }
                        return orders;
                    }
                });
        return orders;
    }

    public int importRefundRecord(int workingGroupId, String randomFileName) throws Exception {

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupPaymentDbTemplate(workingGroupId);
        int count = 0;
        if (!StringUtils.isEmpty(randomFileName)) {
            String path = Constants.getFileUploadPath() + File.separator + randomFileName;
            String[] sList = FileUtils.readAllLines(path);
            for (String line : sList) {

                if (!StringUtils.isEmpty(line) && !StringUtils.isEmpty(line.trim())) {
                    if (!isRefundRecord(workingGroupId, line.trim())) {
                        jdbcTemplate.update("insert into refund_record (source_order_id) values (?) ", new Object[] { line.trim() });
                        count++;
                    }
                }
            }

        }
        return count;

    }

    // status 0 未处理，1已处理，2暂不处理
    public List<Map> queryRefundRecord(int workingGroupId, long startTime, long endTime, int status, List<Long> userIds, List<Integer> serverIds, int timeType) throws Exception {
        String field = "time";
        if (timeType == 1) {
            field = "sr.create_time";
        } else if (timeType == 2) {
            field = "time";
        } else if (timeType == 3) {
            field = "refund.record_refund_time";
            startTime = startTime / 1000;
            endTime = endTime / 1000;
        }

        String sql = "select refund.id rid,refund.status,refund.total_mojo_value,refund.time,refund.record_refund_time,refund.data_input,refund.refund_source, sr.* from refund_record refund,success_record sr where refund.source_order_id =sr.source_order_id and "
                + field + ">=? and " + field + "<=? and refund.status=? ";
        if (userIds.size() > 0) {
            String userIdStr = StringTool.convertListToString(userIds);
            sql = sql + " and sr.user_id in (" + userIdStr + ") ";
        }
        if (serverIds.size() > 0) {
            String serverIdStr = StringTool.convertListToString(serverIds);
            sql = sql + " and sr.server_id in (" + serverIdStr + ") ";
        }
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupPaymentDbTemplate(workingGroupId);
        List<Map> orders = (List<Map>) jdbcTemplate.query(sql, new Object[] { startTime, endTime, status }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> orders = new ArrayList();
                while (rs.next()) {
                    Map order = fromRefundRecordToMap(rs);
                    orders.add(order);
                }
                return orders;
            }
        });
        return orders;
    }

    public List<Map> getRefundRecord(int workingGroupId, String order) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupPaymentDbTemplate(workingGroupId);
        List<Map> orders = (List<Map>) jdbcTemplate
                .query("select refund.id rid,refund.status,refund.total_mojo_value,refund.time,refund.data_input,refund.time,refund.record_refund_time,refund.refund_source, sr.* from refund_record refund,success_record sr where refund.source_order_id =sr.source_order_id  and  refund.source_order_id=? limit 500",
                        new Object[] { order }, new ResultSetExtractor() {
                            @Override
                            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                                List<Map> orders = new ArrayList();
                                while (rs.next()) {
                                    Map order = fromRefundRecordToMap(rs);
                                    orders.add(order);
                                }
                                return orders;
                            }
                        });
        return orders;
    }

    private Map fromRefundRecordToMap(ResultSet rs) throws SQLException {
        Map order = new HashMap();
        order.put("id", rs.getLong("rid"));
        order.put("source_order_id", rs.getString("source_order_id"));
        order.put("game_order_id", rs.getString("game_order_id"));
        order.put(GMToolServerProtocol.name, rs.getString("user_name"));
        order.put("user_id", rs.getLong("user_id"));
        order.put("user_name", rs.getString("user_name"));
        order.put("server_id", rs.getInt("server_id"));
        order.put("create_time", rs.getLong("create_time"));
        order.put("amount", rs.getFloat("amount"));
        order.put("mojo", rs.getInt("mojo"));
        order.put("free_mojo", rs.getInt("free_mojo"));
        order.put("total_mojo", rs.getInt("total_mojo"));
        order.put("item_mojo", rs.getInt("item_mojo"));
        order.put("status", rs.getInt("status"));
        order.put("total_mojo_value", rs.getInt("total_mojo_value"));
        order.put("refund_source", rs.getInt("refund_source"));
        Long refundTime = rs.getLong("record_refund_time");
        order.put("record_refund_time", refundTime == null ? 0 : refundTime);
        order.put("time", rs.getLong("time"));
        order.put("data_input", rs.getString("data_input"));

        return order;
    }

    public List<Map> backRefundRecordMojo(int workingGroupId, List<Integer> orderIds, boolean preview) throws Exception {
        List<Map> rList = new ArrayList<Map>();

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupPaymentDbTemplate(workingGroupId);
        if (orderIds.size() > 0) {

            String orderIdStr = StringTool.convertListToString(orderIds);
            List<Map> orders = (List<Map>) jdbcTemplate
                    .query("select refund.id rid,refund.status,refund.total_mojo_value,refund.time,refund.data_input,refund.time,refund.record_refund_time,refund.refund_source, sr.* from refund_record refund,success_record sr where refund.source_order_id =sr.source_order_id and refund.status=0 and refund.id in ("
                            + orderIdStr + ") ", new Object[] {}, new ResultSetExtractor() {
                        @Override
                        public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                            List<Map> orders = new ArrayList();
                            while (rs.next()) {
                                Map order = fromRefundRecordToMap(rs);
                                orders.add(order);
                            }
                            return orders;
                        }
                    });
            if (orders.size() > 0) {
                Map<Long, List<Map>> backMojoMap = new HashMap<Long, List<Map>>();
                for (Map map : orders) {
                    long userId = (Long) map.get("user_id");
                    if (backMojoMap.containsKey(userId)) {
                        backMojoMap.get(userId).add(map);
                    } else {
                        List<Map> list = new ArrayList<Map>();
                        list.add(map);
                        backMojoMap.put(userId, list);
                    }

                }
                for (Long userId : backMojoMap.keySet()) {
                    Map resultMap = new HashMap();
                    UserAccount account = GameUserService.instance.getUserAccount(workingGroupId, userId);
                    if (account == null) {
                        resultMap.put("id", userId);
                        resultMap.put("result", "account is null");
                        rList.add(resultMap);
                        continue;
                    }
                    List<Map> orderList = backMojoMap.get(userId);
                    int mojo = 0;
                    String orderStr = "";
                    for (Map map : orderList) {
                        int status = (Integer) map.get("status");
                        if (status != 2) {
                            mojo = mojo + (Integer) map.get("mojo") + (Integer) map.get("item_mojo") + (Integer) map.get("free_mojo");
                            orderStr = orderStr + (orderStr.length() == 0 ? (String) map.get("source_order_id") : "," + (String) map.get("source_order_id"));
                        }

                    }
                    if (mojo < 0) {
                        resultMap.put("id", account.getId());
                        resultMap.put("result", "error mojo count <0 or > integer max value");
                        rList.add(resultMap);
                        continue;
                    }
                    try {
                        String resultMessage = buyMojoBack(workingGroupId, account.getServerId(), account.getId(), orderStr, mojo, preview);
                        LoggerService.debug("checkPayReward success,user=" + account.getId() + " result=" + resultMessage);
                        resultMap.put("id", account.getId());
                        resultMap.put("result", resultMessage);
                        rList.add(resultMap);

                        // Map result =
                        // JsonUtils.fromStringToMap(resultMessage);

                        if (!preview && resultMessage != null) {
                            for (Map map : orderList) {
                                int status = (Integer) map.get("status");
                                if (status != 2) {
                                    jdbcTemplate.update("update refund_record set total_mojo_value=?,time = ?, data_input=?, status=? where id=?", new Object[] { mojo, System.currentTimeMillis(),
                                            resultMessage, 1, map.get("id") });
                                }
                                checkCityLevelAndBanUser(workingGroupId, userId, account.getServerId(),resultMessage, JsonUtils.toString(orderList));

                            }
                        }
                    } catch (Exception e) {
                        LoggerService.logError("checkPayReward error,server=" + account.getServerId() + "user=" + account.getId(), e);
                        resultMap.put("id", account.getId());
                        resultMap.put("result", e.getMessage());
                        rList.add(resultMap);
                    }

                }

            }
        }

        return rList;
    }

    public void passRefundRecordMojo(int workingGroupId, List<Integer> orderIds) throws Exception {

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupPaymentDbTemplate(workingGroupId);
        if (orderIds.size() > 0) {
            String orderIdStr = StringTool.convertListToString(orderIds);
            jdbcTemplate.update("update refund_record set time = ?, status=? where id in (" + orderIdStr + ")", new Object[] { System.currentTimeMillis(), 2 });

        }

    }

    public Map[] getBackResourceMail() throws Exception {
        Map mailMap = MailService.instance.getTemplate(12);

        if (mailMap != null && mailMap.get("mail_data") != null) {
            Map titleMap = new HashMap();
            Map contentMap = new HashMap();
            List rDdata = JsonUtils.fromStringToList((String) mailMap.get("mail_data"));
            for (Object obj : rDdata) {
                Map m = (Map) obj;
                titleMap.put(m.get("language"), m.get("title"));
                contentMap.put(m.get("language"), m.get("description"));
            }
            return new Map[] { titleMap, contentMap };
        }
        return null;
    }

    public String buyMojoBack(int groupId, int serverId, long userId, String sourceOrderId, int mojo, boolean preview) throws Exception {
        Map[] mailData = getBackResourceMail();

        Map<String, Object> param = new HashMap<String, Object>();
        param.put("uid", userId);
        param.put("source_order", sourceOrderId);
        if (mailData != null) {
            // param.put("tm", mailData[0]);
            // param.put("cm", mailData[1]);
        }
        // List<Integer> reward = new ArrayList<Integer>();
        // reward.add(67174411);
        // reward.add(0);
        // reward.add(mojo);
        param.put("rws", new Integer[] { 67174411, 0, mojo });
        param.put("token", GMToolServerProtocol.gmtool_token);
        param.put("preview", preview);
        String url = WorkingGroupManager.instance.getGameServerUrl(groupId, serverId);
        String result = ServerUtility.call(url, "/api2/gmDeleteBuyResource", JsonUtils.toString(param).getBytes());
        LoggerService.debug("checkPayReward query from {} param={} result:{}", (url + "/api2/gmDeleteBuyMojoPreview"), JsonUtils.toString(param), result);
        if (!StringUtils.isEmpty(result)) {
            Map map = JsonUtils.fromStringToMap(result);
            if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {
                if (mailData != null && !preview) {
                    tmpSendBackMojoMail(serverId, url, mailData[0], mailData[1], userId);
                }
                return (String) map.get("result");
            } else {
                LoggerService.logError("checkBuyMojoBack error, serverid={} userId={} result:{}", new Object[] { serverId, userId, result });
                throw new Exception("checkBuyMojoBack error, serverid=" + serverId + " userId=" + userId + " result:" + result);
            }
        } else {
            LoggerService.logError("checkBuyMojoBack error, serverid={} userId={} result is null", new Object[] { serverId, userId });

            throw new Exception("checkBuyMojoBack error, serverid=" + serverId + " userId=" + userId + " result is null");
        }
    }

    private Map fromSuccessRecoredResultToMap(ResultSet rs) throws SQLException {
        Map order = new HashMap();
        order.put("id", rs.getLong("id"));
        order.put("source_order_id", rs.getString("source_order_id"));
        order.put("game_order_id", rs.getString("game_order_id"));
        order.put("user_id", rs.getLong("user_id"));
        order.put("user_name", rs.getString("user_name"));
        order.put("server_id", rs.getInt("server_id"));
        order.put("create_time", rs.getLong("create_time"));
        order.put("amount", rs.getFloat("amount"));
        order.put("mojo", rs.getInt("mojo"));
        order.put("free_mojo", rs.getInt("free_mojo"));
        order.put("total_mojo", rs.getInt("total_mojo"));
        order.put("item_mojo", rs.getInt("item_mojo"));
        order.put("total_free_mojo", rs.getInt("total_free_mojo"));
        order.put("source", rs.getString("source"));
        order.put("refund", rs.getInt("refund"));
        order.put("refund_time", rs.getInt("refund_time"));

        return order;

    }

    public boolean isRefundRecord(int workingGroupId, String sourceOrder) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupPaymentDbTemplate(workingGroupId);
        Long id = (Long) jdbcTemplate.query("select id  from refund_record where source_order_id=?", new Object[] { sourceOrder }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                if (rs.next()) {
                    return rs.getLong("id");
                }
                return 0l;
            }
        });
        return id > 0;
    }

    public List<Map> getGoogleRefundRecordByTime(int workingGroupId, int time) throws Exception {
        JdbcTemplate jdbcTemplate = CustomQueryGroupManager.instance.getPaymentServerDbTemplate();
        String sql = "select * from success_record sr where (payment_channel='camel_google' or payment_channel= 'camel_google_arab' or payment_channel= 'camel_google_zhaoz' or payment_channel= 'camel_onestore' )and sr.refund>0 and refund_time>? ";
        // sql =
        // "select * from success_record sr where payment_channel='camel_google' and sr.refund>0 and refund_time>?  and user_id=8344439 and id< 8882538";
        List<Map> orders = (List<Map>) jdbcTemplate.query(sql, new Object[] { time }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> orders = new ArrayList();
                while (rs.next()) {
                    Map order = fromSuccessRecoredResultToMap(rs);
                    orders.add(order);
                }
                return orders;
            }
        });
        return orders;
    }

    public int getMaxRefundTime(int workingGroupId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupPaymentDbTemplate(workingGroupId);
        Integer maxTime = (Integer) jdbcTemplate.query("select max(record_refund_time) as time from refund_record sr ", new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                if (rs.next()) {
                    return rs.getInt("time");
                }
                return 0;
            }
        });
        return maxTime;
    }

    public void autoCheckAndRefund() throws Exception {
        int maxTime = this.getMaxRefundTime(Stat1.working_root_id);
        long startTime = System.currentTimeMillis();
        LoggerService.debug("auto refund record start get success recordList ");
        List<Map> recordList = getGoogleRefundRecordByTime(Stat1.working_root_id, maxTime);
        LoggerService.debug("auto refund record end get success recordList size=" + recordList.size() + " time=" + (System.currentTimeMillis() - startTime));

        backAutoRefundRecordMojo(Stat1.working_root_id, recordList, false);
    }

    public List<Map> backAutoRefundRecordMojo(int workingGroupId, List<Map> orders, boolean preview) throws Exception {
        List<Map> rList = new ArrayList<Map>();

        JdbcTemplate ssoJdbcTemplate = WorkingGroupManager.instance.getWorkingGroupPaymentDbTemplate(workingGroupId);

        if (orders.size() > 0) {
            Map<Long, List<Map>> backMojoMap = new HashMap<Long, List<Map>>();
            for (Map map : orders) {
                long userId = (Long) map.get("user_id");
                boolean isExist = (Boolean) ssoJdbcTemplate.query("select count(*) c from refund_record sr where sr.source_order_id=? ", new Object[] { map.get("source_order_id") },
                        new ResultSetExtractor() {
                            @Override
                            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                                if (rs.next()) {
                                    return rs.getInt("c") > 0;
                                }
                                return false;
                            }
                        });
                if (isExist) {
                    LoggerService.debug("auto refund record back the order=" + map.get("source_order_id") + " is already back");
                    continue;
                }
                if (backMojoMap.containsKey(userId)) {
                    backMojoMap.get(userId).add(map);
                } else {
                    List<Map> list = new ArrayList<Map>();
                    list.add(map);
                    backMojoMap.put(userId, list);
                }

            }
            for (Long userId : backMojoMap.keySet()) {
                Map resultMap = new HashMap();
                UserAccount account = GameUserService.instance.getUserAccount(workingGroupId, userId);
                if (account == null) {
                    resultMap.put("id", userId);
                    resultMap.put("result", "account is null");
                    rList.add(resultMap);
                    continue;
                }
                List<Map> orderList = backMojoMap.get(userId);
                int mojo = 0;
                String orderStr = "";
                for (Map map : orderList) {
                    mojo = mojo + (Integer) map.get("mojo") + (Integer) map.get("item_mojo") + (Integer) map.get("free_mojo");
                    orderStr = orderStr + (orderStr.length() == 0 ? (String) map.get("source_order_id") : "," + (String) map.get("source_order_id"));
                }
                if (mojo < 0) {
                    resultMap.put("id", account.getId());
                    resultMap.put("result", "error mojo count <0 or > integer max value");
                    rList.add(resultMap);
                    continue;
                }
                try {
                    String resultMessage = buyMojoBack(workingGroupId, account.getServerId(), account.getId(), orderStr, mojo, preview);
                    LoggerService.debug("auto refund record checkPayReward success,user=" + account.getId() + " result=" + resultMessage);
                    resultMap.put("id", account.getId());
                    resultMap.put("result", resultMessage);
                    rList.add(resultMap);

                    // Map result =
                    // JsonUtils.fromStringToMap(resultMessage);
                    if (!preview) {
                        int status = 0;
                        if (resultMessage != null) {
                            status = 1;
                        }
                        for (Map map : orderList) {
                            ssoJdbcTemplate.update(
                                    "insert into refund_record (`source_order_id`,`total_mojo_value`,`time`,`record_refund_time`,`refund_source`,`status`,`data_input`) values (?,?,?,?,?,?,?)",
                                    new Object[] { map.get("source_order_id"), mojo, System.currentTimeMillis(), map.get("refund_time"), 1, status, resultMessage });
                            LoggerService
                                    .debug("auto refund record success sql:insert into refund_record (`source_order_id`,`total_mojo_value`,`time`,`record_refund_time`,`refund_source`,`status`,`data_input`) values ({},{},{},{},{},{},{}) ",
                                            map.get("source_order_id"), mojo, System.currentTimeMillis() / 1000, map.get("refund_time"), 1, status, resultMessage);
                            
                        }
                    //    checkCityLevelAndBanUser(workingGroupId, userId, account.getServerId(),resultMessage, JsonUtils.toString(orderList));
                    }

                } catch (Exception e) {
                    LoggerService.logError(" auto refund record checkPayReward error,server=" + account.getServerId() + "user=" + account.getId(), e);
                    resultMap.put("id", account.getId());
                    resultMap.put("result", e.getMessage());
                    rList.add(resultMap);
                }

            }

        }

        return rList;
    }
    private void checkCityLevelAndBanUser(int workingGroupId, long user_id, int serverId,String deleteResourceMessage,String orders){
       try{
        int newCityLevel = -1;
        if(deleteResourceMessage.contains("gmDeleteBuyResource") && deleteResourceMessage.contains("16842755")){
            String[] resourceStr = deleteResourceMessage.split("gmDeleteBuyResource");
            for(String res:resourceStr){
                if(res.contains("buildingId") && res.contains("new_level") && res.contains("gid:16842755")){
                    String[] buildingLevel= res.split("new_level:");
                    if(buildingLevel.length>1){
                        try{
                            newCityLevel =  Integer.parseInt(buildingLevel[1].trim());
                        }catch(Exception e){
                            LoggerService.logError(" auto refund record gmDeleteResource get new city level error,result=" + deleteResourceMessage, e);
                          
                        }
                    }
                }
                
            }
        }
       
        if(newCityLevel>=0 && newCityLevel<1){
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(Constants.getDefaultWorkingGroup());            
            jdbcTemplate.update("delete from ban_user where ban_type =? and user_id=? and ban_chat_type=? and id>0", new Object[] { 0, user_id, -1 });
            
            String sql = "insert into ban_user (`ban_type`,`user_id`,`ban_chat_type`, `end_time`, `server_id`, `time` ) " + "value (?,?,?,?,?,?)";
            jdbcTemplate.update(sql, new Object[] { 0, user_id, -1, 0, serverId, System.currentTimeMillis() / 1000 });
            StorageService.instance.addBanAndUnBanUserOperateLog("system", "ban", 0, "refund order", System.currentTimeMillis()/1000, "user_id", user_id+"", serverId,
                    -1, true, 0);

            
            
        }
       }catch(Exception e){
          LoggerService.logError("refund order  checkCityLevelAndBanUser error,user_id="+user_id+" orders="+orders, e);
       }
    }
    public ScheduleEventManager getScheduleEventManager() {
        return scheduleEventManager;
    }

    public void setScheduleEventManager(ScheduleEventManager scheduleEventManager) {
        this.scheduleEventManager = scheduleEventManager;
    }

    public void tmpSendBackMojoMail(int serverId, String url, Map titleMap, Map contentMap, long userId) {
        if(titleMap==null || titleMap.size()<= 1|| contentMap==null || contentMap.size()<= 1){
            return;
        }
        try {
            Map<String, Object> param = new HashMap<String, Object>();
            param.put("uids", new Long[] { userId });
            param.put("et", 0);
            param.put("s", 0);
            param.put("lp", false);

            param.put("tm", titleMap);
            param.put("cm", contentMap);
            param.put("mt", 100);
            param.put("token", GMToolServerProtocol.gmtool_token);

            String result = ServerUtility.call(url, "/api2/gmSendMail", JsonUtils.toString(param).getBytes());
            LoggerService.debug("query from {} param={} result:{}", (url + "/api2/gmSendMail"), JsonUtils.toString(param), result);
            if (result != null) {
                Map map = JsonUtils.fromStringToMap(result);
                if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {
                    LoggerService.debug("auto refund record  send mail success, serverid={} userIds={} ", serverId, userId );

                } else {
                    LoggerService.logError("auto refund record  send mail error, serverid={} userIds={} result:result", new Object[] { serverId, userId });
                }
            } else {
                LoggerService.logError("auto refund record  send mail error, serverid={} userIds={} result is null", new Object[] { serverId, userId });

            }
        } catch (Exception e) {
            LoggerService.logError("auto refund record  send mail error, serverid=" + serverId + " userIds=" + userId + " result is null", e);

        }

    }

    public static void main(String[] args) {
        String deleteResourceMessage="gmDeleteBuyResource user:24958394  cost: 3110000gmDeleteBuyResource current:{67174403:184610,67174405:0,67174407:0,67174409:169521,67174411:195}cost resource : {67174403:184610,67174405:0,67174407:0,67174409:169521,67174411:195} gmDeleteBuyResource user:24958394  buildingId:294980  gid:16908299  old_level:5  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:203329  gid:16842767  old_level:7  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:294983  gid:16908299  old_level:5  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:203589  gid:16842757  old_level:5  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:205380  gid:16908297  old_level:5  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:205572  gid:16908291  old_level:6  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:203730  gid:16908291  old_level:5  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:205466  gid:16908291  old_level:5  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:205273  gid:16908297  old_level:5  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:206627  gid:16842770  old_level:3  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:203367  gid:16842761  old_level:6  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:203494  gid:16908297  old_level:6  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:205862  gid:16842765  old_level:6  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:294946  gid:16908299  old_level:5  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:205291  gid:16908297  old_level:5  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:205548  gid:16908291  old_level:5  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:295275  gid:16908301  old_level:5  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:205235  gid:16908297  old_level:5  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:294965  gid:16908299  old_level:5  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:205361  gid:16908297  old_level:5  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:205425  gid:16908291  old_level:5  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:294960  gid:16908299  old_level:5  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:204789  gid:16842761  old_level:5  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:294962  gid:16908299  old_level:5  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:295282  gid:16908301  old_level:5  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:203323  gid:16842769  old_level:7  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:205499  gid:16908291  old_level:5  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:203322  gid:16842755  old_level:7  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:204730  gid:16842759  old_level:5  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:295288  gid:16908301  old_level:2  new_level:1\r\n gmDeleteBuyResource user:24958394  buildingId:203324  gid:16842773  old_level:7  new_level:1\r\n ";
        int newCityLevel =-1;
        if(deleteResourceMessage.contains("gmDeleteBuyResource") && deleteResourceMessage.contains("16842755")){
            String[] resourceStr = deleteResourceMessage.split("gmDeleteBuyResource");
            for(String res:resourceStr){
                if(res.contains("buildingId") && res.contains("new_level") && res.contains("gid:16842755")){
                    String[] buildingLevel= res.split("new_level:");
                    if(buildingLevel.length>1){
                        try{
                            newCityLevel =  Integer.parseInt(buildingLevel[1].trim());
                        }catch(Exception e){
                        //    LoggerService.logError(" auto refund record gmDeleteResource get new city level error,result=" + deleteResourceMessage, e);
                          e.printStackTrace();
                        }
                    }
                }
                
            }
        }
        System.out.println(newCityLevel);
      /*  Map<String, Object> param = new HashMap<String, Object>();
        param.put("uid", 970);
        param.put("source_order", "test");
        // List<Integer> reward = new ArrayList<Integer>();
        // reward.add(67174411);
        // reward.add(0);
        // reward.add(mojo);
        param.put("rws", new Integer[] { 67174411, 0, 10000 });
        param.put("token", GMToolServerProtocol.gmtool_token);
        param.put("preview", true);

        String result = ServerUtility.call("127.0.0.1:9721", "/api2/gmDeleteBuyResource", JsonUtils.toString(param).getBytes());
        System.out.print(result);
*/
    }
}
