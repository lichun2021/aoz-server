package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.bean.ValleyWarItem;
import com.camelgames.doomsdayserver.bean.oplog.OperateValleyItemLog;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDataManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarService;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAct;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

public class LoadValleyItemLogEvent extends ScheduleEvent {

    long userId;

    public LoadValleyItemLogEvent(long userId) {
        super(0);
        this.userId = userId;

    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        if (act == null) {
            return;
        }
        int dateId = OperateLogService.instance.getDateId(Time.nowLong());
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        List<ValleyWarItem> items = ValleyWarService.instance.findValleyWarItem(userId);
        for (ValleyWarItem item : items) {
            OperateValleyItemLog op = new OperateValleyItemLog();
            op.setUid(userId);
            op.setUserId(userId);
            op.setDateId(dateId);
            op.setLastTime(Time.nowInt());
            op.setCityLevel(user.getCityLevel());
            op.setGid(item.getGid());
            op.setLevel(item.getLevel());
            op.setCount(item.getCount());
            op.setName(user.getName());
//                op.setCurrentPay(PaymentService.instance.getPayTotalDouble(AccountService.instance.getUserInfo(userId)));
            ValleyWarService.instance.create(op);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }

}
