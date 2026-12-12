package com.camelgames.doomsdayserver.rpc.impl.noviceguidance;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.EmergencyTrainingActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.noviceguidance.RPCNoviceGuidanceUpload;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.activity.common.EmergencyTrainingActivityManager;
import com.camelgames.doomsdayserver.service.noviceguidance.NoviceGuidanceStatusService;
import com.camelgames.rpc.RPCErrorType;

/**
 * @ClassName NoviceGuidanceStatusHandler
 * @BelongPackage com.camelgames.doomsdayserver.rpc.impl.noviceguidance
 * @Description: 引导完成标识消息处理器
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/11/16
 * @Version V1.1.0
 */
@RPCAnnotation
public class NoviceGuidanceStatusHandler {
    @RPCMethodAnnotation
    public RPCNoviceGuidanceUpload.Response receive(RequestContext context, RPCNoviceGuidanceUpload.Request request) {
        UserInfo user = context.getUser();
        int actType = request.actType;
        switch (IdEnum.get(GameEnums.ActivityType.class, actType)) {
            // case EmergencyTraining: {
            //     EmergencyTrainingActivityConf currentConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
            //     Assertion.notNull(currentConf, RPCErrorType.ErrorActivityEnded, "user %d EmergencyTraining is end, guide actType=%d.", user.getId(), actType);
            //     NoviceGuidanceStatusService.instance.recordGuide(user.getId(), actType, currentConf.id());
            //     break;
            // }
            default:{
                NoviceGuidanceStatusService.instance.recordGuide(user.getId(), actType);
            }
        }
        RPCNoviceGuidanceUpload.Response resp = new RPCNoviceGuidanceUpload.Response();
        return resp;
    }
}
