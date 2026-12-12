package com.camelgames.doomsdayserver.cross.client.callbacks;
import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarReportInfo;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;

public class CrossWarReportInfoCallback extends AlliBattleCallbackDefaultImpl {

    public static Class<RPCCrossWarReportInfo.Response> clazz = RPCCrossWarReportInfo.Response.class;

    @Override
    public void exec() {
        super.exec();
        if (this.message.success) {
            RPCCrossWarReportInfo.Request request = ((RPCCrossWarReportInfo.Response) this.message).innerReq;
            AllianceService.instance.setReportGetTime(this.message.userId, request.reportId);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
