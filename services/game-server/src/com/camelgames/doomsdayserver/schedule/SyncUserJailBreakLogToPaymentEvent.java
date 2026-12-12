package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.PaymentType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.PaymentOrder;
import com.camelgames.doomsdayserver.bean.UserDevice;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserJailBreakLog;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.UserCityCodeService;
import com.camelgames.doomsdayserver.service.UserDeviceService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.messages.internalrpc.RPCPaymentUserAOZCoinLog;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.camelgames.tools.checkout.Base64;
import org.apache.commons.lang.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class SyncUserJailBreakLogToPaymentEvent extends ScheduleEvent {
    @Override
    public void exec() {
        if (! Bootstrap.isStarted()) {
            return;
        }
        List<UserJailBreakLog> logs = GameStorageManager.getInstance().getDbTool().queryList("select * from " + UserJailBreakLog.EntryTableName + " where sync_state=false limit 20",
                UserJailBreakLog.class, new Object[] {});
        if (logs.isEmpty()) {
            return;
        }

        try {
            RPCPaymentUserAOZCoinLog.Request req = new RPCPaymentUserAOZCoinLog.Request();
            req.jailBreakList = logs.stream().map(l -> l.toView()).collect(Collectors.toList());
            RPCPaymentUserAOZCoinLog.Response resp = PaymentService.instance.callPaymentServer(req, RPCPaymentUserAOZCoinLog.Response.class);
            if (resp.status == 1) {
                List<Long> ids = logs.stream().map(l -> l.getId()).collect(Collectors.toList());

                GameStorageManager.getInstance().getDbTool().executeUpdate("update " + UserJailBreakLog.EntryTableName + " set sync_state=true where id in (" + GameUtility.convertListToString(ids)
                        + ")", new Object[] {});
            }
        } catch (Exception exp) {

        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    private static boolean inJailBreak(String sourceOrderId) {
        return PaymentService.instance.getDbTool().getJdbcTemplate().queryForInt("select  count(1) from " + UserJailBreakLog.EntryTableName + " where source_order_id='" + sourceOrderId + "'",
                new Object[] {}) > 0;
    }

    /**
     * WAO-12614 ios防代充封禁加强 https://www.teambition.com/task/64632218359d7844ed65a210
     *
     * 客户端收到999后,会向ios确认订单完成
     */
    public static boolean inJailBreak(UserInfo user, String sourceOrderId, PaymentOrder order, String receipt, String productId, String uuid) {
        // WAO-12614 ios防代充封禁加强 https://www.teambition.com/task/64632218359d7844ed65a210
        // 客户端收到999后,会向ios确认订单完成
        boolean inJailBreak = false;
        if (ValveManager.instance.getJailBreak().stream().anyMatch(l -> l.trim().equalsIgnoreCase("AlwaysCheckJailBreak"))) {
            inJailBreak = inJailBreak(sourceOrderId);
            if (inJailBreak) {
                return true;
            }
        }

        if (ValveManager.instance.getJailBreak().stream().anyMatch(l -> l.trim().equalsIgnoreCase(user.getDeviceModel().trim()))) {
            inJailBreak = inJailBreak(sourceOrderId);
            if (inJailBreak) {
                return true;
            }
            if (ValveManager.instance.getTrustDeviceTime() > 0) {
                UserInfoExt ext = AccountExtService.instance.findById(UserInfoExt.class, user.getId());

                UserDevice userDevice = UserDeviceService.instance.findUserDevice(user.getId());
                if (userDevice != null && !StringUtils.equals(userDevice.getRegisterDevice(), ext.getCurrentDeviceId()) && !userDevice.isTrustDevice(ext.getCurrentDeviceId())
                        && !UserDeviceService.instance.isInTrustDevicePool(user.getId(), ext.getCurrentDeviceId()) && ! UserCityCodeService.instance.checkTrustCity(user.getId())
                        && !UserCityCodeService.instance.isInTrustCityCodePool(user.getId())) {
                    inJailBreak = order.getPaymentType() == PaymentType.aozCoin;
                    if (inJailBreak) {
                        UserJailBreakLog jailBreak = new UserJailBreakLog();
                        jailBreak.setUserId(user.getId());
                        jailBreak.setGid(order.getGid());
                        jailBreak.setCreateTime(Time.nowLong());
                        jailBreak.setSourceOrderId(sourceOrderId);
                        jailBreak.setGameOrderId(order.getOrderId());
                        jailBreak.setReceipt(receipt);
                        jailBreak.setProductId(productId);
                        jailBreak.setServerId(ConstantConfig.server_id);
                        jailBreak.setUuidStr(UUID.randomUUID().toString().replace("-", ""));
                        jailBreak.setSyncState(false);
                        jailBreak.setDeviceId(ext.getCurrentDeviceId());
                        jailBreak.setUuid(uuid != null ? uuid : "");
                        PaymentService.instance.getDbTool().save(jailBreak);

                        return true;
                    }
                }
            }
        }
        return false;
    }


    public static void main(String[] args) {
        String receipt =
                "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";
        Map<Object, Object> receiptMap = parseReceipt(receipt);
        System.out.println(receiptMap);
    }

    private static Map<Object, Object> parseReceipt(String receipt) {
        Map<Object, Object> payInfoMap = null;
        try {
            Map receiptMap = JsonUtils.fromStringToMap(receipt.replaceAll("\"[\\s]*=", "\" :").replace(";", ","));
            System.out.println(receiptMap);
            String payInfoBase64 = (String) receiptMap.get("purchase-info");
            String payInfoStr = new String(Base64.decode(payInfoBase64.getBytes("utf-8")), "utf-8");
            payInfoMap = JsonUtils.fromStringToMap(payInfoStr.replaceAll("\"[\\s]*=", "\" :").replace(";", ","));
        } catch (Exception exp) {

        }
        return payInfoMap;
    }
}
