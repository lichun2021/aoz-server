package com.camelgames.nppaserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCheckServerStatus;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCNppaCheckUserBindIDCard;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossServerHeartBeat;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.nppa.RPCNppaLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.nppa.RPCNppaPi;
import com.camelgames.doomsdayserver.nppa.bean.NppaPi;
import com.camelgames.doomsdayserver.nppa.util.NppaHttp;
import com.camelgames.doomsdayserver.nppa.util.NppaUtil;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.nppaserver.rpc.RPCAnnotation;
import com.camelgames.nppaserver.rpc.RPCMethodAnnotation;
import com.camelgames.nppaserver.rpc.RequestContext;
import com.camelgames.nppaserver.schedule.CheckNppaLogEvent;
import com.camelgames.nppaserver.service.NppaService;
import com.camelgames.nppaserver.world.WorldNppaUserManager;
import com.camelgames.nppaserver.world.WorldServerManager;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.base.Strings;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RPCAnnotation
public class NppaHandler {

    @RPCMethodAnnotation(auth = false)
    public RPCCrossServerHeartBeat.Response crossHeartBeat(RequestContext context, RPCCrossServerHeartBeat.Request request) {
        WorldServerManager.getInstance().setOnline(request.fromServerId, request.connectorId, context.getIoSession());
        RPCCrossServerHeartBeat.Response response = new RPCCrossServerHeartBeat.Response();
        response.serverId = ConstantConfig.server_id;
        response.connectorId = request.connectorId;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCheckServerStatus.Response checkServerStatus(RequestContext content, RPCCheckServerStatus.Request request) {
        RPCCheckServerStatus.Response response = new RPCCheckServerStatus.Response();
        response.statusOK = true;
        response.gameServerId = ConstantConfig.server_id;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCNppaPi.Response nppaPi(RequestContext content, RPCNppaPi.Request request) {
        Assertion.notNull(request.userId, RPCErrorType.ErrorDataError, "user pi is null");
        NppaPi pi = NppaService.instance.findPi(request.userId);
        if (pi == null) {
            pi = new NppaPi();
            pi.setUserId(request.userId);
            pi.setName(request.name);
            pi.setNumber(request.number);
            pi.setPiStatus(-1);
            NppaService.instance.createPi(pi);
        }
        if (pi.getPi().isEmpty()) {
            pi.setName(request.name);
            pi.setNumber(request.number);
            pi.setPiStatus(-1);
            NppaService.instance.updatePi(pi);
        }
        pi.setServerId(request.fromServerId);
        NppaService.instance.updatePi(pi);

        WorldNppaUserManager.getInstance().refreshUser(pi.getUserId());

        RPCNppaPi.Response resp = new RPCNppaPi.Response();
        resp.pi = pi.getPi();
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCNppaLog.Response nppaLog(RequestContext content, RPCNppaLog.Request request) {
        CheckNppaLogEvent.addTokenList(request.logs);

        return new RPCNppaLog.Response();
    }
    
    
    @RPCMethodAnnotation(auth = false)
    public RPCNppaCheckUserBindIDCard.Response nppaCheckUserBindIDCard(RequestContext content, RPCNppaCheckUserBindIDCard.Request request) {
    	RPCNppaCheckUserBindIDCard.Response response = new RPCNppaCheckUserBindIDCard.Response();
        String ai = NppaUtil.genAccountId(request.userId);
        String resp = "";
        boolean success = false;
        try {
            resp = NppaHttp.sendCheckIdCard(ai, request.name, request.cardNumber);
            Matcher m = Pattern.compile("pi\":\".*?}").matcher(resp);
            if (m.find()) {
                String piStr = m.group().replace("pi\":\"", "").replace("\"}", "");
                if (!Strings.isNullOrEmpty(piStr)) {
               	 success = true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        LoggerService.debug("CheckIdCard userId={}, name={}, card={}, resp={}", request.userId, request.name, request.cardNumber, resp);
//        Assertion.isTrue(success, RPCErrorType.ErrorIdCardNameNotMatch, "nppaCheckUserBindIDCard failed");
        if(success) {
        	response.status = 1;
        }else {
			response.status = 0;
		}
        return response;
    }
    
    
    public boolean checkNppaCard(long userId,String name,String number) {
   	 boolean success = false;
   	 
        return success;
   }
}
