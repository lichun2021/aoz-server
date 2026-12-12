package com.camelgames.doomsdayserver.idcard.rpc.impl;

import com.camelgames.doomsdayserver.idcard.bean.IdentityAuth;
import com.camelgames.doomsdayserver.idcard.rpc.RequestContext;
import com.camelgames.doomsdayserver.idcard.service.IdCardService;
import com.camelgames.doomsdayserver.idcard.service.ReqManager;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.messages.internalrpc.RPCCheckStatus;
import com.camelgames.messages.internalrpc.RPCIdCardBindToIdSvr;
import com.camelgames.messages.internalrpc.RPCIdCardVNBindToIdSvr;
import com.camelgames.messages.internalrpc.RPCIdCardVNCreateLogToIdSvr;
import com.camelgames.messages.internalrpc.RPCIdCardVNLoginLogToIdSvr;
import com.camelgames.messages.internalrpc.RPCSSOCheckUserIdCardStatus;
import com.google.common.base.Strings;

@RPCAnnotation
public class IdCardHandler {

    @RPCMethodAnnotation
    public RPCIdCardBindToIdSvr.Response idCardBindIdentity(RequestContext context,
            RPCIdCardBindToIdSvr.Request request) throws Exception {
        IdentityAuth idcard = IdCardService.instance.bindUserIdCard(request.userId, request.name.trim(), request.cardNumber.trim(),
                request.loginDeviceId, request.bindServerId, request.game);

        RPCIdCardBindToIdSvr.Response resp = new RPCIdCardBindToIdSvr.Response();
        if (idcard != null) {
            resp.status = idcard.getPassStatus();
            resp.pi = idcard.getPi();
        } else {
            resp.status = IdentityAuth.status_none;
            resp.pi = "";
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCCheckStatus.Response checkServerStatus(RequestContext content, RPCCheckStatus.Request request) {
        RPCCheckStatus.Response resp = new RPCCheckStatus.Response();
        resp.statusOK = true;
        resp.project = "aoz";
        return resp;
    }
    
    
    @RPCMethodAnnotation
    public RPCSSOCheckUserIdCardStatus.Response checkIdCardStatus(RequestContext content, RPCSSOCheckUserIdCardStatus.Request request) {
        RPCSSOCheckUserIdCardStatus.Response resp = new RPCSSOCheckUserIdCardStatus.Response();
        if (request.clearAlert != null && request.clearAlert == 1) {
            // 清理线上告警内存数据
            // http://121.40.56.38/api2/ssoCheckUserIdCardStatus?clear_alert=1
            // http://47.97.216.32/api2/ssoCheckUserIdCardStatus?clear_alert=1
            IdCardService.idcardOnline.clearAlert();
        }
        // 线上报server down查询的原始地址
        // http://121.40.56.38/api2/ssoCheckUserIdCardStatus
        // http://47.97.216.32/api2/ssoCheckUserIdCardStatus
        if (IdCardService.idcardOnline.isAlert()) {
            resp.isAlert = true;
        }
        resp.status = IdCardService.idcardOnline.getAlertString();

        String reqAlert = ReqManager.getAlertString();
        if (!Strings.isNullOrEmpty(reqAlert)) {
            resp.isAlert = true;
            resp.status = resp.status + " req_limit=" + reqAlert;
        }
        return resp;
    }
    
    
    @RPCMethodAnnotation
    public void idCardVNCreateLog(RequestContext context, RPCIdCardVNCreateLogToIdSvr.Request request) {
        String ip = context.getIp();
        IdCardService.instance.vnCreateLog(request.userId, request.mail, request.phone, ip, request.appid, request.appname);
    }
    
    @RPCMethodAnnotation
    public void idCardVNLoginLog(RequestContext context, RPCIdCardVNLoginLogToIdSvr.Request request) {
        String ip = context.getIp();
        IdCardService.instance.vnLoginLog(request.userId, ip, request.appid, request.appname);
    }
    
    @RPCMethodAnnotation
    public RPCIdCardVNBindToIdSvr.Response idCardVNBind(RequestContext context, RPCIdCardVNBindToIdSvr.Request request) {
        RPCIdCardVNBindToIdSvr.Response resp = new RPCIdCardVNBindToIdSvr.Response();
        String ip = context.getIp();
        resp.succ = IdCardService.instance.vnBind(request.userId, request.name, request.cid, ip, request.appid, request.appname, 
                request.birthday, request.sex, request.phone, request.issuingTime, request.issuingArea, request.email, request.address);
        return resp;
    }       
}
