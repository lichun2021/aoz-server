package com.camelgames.crosskingdomwarserver.spacewar;

import com.camelgames.crosskingdomwarserver.GameStorageManager;
import com.camelgames.crosskingdomwarserver.world.WorldMessage;
import com.camelgames.crosskingdomwarserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarCreate;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceAlliance;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceServerCycleGroup;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceUser;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.storage.mysql.JdbcDBTool;

public class SpaceWarService {

    public static SpaceWarService instance;

    protected GameStorageManager storageManager;
    JdbcDBTool dbTool;

    public SpaceWarService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public void createWar(SpaceWar war) {
        this.storageManager.create(war);
    }

    public void updateWar(SpaceWar war) {
        this.storageManager.update(war);
    }

    public SpaceWar createWar(int attackServerId, int defendServerId, long startTime, long weekStart, long loopStart) {
        SpaceWar war = new SpaceWar();
        war.setAttackServerId(attackServerId);
        war.setDefendServerId(defendServerId);
        war.setStartTime(startTime);
        war.setFinishTime(startTime + GlobalConf.instance.getStWarFightTime());
        war.setLoopStart(loopStart);
        war.setWeekStart(weekStart);
        war.setRevengeWar(RevengeWarService.instance.isRevengeWar(attackServerId, defendServerId, startTime));
        this.createWar(war);

        syncWar(war);
        this.storageManager.getMysqlStorageProvider().getDbTool().executeUpdate("update space_server_ext set open=1 where id=? or id=?",
                new Object[] { attackServerId, defendServerId });
        return war;
    }

    public void syncWar(SpaceWar war) {
        for (int serverId : war.getBattleServerList()) {
            RPCSTWarCreate.Response resp = new RPCSTWarCreate.Response();
            resp.sid = 0;
            resp.success = true;
            resp.warId = war.getId();
            resp.attackServerId = war.getAttackServerId();
            resp.defendServerId = war.getDefendServerId();
            resp.startTime = war.getStartTime();
            resp.finishTime = war.getFinishTime();
            resp.weekStart = war.getWeekStart();
            resp.loopStart = war.getLoopStart();
            resp.status = war.getStatus().id();
            resp.result = war.getResult().id();
            resp.attackScore = war.getAttackScore();
            resp.defendScore = war.getDefendScore();
            resp.attackKick = war.getAttackKick();
            resp.defendRecall = war.getDefendRecall();
            resp.defendKick = war.getDefendKick();
            resp.attackRecall = war.getAttackRecall();
            resp.attackDeclared = war.getAttackDeclared();
            resp.defendDeclared = war.getDefendDeclared();
            resp.attackReminded = war.getAttackReminded();
            resp.defendReminded = war.getDefendReminded();
            resp.attackRewarded = war.getAttackRewarded();
            resp.defendRewarded = war.getDefendRewarded();
            resp.revengeWar = war.getRevengeWar();
            resp.revengeMail = war.getRevengeMail();

            WorldMessage msg = new WorldMessage();
            msg.setServerId(serverId);
            msg.setData(resp);
            WorldMessageManager.instance.commitToSend(msg);
        }
    }

    public void createSpaceAlli(SpaceAlliance alli) {
        this.storageManager.create(alli);
    }

    public void updateSpaceAlli(SpaceAlliance alli) {
        this.storageManager.update(alli);
    }

    public void createSpaceUser(SpaceUser user) {
        this.storageManager.create(user);
    }

    public void updateSpaceUser(SpaceUser user) {
        this.dbTool.update(user);
    }

    public SpaceAlliance findSpaceAlliance(long allianceId) {
        return this.storageManager.get(SpaceAlliance.class, allianceId);
    }

    public SpaceUser findSpaceUser(long userId) {
        return this.storageManager.get(SpaceUser.class, userId);
    }

    public SpaceServerCycleGroup findCycleGroup(int serverId) {
        return this.storageManager.get(SpaceServerCycleGroup.class, serverId);
    }

}
