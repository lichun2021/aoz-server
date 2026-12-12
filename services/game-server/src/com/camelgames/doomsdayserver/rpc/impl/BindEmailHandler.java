package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.UserBindEmail;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCEmailBindReceiveVerify;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCEmailUnbindReceiveVerify;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGetBindEmailCnt;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDoBindEmailOp;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserBindEmailService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;

@RPCAnnotation
public class BindEmailHandler {

    @RPCMethodAnnotation(auth = false)
    public RPCGetBindEmailCnt.Response getBindEmailCnt(RequestContext context, RPCGetBindEmailCnt.Request request) {
        RPCGetBindEmailCnt.Response resp = new RPCGetBindEmailCnt.Response();
        resp.count = UserBindEmailService.instance.getBindEmailCount(request.emailAddr);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCDoBindEmailOp.Response doBindEmailOp(RequestContext context, RPCDoBindEmailOp.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(!Strings.isNullOrEmpty(UserBindEmailService.instance.getBindEmailStr()), RPCErrorType.ErrorDataError, "user %d do bind email error", user.getId());
        RPCDoBindEmailOp.Response resp = new RPCDoBindEmailOp.Response();
        UserBindEmailService.instance.refreshBindEmail(user);
        UserBindEmail email = UserBindEmailService.instance.findEmail(user.getId());
        if (!email.inActiveState()) {
            email.setActiveTime(0);
            email.setActiveEmailAddr("");
            UserBindEmailService.instance.update(email);
        }
        if (!email.inFrozenState()) {
            email.setFrozenTime(0);
            UserBindEmailService.instance.update(email);
        }

        if (request.opType == 0) {

        } else if (request.opType == 1) {
            Assertion.isTrue(email.getNextActiveBindTimeLeft() == 0, RPCErrorType.ErrorBindMailFrequent, "user %d bind too freq", user.getId());
            String emailAddr = request.emailAddr;
            Assertion.isFalse(emailAddr.trim().equalsIgnoreCase("wao@camel4u.com"), RPCErrorType.ErrorDataError, "user %d bind email error", user.getId());
            Assertion.isFalse(emailAddr.trim().equalsIgnoreCase("waoevent@camel4u.com"), RPCErrorType.ErrorDataError, "user %d bind email error", user.getId());
            Assertion.isFalse(emailAddr.trim().equalsIgnoreCase("waomod@camel4u.com"), RPCErrorType.ErrorDataError, "user %d bind email error", user.getId());
            Assertion.isFalse(emailAddr.trim().equalsIgnoreCase("no-reply@camelgames.com"), RPCErrorType.ErrorDataError, "user %d bind email error", user.getId());
            Assertion.isFalse(emailAddr.trim().equalsIgnoreCase("stormage002@gmail.com"), RPCErrorType.ErrorDataError, "user %d bind email error",
                    user.getId());
            Assertion.isFalse(emailAddr.trim().equalsIgnoreCase("stormage004@gmail.com"), RPCErrorType.ErrorDataError, "user %d bind email error",
                    user.getId());
            Assertion.isFalse(emailAddr.trim().equalsIgnoreCase("WoF.Games.Inc@gmail.com"), RPCErrorType.ErrorDataError, "user %d bind email error",
                    user.getId());
            Assertion.isFalse(emailAddr.trim().equalsIgnoreCase("ShellWood.Games@gmail.com"), RPCErrorType.ErrorDataError, "user %d bind email error",
                    user.getId());
            if (!ConstantConfig.is_allow_gm_api) {
                Assertion.isFalse(emailAddr.trim().toLowerCase().indexOf("@camel4u.com") >= 0, RPCErrorType.ErrorDataError, "user %d bind email error",
                        user.getId());
            }

            int cnt = UserBindEmailService.instance.getBindEmailCount(emailAddr);
            Assertion.isTrue(cnt < GlobalConf.instance.getEmailMaxNum(), RPCErrorType.ErrorBindMailLimit, "user %d bind email is gt 2", user.getId());
            email.setActiveEmailAddr(emailAddr);
            email.setActiveTime(Time.nowLong());
            UserBindEmailService.instance.update(email);
            Assertion.isTrue(UserBindEmailService.instance.sendBindEmail(user.getId(), emailAddr), RPCErrorType.ErrorDataError, "user %d send bind email error", user.getId());
        } else if (request.opType == 2) {
            Assertion.isTrue(email.getNextFrozenBindTimeLeft() == 0, RPCErrorType.ErrorBindMailFrequent, "user %d unbind too freq", user.getId());
            email.setFrozenTime(Time.nowLong());
            UserBindEmailService.instance.update(email);
            Assertion.isTrue(UserBindEmailService.instance.sendUnbindEmail(user.getId(), email.getEmailAddr()), RPCErrorType.ErrorDataError, "user %d send unbind email error", user.getId());
        } else if (request.opType == 3) {
            Assertion.isTrue(email.hasBind(), RPCErrorType.ErrorDataError, "user %d not bind", user.getId());
            Assertion.isFalse(email.hasReward(), RPCErrorType.ErrorDataError, "user %d has rewarded", user.getId());
            email.setRewardTime(Time.nowLong());
            RewardService.getInstance().giveRewards(user, GlobalConf.instance.getEmailFirstReward());
            resp.showFirstReward = GlobalConf.instance.getEmailFirstReward();
            CommonResponse.getUpdate(user.getId()).bindEmailRewardRemind = false;
        }
        UserBindEmailService.instance.update(email);

        if (email.inActiveState()) {
            resp.status = 1;
            resp.timeLeft = email.getNextActiveBindTimeLeft();
        } else if (email.inFrozenState()) {
            resp.status = 3;
            resp.timeLeft = email.getNextFrozenBindTimeLeft();
        } else if (email.hasBind()) {
            resp.status = 2;
            resp.timeLeft = 0;
        } else {
            resp.status = 0;
            resp.timeLeft = 0;
        }
        if (email.hasBind()) {
            resp.emailAddr = email.getEmailAddr();
        }
        if (!email.hasReward()) {
            resp.emailFirstReward = GlobalConf.instance.getEmailFirstReward();
        }
        resp.emailMaxNum = GlobalConf.instance.getEmailMaxNum();
        resp.emailBindCD = GlobalConf.instance.getEmailBindCD();
        resp.emailActiveCD = GlobalConf.instance.getEmailActiveCD();
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCEmailBindReceiveVerify.Response activeBindEmail(RequestContext context, RPCEmailBindReceiveVerify.Request request) {
        RPCEmailBindReceiveVerify.Response resp = new RPCEmailBindReceiveVerify.Response();
        UserBindEmailService.instance.activeBindEmail(request.uid);
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCEmailUnbindReceiveVerify.Response confirmUnbindEmail(RequestContext context, RPCEmailUnbindReceiveVerify.Request request) {
        RPCEmailUnbindReceiveVerify.Response resp = new RPCEmailUnbindReceiveVerify.Response();
        UserBindEmailService.instance.unbindEmail(request.uid);
        return resp;
    }
}
