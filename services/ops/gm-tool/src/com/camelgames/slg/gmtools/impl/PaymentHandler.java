package com.camelgames.slg.gmtools.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang.StringUtils;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.UserAccount;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.GameUserService;
import com.camelgames.slg.gmtools.service.PaymentService;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;
import commontools.StringTool;

@RPCAnnotation
public class PaymentHandler {
    @RPCMethodAnnotation(name = "query_payment", params = "group_id;uid?;order_id?", auth = true)
    public List<Map> getPaymentRecord(int serverGroupId, long userId, String orderId) throws Exception {
        if (StringUtils.isEmpty(orderId)) {
            return PaymentService.instance.queryPaymentRecordByUserId(serverGroupId, userId);
        } else {
            return PaymentService.instance.queryPaymentRecordByOrderId(serverGroupId, orderId);
        }
    }

    @RPCMethodAnnotation(name = "query_all_payment_detail", params = "group_id;start_time;end_time?", auth = true)
    public List<Map> getAllPaymentRecordDetail(int serverGroupId, long startTime, long endTime) throws Exception {
        if (endTime == 0) {
            endTime = System.currentTimeMillis();
        }
        return PaymentService.instance.queryAllPaymentRecordDetail(serverGroupId, startTime, endTime);

    }

    @RPCMethodAnnotation(name = "query_all_payment", params = "group_id;start_time;end_time?", auth = true)
    public List<Map> getPaymentSummary(int serverGroupId, long startTime, long endTime) throws Exception {
        if (endTime == 0) {
            endTime = System.currentTimeMillis();
        }
        return PaymentService.instance.queryAllPaymentSummarry(serverGroupId, startTime, endTime);
    }

    @RPCMethodAnnotation(name = "manual_add_payment", params = "group_id;game_order_id;source_order_id;currency;amount;source;uid;server_id;gid?;p_index?", auth = true)
    public Map addPayment(int serverGroupId, String gameOrderId, String sourceOrderId, String currency, float amount, String source, long userId, int serverId, int gid, String pIndex) throws Exception {
        String url = WorkingGroupManager.instance.getGameServerUrl(serverGroupId, serverId);
        Map paramMap = new HashMap();
        String sign = PaymentService.instance.getPayResultSign(amount, source, sourceOrderId, gameOrderId);
        paramMap.put("game_order_id", gameOrderId);
        paramMap.put("source_order_id", sourceOrderId);
        // paramMap.put("currency", currency);
        paramMap.put("amount", amount);
        paramMap.put("source", source);
        String pgid=String.valueOf(gid);
        if(!StringUtils.isEmpty(pIndex)){
            pgid =pgid+pIndex.trim();
        }
        paramMap.put("gid", pgid);
        paramMap.put("server_id", serverId);
        paramMap.put("user_id", userId);
        paramMap.put("sign", sign);
        paramMap.put("token", GMToolServerProtocol.gmtool_token);
        String result = ServerUtility.call(url, "/api2/gmAddPayment", JsonUtils.toString(paramMap).getBytes());
        if (result != null) {
            Map resultMap = JsonUtils.fromStringToMap(result);
            if (resultMap.containsKey("succ") && (Boolean) resultMap.get("succ")) {
                if (resultMap.containsKey("status")) {
                    int status = Integer.parseInt(resultMap.get("status").toString());
                    if (status == 1) {
                        // /加log
                    }
                }

                return JsonUtils.fromStringToMap(result);
            } else {
                throw new Exception(" add payment error. call server result==" + result);
            }
        } else {
            throw new Exception(" add payment. call server result== null");
        }

    }

    @RPCMethodAnnotation(name = "action_query_user_unfinish_order", params = "group_id;server_id;uid", auth = true)
    public List<Map> getUserUnfinishOrder(int groupId, int serverId, long userId) throws Exception {
        return PaymentService.instance.getUserAllOrder(groupId, serverId, userId);
    }

