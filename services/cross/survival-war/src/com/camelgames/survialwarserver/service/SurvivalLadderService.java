package com.camelgames.survialwarserver.service;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarAlliLadder;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarUserLadder;
import com.camelgames.survialwarserver.GameStorageManager;
import com.camelgames.survialwarserver.bean.SurvivalWarAlliScoreLog;
import com.google.common.collect.Maps;

public class SurvivalLadderService {

    public static SurvivalLadderService instance;

    protected GameStorageManager storageManager;

    public SurvivalLadderService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createUserLadder(SurvivalWarUserLadder ladder) {
        this.storageManager.create(ladder);
    }

    public void updateUserLadder(SurvivalWarUserLadder ladder) {
        this.storageManager.update(ladder);
    }

    public SurvivalWarUserLadder findUserLadder(long userId, long activityId) {
        List<SurvivalWarUserLadder> list = this.storageManager.query(SurvivalWarUserLadder.class, userId);
        for (SurvivalWarUserLadder l : list) {
            if (l.getActivityId() == activityId) {
                return l;
            }
        }
        return null;
    }

    public void createAlliLadder(SurvivalWarAlliLadder ladder) {
        this.storageManager.create(ladder);
    }

    public void updateAlliLadder(SurvivalWarAlliLadder ladder) {
        this.storageManager.update(ladder);
    }

    public SurvivalWarAlliLadder findAlliLadder(long allianceId, long activityId) {
        List<SurvivalWarAlliLadder> list = this.storageManager.query(SurvivalWarAlliLadder.class, allianceId);
        for (SurvivalWarAlliLadder l : list) {
            if (l.getActivityId() == activityId) {
                return l;
            }
        }
        return null;
    }

    public Map<Long, SurvivalWarAlliLadder> findAlliLadderMap(long activityId) {
        List<SurvivalWarAlliLadder> list = this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + SurvivalWarAlliLadder.EntryTableName + " where activity_id=" + activityId,
                SurvivalWarAlliLadder.class, new Object[] {});
        Map<Long, SurvivalWarAlliLadder> ret = Maps.newHashMap();
        for (SurvivalWarAlliLadder l : list) {
            ret.put(l.getAllianceId(), l);
        }
        return ret;
    }

   public void log(long activityId, int roundId, long warId, long id, long score, GameEnums.SurvivalWarLog logType) {
       SurvivalWarAlliScoreLog alliLog = new SurvivalWarAlliScoreLog(activityId, roundId, id, warId);
       switch (logType) {
           case alliLadderScore:
           case userLadderScore: {
               alliLog.setScore(score);
               alliLog.setScoreType(logType.id());
               break;
           }
       }
       this.storageManager.create(alliLog);
   }
}
