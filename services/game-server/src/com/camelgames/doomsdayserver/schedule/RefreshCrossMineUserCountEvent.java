package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.crossmine.CrossMineDataManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCCrossMineServerUserCount;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class RefreshCrossMineUserCountEvent extends ScheduleEvent {

    public RefreshCrossMineUserCountEvent() {
        super(0);
    }

    public RefreshCrossMineUserCountEvent(long delay) {
        super(delay);
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        int crossServerId = CrossMineDataManager.instance.getMineServerId();
        if (crossServerId == 0) {
            LoggerService.debug("RefreshCrossMineUserCountEvent can not find cross server!");
            return;
        }

        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();

        int count = dbTool.getJdbcTemplate().queryForInt(
                "select count(distinct(user_id)) from user_building where gid=? and level>=0 and status <> 6 and user_id in (select id from user_info where last_sync_time > ?)  ",
                new Object[] { GlobalType.cityMagicCrystalOre.id(), (int) ((Time.nowLong() - 3 * Time.Day) / 1000) });
        RPCCrossMineServerUserCount.Request request = new RPCCrossMineServerUserCount.Request();
        request.count = count;
        request.fromServerId = ConstantConfig.server_id;
        request.toServerId = crossServerId;
        boolean success = CrossServerProxy.instance.sendMessage(request);
        boolean active = CrossServerProxy.instance.isActive(request.toServerId);
        if (!success) {
            LoggerService.debug("RefreshCrossMineUserCountEvent routeMsg error crossmine server:{},inactive:{}", request.toServerId, active);
        } else {
            LoggerService.debug("RefreshCrossMineUserCountEvent routeMsg success crossmine server:{},count {}", request.toServerId, request.count);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
