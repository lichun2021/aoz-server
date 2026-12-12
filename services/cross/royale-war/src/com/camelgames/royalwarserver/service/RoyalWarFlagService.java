package com.camelgames.royalwarserver.service;

import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.RoyalWarConstantConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWJoinReward;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarFlagAlliance;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarFlagServer;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarFlagUser;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarScoreFlag;
import com.camelgames.royalwarserver.GameStorageManager;
import com.camelgames.royalwarserver.bean.RoyalUserInfo;
import com.camelgames.royalwarserver.world.WorldRoyalMessageManager;
import com.camelgames.royalwarserver.world.WorldRoyalUser;
import com.camelgames.royalwarserver.world.WorldRoyalUserManager;
import com.camelgames.royalwarserver.world.WorldRoyalWar;
import com.camelgames.royalwarserver.world.WorldRoyalWarManager;

import java.util.List;

public class RoyalWarFlagService {
    public static RoyalWarFlagService instance;
    protected GameStorageManager storageManager;

    public RoyalWarFlagService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createFlag(RoyalWarScoreFlag flag) {
        this.storageManager.create(flag);
    }

    public void updateFlag(RoyalWarScoreFlag flag) {
        this.storageManager.update(flag);
    }

    public List<RoyalWarFlagServer> findFlagServer(long warId) {
        return this.storageManager.query(RoyalWarFlagServer.class, warId);
    }

    public RoyalWarFlagServer findFlagServer(long warId, long serverId) {
        List<RoyalWarFlagServer> flags = findFlagServer(warId);
        for (RoyalWarFlagServer f : flags) {
            if (f.getServerId() == serverId)
                return f;
        }
        return null;
    }

    public long getCoupons(long warId, long userId, RoyalWarStatus status) {
//        RoyalWarFlagUser flag = this.findFlagUser(userId, warId);
//        if (flag != null) {
//            return flag.getCoupons(status);
//        }
        return 0;
    }

    public List<RoyalWarFlagUser> findRoyalWarFlagUserByWarId(long warId) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + RoyalWarFlagUser.EntryTableName + " where war_id=" + warId, RoyalWarFlagUser.class,
                new Object[] {});
    }

    public List<RoyalWarFlagUser> findRoyalWarFlagUser(long warId, int battleField) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + RoyalWarFlagUser.EntryTableName + " where war_id=" + warId + " and " +
                "battle_field=" + battleField, RoyalWarFlagUser.class, new Object[] {});
    }

    public RoyalWarFlagUser findFlagUser(long userId, long warId) {
        List<RoyalWarFlagUser> flags = this.storageManager.query(RoyalWarFlagUser.class, userId);
        for (RoyalWarFlagUser f : flags) {
            if (f.getWarId() == warId)
                return f;
        }
        return null;
    }

    public RoyalWarFlagAlliance findFlagAlliance(long allianceId, long warId) {
        List<RoyalWarFlagAlliance> flags = this.storageManager.query(RoyalWarFlagAlliance.class, allianceId);
        for (RoyalWarFlagAlliance f : flags) {
            if (f.getWarId() == warId)
                return f;
        }
        return null;
    }

    public void checkFlag(RoyalWar war, long userId) {
        RoyalUserInfo user = RoyalService.instance.findRoyalUser(userId);
        if (user == null)
            return;
        RoyalWarFlagUser fu = this.findFlagUser(userId, war.getId());
        if (fu == null) {
            fu = new RoyalWarFlagUser();
            fu.setUserId(userId);
            fu.setWarId(war.getId());
            fu.setServerId(user.getServerId());
            fu.setPassOutStatus(war.getStatus());
            this.createFlag(fu);
        }

        if (user.hasAlliance()) {
            RoyalWarFlagAlliance fa = this.findFlagAlliance(user.getAllianceId(), war.getId());
            if (fa == null) {
                fa = new RoyalWarFlagAlliance();
                fa.setAllianceId(user.getAllianceId());
                fa.setServerId(user.getServerId());
                fa.setWarId(war.getId());
                this.createFlag(fa);
            }
        }

        RoyalWarFlagServer fs = this.findFlagServer(war.getId(), user.getServerId());
        if (fs == null) {
            fs = new RoyalWarFlagServer();
            fs.setWarId(war.getId());
            fs.setServerId(user.getServerId());
            this.createFlag(fs);
        }
    }

    public void changeScore(long userId, long score) {
        WorldRoyalWar war = RoyalService.instance.getCurrentWar(userId);
        if (war == null) {
            LoggerService.error("royalWar reward score WorldRoyalWar null user {} ", userId);
            return;
        }
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(userId);
        RoyalWarFlagUser fu = this.findFlagUser(userId, war.getId());
        if (fu == null) {
            fu = new RoyalWarFlagUser();
            fu.setUserId(userId);
            fu.setWarId(war.getId());
            fu.setServerId(user.getServerId());
            fu.addScore(war.getStatus(), score);
            this.createFlag(fu);
        } else {
            fu.addScore(war.getStatus(), score);
            this.updateFlag(fu);

            WorldRoyalWarManager.getInstance().refreshScore(fu);
        }
        RoyalWarConstantConf conf = ConfigManager.getInstance().getRoyalWarConstantConf();
        if (fu.getStatusScore(war.getStatus()) >= conf.getNeedScore() && !fu.isJoinReward(RoyalWarStatus.getFight(war.getStatus()))) {
            RPCRWJoinReward.Response resp = new RPCRWJoinReward.Response();
            resp.warId = war.getId();
            resp.syncUserId = fu.getUserId();
            resp.success = true;
            resp.sid = 0;
            fu.setJoinReward(RoyalWarStatus.getFight(war.getStatus()));
            this.updateFlag(fu);
            WorldRoyalMessageManager.instance.sendToUser(fu.getUserId(), resp);
        }


        if (user.hasAlliance()) {
            RoyalWarFlagAlliance fa = this.findFlagAlliance(user.getAllianceId(), war.getId());
            if (fa == null) {
                fa = new RoyalWarFlagAlliance();
                fa.setAllianceId(user.getAllianceId());
                fa.setServerId(user.getServerId());
                fa.setWarId(war.getId());
                fa.addScore(war.getStatus(), score);
                this.createFlag(fa);
            } else {
                fa.addScore(war.getStatus(), score);
                this.updateFlag(fa);
            }
        }

        RoyalWarFlagServer fs = this.findFlagServer(war.getId(), user.getServerId());
        if (fs == null) {
            fs = new RoyalWarFlagServer();
            fs.setWarId(war.getId());
            fs.setServerId(user.getServerId());
            fs.addScore(war.getStatus(), score);
            this.createFlag(fs);
        } else {
            fs.addScore(war.getStatus(), score);
            this.updateFlag(fs);
        }

//        RoyalWarTaskService.instance.addScore(userId, score);
    }
}
