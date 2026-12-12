package com.camelgames.doomsdayserver.schedule;

import java.util.List;
import java.util.stream.Collectors;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserAOZCoinLog;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.messages.internalrpc.RPCPaymentUserAOZCoinLog;

public class SyncUserAOZCoinLogToPaymentEvent extends ScheduleEvent {

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        List<UserAOZCoinLog> logs = GameStorageManager.getInstance().getDbTool().queryList("select * from " + UserAOZCoinLog.EntryTableName + " where sync_state=false limit 20", UserAOZCoinLog.class,
                new Object[] {});
        if (logs.isEmpty()) {
            return;
        }

        try {
            RPCPaymentUserAOZCoinLog.Request req = new RPCPaymentUserAOZCoinLog.Request();
            req.list = logs.stream().map(l -> l.toView()).collect(Collectors.toList());
            RPCPaymentUserAOZCoinLog.Response resp = PaymentService.instance.callPaymentServer(req, RPCPaymentUserAOZCoinLog.Response.class);
            if (resp.status == 1) {
                List<Long> ids = logs.stream().map(l -> l.getId()).collect(Collectors.toList());
                PaymentService.instance.updateUserFlamgLogSyncState(ids);
            }
        } catch (Exception exp) {

        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
