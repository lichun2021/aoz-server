package com.camelgames.doomsdayserver.service.operatelog;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.oplog.OperateRecruitSoldierLog;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.tools.Time;

public class OperateRecruitSoldierLogService {

    public static OperateRecruitSoldierLogService instance = new OperateRecruitSoldierLogService();

    private OperateRecruitSoldierLog findRecruitSoldierLog(long userId, int dateId, int gid) {
        List<OperateRecruitSoldierLog> list = OperateLogService.instance.getStorageManager().query(OperateRecruitSoldierLog.class, userId);
        for (OperateRecruitSoldierLog l : list) {
            if (l.getDateId() == dateId && l.getGid() == gid) {
                return l;
            }
        }
        return null;
    }

    public void logRecruitSolider(Building build) {
        for (BuildingProduction bp : build.getProduction()) {
            logRecruitSoldier(build.getUserId(), bp.getProductionType(), bp.getProductionCount());
        }
    }

    private void logRecruitSoldier(long userId, int warriorGid, int addCnt) {
        int dateId = OperateLogService.instance.getDateId(Time.nowLong());
        WarriorConf warrior = ConfigManager.getInstance().getWarriorConfMap().get(warriorGid);
        if (warrior == null) {
            return;
        }
        OperateRecruitSoldierLog log = findRecruitSoldierLog(userId, dateId, warriorGid);
        if (log == null) {
            log = new OperateRecruitSoldierLog();
            log.setUserId(userId);
            log.setUid(userId);
            log.setDateId(dateId);
            log.setGid(warriorGid);
            log.setLvl(warrior.getLevel());
            log.logData(addCnt);
            OperateLogService.instance.getStorageManager().create(log);
        } else {
            log.logData(addCnt);
            OperateLogService.instance.getStorageManager().update(log);
        }
    }

}
