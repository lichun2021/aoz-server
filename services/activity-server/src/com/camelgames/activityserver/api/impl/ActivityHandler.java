package com.camelgames.activityserver.api.impl;

import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.activityserver.GameError;
import com.camelgames.activityserver.api.JSONRequestContext;
import com.camelgames.activityserver.bean.ActivationCode;
import com.camelgames.activityserver.bean.ChargeMobileRecord;
import com.camelgames.activityserver.bean.UserAccount;
import com.camelgames.activityserver.bean.UserActivationCode;
import com.camelgames.activityserver.configs.ActivationCodeConfManager;
import com.camelgames.activityserver.configs.ActivationCodeTypeConf;
import com.camelgames.activityserver.configs.ErrorConstants;
import com.camelgames.activityserver.configs.UQMobileConfManager;
import com.camelgames.activityserver.service.ActivationCodeService;
import com.camelgames.activityserver.service.ChargeActivityService;
import com.camelgames.activityserver.service.LoggerService;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.MD5;

@RPCAnnotation(internal = true, internalToken = "actnode1234")
public class ActivityHandler {
    @RPCMethodAnnotation(name = "check_status", params = "", auth = false)
    public void checkStatus(JSONRequestContext context) {
        return;
    }

    /**
     * 
     * @return <br>
     *         code_type: int 激活码批次id
     */
    // http://localhost/activity_node/check_code?id=1&code=123123123123&server_id=1&level=14&create_time=123123
    @RPCMethodAnnotation(name = "check_code", params = "code;id;server_id;level;create_time;channel?", auth = true)
    public Map useActivationCode(JSONRequestContext context, String code, long userId, int serverId, int userLevel, long createTime, String channel) {
        String actCode = code.toLowerCase().trim();
        // 验证code的合法性
        if (!ActivationCodeService.instance.checkCodeValid(actCode)) {
            throw new GameError(ErrorConstants.error_code_invalid, "uid:" + userId + ",serverId:" + serverId + ",code:" + actCode);

        }
        ActivationCode codeBean = ActivationCodeService.instance.getCode(actCode);
        if (codeBean == null) {
            throw new GameError(ErrorConstants.error_code_invalid, "uid:" + userId + ",serverId:" + serverId + ",code:" + actCode);
        }

        if (!codeBean.isValid()) {
            throw new GameError(ErrorConstants.error_code_invalid, "code is used uid:" + userId + ",serverId:" + serverId + ",code:" + actCode + " ");
        }
        // 等级,channel,创建时间,serverId 有效性检查
        ActivationCodeTypeConf conf = ActivationCodeConfManager.instance.getConfByType(codeBean.getCodeType());
        if (conf == null) {
            throw new GameError(ErrorConstants.error_code_invalid, "codeConf is null code:" + actCode + " , codeType:" + codeBean.getCodeType());
        }

        if (!conf.isValid()) {
            throw new GameError(ErrorConstants.error_code_invalid, "codeConf is invalid code:" + actCode + " , codeType:" + codeBean.getCodeType());
        }

        channel = channel != null ? channel.trim() : channel;
        if (conf.hasChannel() && !conf.isInChannel(channel)) {
            throw new GameError(ErrorConstants.error_code_invalid, "codeConf:" + conf.getCodeType() + ",channel:" + JsonUtils.toString(conf.getChannel()) + ",channelParam:" + channel);
        }
        if (StringUtils.equals("taiqi", channel) && conf.hasSubChannel()) {
            UserAccount user = ActivationCodeService.instance.getUserAccount(userId);
            if (user == null || !conf.isInSubChannel(user.getBindChannel())) {
                throw new GameError(ErrorConstants.error_code_invalid, "codeConf:" + conf.getCodeType() + ",channel:" + JsonUtils.toString(conf.getSubChannel()) + ",channelParam:" + channel);
            }
        }
        if (!conf.hasServerId(serverId)) {
            throw new GameError(ErrorConstants.error_code_invalid, "codeConf:" + conf.getCodeType() + ",serverId:" + conf.getServers() + ",serverIdParam:" + serverId);
        }

        UserActivationCode userCode = ActivationCodeService.instance.getUserCode(userId, conf);
        int useCount = userCode.getCount();
        int serialNum = conf.getSerise();
        if (serialNum != ActivationCodeConfManager.taiwan_sell_code) {
            if (conf.getExchangeCount() <= useCount) {
                throw new GameError(ErrorConstants.error_code_count, "codeConf:" + conf.getCodeType() + ",exchangeCount:" + conf.getExchangeCount() + ",countParam:" + useCount);
            }
        } else {
            LoggerService.debug("code:" + actCode + ",codeType:" + conf.getCodeType() + ",serise:" + conf.getSerise() + ",userId:" + userId);
        }

        if (conf.getCreateMinTime() > createTime || createTime > conf.getCreateMaxTime()) {
            throw new GameError(ErrorConstants.error_code_create_time, "codeConf is invalid conf:" + conf.getCodeType() + ", minCreateTime:" + conf.getCreateMinTime() + ",maxCreateTime:"
                    + conf.getCreateMaxTime() + ",uCreateTime:" + createTime);
        }

        int uesrViewLevel = userLevel + 1;
        if (conf.getUserMaxLevel() < uesrViewLevel || conf.getUserMinLevel() > uesrViewLevel) {
            throw new GameError(ErrorConstants.error_code_level, "codeConf:" + conf.getCodeType() + ",maxLevel:" + conf.getUserMaxLevel() + ",minLevel:" + conf.getUserMinLevel() + ",uLevel:"
                    + userLevel);
        }

        ActivationCodeService.instance.useCode(codeBean);
        ActivationCodeService.instance.addUserCodeCount(userCode, codeBean);
        LoggerService.debug("use code succes:" + code + ",codeType:" + codeBean.getCodeType() + ",useCount:" + userCode.getCount() + ",uid:" + userCode.getUserId() + ",id:" + userCode.getId()
                + ",params:" + JsonUtils.toString(context.getHttpParams()));
        Map retMap = new HashMap();
        retMap.put("code_type", codeBean.getCodeType());
        retMap.put("serise", conf.getSerise());
        retMap.put("rewards", JsonUtils.toString(conf.getRewards()));
        return retMap;
    }