    /**
     * 
     * name:前台请求与后台方法的映射关键字 params：前台将要传递的参数列表
     * */
    @RPCMethodAnnotation(name = "grant_unionGift", params = "group_id;uids;idGidAndLevel;")
    public Map sendMail(int groupId, String uids, String idGidAndLevel) throws Exception {
        System.out.println("==============>参数列表：\n groupId:" + groupId + "\n uids:" + uids + "\n idGidAndLevel:" + idGidAndLevel);
        Map resultMap = new HashMap();
        Map<String, List<Long>> errorMap = new HashMap<String, List<Long>>();
        List<Long> userIds = new ArrayList<Long>();
        String[] alids = StringUtils.split(uids, GMToolServerProtocol.joinSpliter);
        for (String id : alids) {
            if (!StringUtils.isEmpty(id)) {
                userIds.add(Long.parseLong(id));
            }
        }
        List<UserAccount> userList = GameUserService.instance.getUserAccount(groupId, userIds);
        Map<Integer, List<Long>> idMap = GameUserService.instance.getUserServers(userList);
        for (Entry<Integer, List<Long>> entry : idMap.entrySet()) {
            try {
                Map params = new HashMap();
                params.put("users", entry.getValue());
                params.put("gid", idGidAndLevel);
                String url = WorkingGroupManager.instance.getGameServerUrl(groupId, entry.getKey());
                String result = ServerUtility.call(url, "/api2/gmSendPaymentPackage", JsonUtils.toString(params).getBytes());
                Map rMap = JsonUtils.fromStringToMap(result);
                if (!rMap.containsKey("succ") || !(Boolean) rMap.get("succ")) {
                    throw new Exception("delete data from server error:" + result);
                } else {
                    LoggerService.debug("delete user message success,server=" + entry.getKey() + " users=" + JsonUtils.toString(entry.getValue()));
                }
            } catch (Exception e) {
                LoggerService.logError("delete user message error,server=" + entry.getKey() + " users=" + JsonUtils.toString(entry.getValue()), e);
                errorMap.put("s" + entry.getKey(), entry.getValue());
            }

        }

        if (!errorMap.isEmpty()) {
            resultMap.put("status", false);
            resultMap.put("failed", JsonUtils.toString(errorMap));
        } else {
            resultMap.put("status", true);
        }
        return resultMap;
    }

    @RPCMethodAnnotation(name = "import_refund_record", params = "group_id;import_file", auth = true)
    public boolean importRefundRecord(int groupId, String fileName) throws Exception {
        PaymentService.instance.importRefundRecord(groupId, fileName);
        return true;
    }

    @RPCMethodAnnotation(name = "query_refund_record", params = "group_id;start_time;end_time;status;user_ids;server_ids;timeType", auth = true)
    public List<Map> queryRefundRecord(int groupId, long startTime, long endTime, int status, String userIds, String serverIds,int timeType) throws Exception {
        List<Integer> serverIdList = StringTool.convertStringToList(serverIds, Integer.class);
        List<Long> userIdList = StringTool.convertStringToList(userIds, Long.class);
        return PaymentService.instance.queryRefundRecord(groupId, startTime, endTime, status, userIdList, serverIdList,timeType);
    }

    @RPCMethodAnnotation(name = "back_refund_record", params = "group_id;orderIds;preview", auth = true)
    public Map backRefundRecordMojo(int groupId, String orderIds, boolean preview) throws Exception {
        List<Integer> orderIdList = StringTool.convertStringToList(orderIds, Integer.class);

        List<Map> rList = PaymentService.instance.backRefundRecordMojo(groupId, orderIdList, preview);
        Map returnMap = new HashMap();
        returnMap.put("data", rList);
        return returnMap;
    }
    
    @RPCMethodAnnotation(name = "pass_refund_record", params = "group_id;orderIds", auth = true)
    public void passRefundRecordMojo(int groupId, String orderIds) throws Exception {
        List<Integer> orderIdList = StringTool.convertStringToList(orderIds, Integer.class);

         PaymentService.instance.passRefundRecordMojo(groupId, orderIdList);
    }
    
    
    @RPCMethodAnnotation(name = "test_auto_refund_record", params = "", auth = false)
    public void testAutoRefundRecord() throws Exception {
         Map[] mapData = PaymentService.instance.getBackResourceMail();
        // PaymentService.instance.autoCheckAndRefund();
    }
    

}
