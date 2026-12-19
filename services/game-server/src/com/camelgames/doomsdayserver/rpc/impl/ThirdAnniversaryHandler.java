package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.ThirdAnniversaryActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCThirdAnniversaryActivity;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.activity.common.ThirdAnniversaryActivityManager;
import com.camelgames.rpc.RPCErrorType;

@RPCAnnotation
public class ThirdAnniversaryHandler {
    
    @RPCMethodAnnotation
    public RPCThirdAnniversaryActivity.Response queryThirdAnniversaryActivity(RequestContext context, RPCThirdAnniversaryActivity.Request request) {
        RPCThirdAnniversaryActivity.Response response = new RPCThirdAnniversaryActivity.Response();
        ThirdAnniversaryActivityConf conf = ThirdAnniversaryActivityManager.instance.getCurrentConf();
        UserInfo user = context.getUser();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "third anniversary activity ended.");
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "empty user");
        
        response.title = conf.getBase().getTitle(user.getLanguage());
        response.content = conf.getBase().getDesc(user.getLanguage());
        response.pop = conf.getBase().getContent(user.getLanguage());
        response.subActs = ThirdAnniversaryActivityManager.instance.fillSubActTitle(conf, user.getLanguage());
        response.theme = conf.getBase().getTheme();
        response.showAnimation = Boolean.valueOf(
                com.camelgames.doomsdayserver.gameplay13885.Phase4ActivityService.instance
                        .shouldShowThirdAnniversaryAnimation(user.getId(), conf.getBase().getId()));
        
        return response;
    }
}