    @RPCMethodAnnotation(name = "test_mobile_order", params = "mobile;amount;channel_trans_id;returnUrl;orderSource?;", auth = true)
    public Map testMobileOrder(JSONRequestContext context, String mobile, int amount, String channelTransId, String returnUrl, String orderSource) {
        Map retMap = UQMobileConfManager.callOrder(mobile, amount, channelTransId, returnUrl);
        return retMap;
    }

    @RPCMethodAnnotation(name = "charge_re_order", params = "userId;activityId;subType", auth = true)
    public Map chargeReorder(JSONRequestContext context, long userId, int activityId, int subtype) {
        Map ret = new HashMap();
        String message = "";
        ChargeMobileRecord record = ChargeActivityService.instance.findMobileRecord(userId, activityId, subtype);
        if (record == null) {
            message = "找不到补单记录";
        } else if (record.getStatus() == ChargeMobileRecord.STATUS_FINISHED) {
            message = " 已经收到了充值到账的回执";
        } else {
            Map m = UQMobileConfManager.queryOrder(record.getMobile(), record.getTransId());
            int status = Integer.parseInt(m.get("status").toString());
            if (status == 2000) {
                LoggerService.debug("update order status to finish!id=" + record.getId() + ", userId=" + userId + ",activityId=" + activityId + ",subtype=" + subtype);
                ChargeActivityService.instance.updateMobileRecordStatus(record.getId(), ChargeMobileRecord.STATUS_FINISHED);
                message = "确认收到了订单回执，数据库状态已经修改!";
            } else if (status == 1008 || status == 2003) {// 客户端订单号不存在或者订单不存在，只有在这两种情况下才进行补单操作
                UQMobileConfManager.callOrder(record.getMobile(), record.getAmount(), record.getTransId(), null);
                message = "已经进行了补单操作, 请等待一段时间再查询";
            } else {
                message = "查询订单返回结果不符合补单操作要求，结果为=" + JsonUtils.toString(m);
            }
        }
        ret.put("message", message);
        return ret;
    }

    @RPCMethodAnnotation(name = "uq_callback", params = "resource;mobile;amount;channel_trans_id;trans_id;reStatus;sign;", returnRaw = true, auth = false)
    public String refreshMysteryItems(JSONRequestContext context, String resource, String mobile, int amount, String channelTransId, String transId, String reStatus, String sign) {
        StringBuilder sb = new StringBuilder();
        sb.append(resource);
        sb.append(mobile);
        sb.append(amount);
        sb.append(channelTransId);
        sb.append(transId);
        sb.append(reStatus);
        sb.append(UQMobileConfManager.uq_access_key);
        String md5str = MD5.Encoder(sb.toString());
        LoggerService.debug("uq_callback params:" + JsonUtils.toString(context.getHttpParams()));
        if (sign == null) {
            LoggerService.logError("sign is null", new RuntimeException());
            return "{\"result\":\"Error\"}";
        }

        if (!md5str.equalsIgnoreCase(sign)) {
            LoggerService.logError("sign:" + sign + ",md5Sign:" + md5str + ",orgString:" + sb.toString(), new RuntimeException());
            return "{\"result\":\"Error\"}";
        }
        String[] parts = channelTransId.split("_");
        long id = Long.parseLong(parts[0]);
        ChargeActivityService.instance.updateMobileRecordStatus(id, ChargeMobileRecord.STATUS_FINISHED);
        return "{\"result\":\"OK\"}";
    }
}
