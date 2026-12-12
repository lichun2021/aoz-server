package com.camelgames.alliancebattleserver.service;

import com.camelgames.Assertion;
import com.camelgames.alliancebattleserver.GameStorageManager;
import com.camelgames.alliancebattleserver.world.AlliBattleUserLockManager;
import com.camelgames.alliancebattleserver.world.WorldAllianceWar;
import com.camelgames.alliancebattleserver.world.WorldAllianceWarManager;
import com.camelgames.alliancebattleserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.doomsdayserver.cross.bean.CrossUserArmy;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BattleUserService {
    public static BattleUserService instance;
    GameStorageManager storageManager;
    JdbcDBTool readDbTool;

    public JdbcDBTool getReadDbTool() {
        return readDbTool;
    }

    public void setReadDbTool(JdbcDBTool readDbTool) {
        this.readDbTool = readDbTool;
    }

    public BattleUserService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public int getUserEffectValue(long userId, TechEffectType effectType) {
        CrossUserArmy army = storageManager.get(CrossUserArmy.class, userId);
        Map<Integer, Integer> techMap = army.getBattleTechs();
        if (techMap.containsKey(effectType.id())) {
            return techMap.get(effectType.id());
        } else {
            return 0;
        }
    }

    public CrossUser getUser(long userId) {
        return storageManager.get(CrossUser.class, userId);
    }

    public CrossUserArmy getUserArmy(long id) {
        return storageManager.get(CrossUserArmy.class, id);
    }

    public CrossUserArmy createUserArmy(long userId, List<Integer> soldiers, List<Integer> techs, long currentWarId, int serverId, long allianceId,List<Integer> titanBattleInfo
    		,List<Integer> armamentBattleInfo, List<Integer> titanSkinBattleInfo, List<Integer> fighterTech, List<Integer> fighterBattleInfo, List<Integer> fighterAdvanceLevels, List<Integer> fighterSkinGid) {
        CrossUserArmy army = new CrossUserArmy();
        army.setCurrentJoinWarId(currentWarId);
        army.setSoldiers(soldiers);
        army.setTechs(techs);
        army.setUserId(userId);
        army.setServerId(serverId);
        army.setAllianceId(allianceId);
        army.setTitanBattleInfo(titanBattleInfo);
        army.setTitanSkinBattleInfo(titanSkinBattleInfo);
        army.setArmamentBattleInfo(armamentBattleInfo);
        army.setFighterTech(fighterTech);
        army.setFighterBattleInfo(fighterBattleInfo);
        army.setFighterAdvanceLevel(fighterAdvanceLevels);
        army.setFighterSkinGid(fighterSkinGid);
        storageManager.create(army);
        return army;
    }

    public void updateUserArmy(CrossUserArmy userArmy) {
        storageManager.update(userArmy);

        WorldMessageManager.instance.getAlliBattleUpdateUser(userArmy.getUserId()).army = GameUtility.convertMapToIntList(userArmy.getGarrisonSoldierMap());
        WorldMessageManager.instance.getAlliBattleUpdateUser(userArmy.getUserId()).wounded = GameUtility.convertMapToIntList(userArmy.getWoundedSoldier());
        WorldMessageManager.instance.getAlliBattleUpdateUser(userArmy.getUserId()).treatment = GameUtility.convertMapToIntList(userArmy.getTreatmentSoldier());
        WorldMessageManager.instance.getAlliBattleUpdateUser(userArmy.getUserId()).treatmentTime = userArmy.getTimeLeft();
        WorldMessageManager.instance.getAlliBattleUpdateUser(userArmy.getUserId()).backHomeMojo = userArmy.backHomeMojo();
    }

    public void deleteArmy(CrossUserArmy userArmy) {
        storageManager.delete(userArmy);
    }

    public void finishTreatment(long userId) {
        AlliBattleUserLockManager.instance.lockUsers(userId);
        CrossUserArmy army = BattleUserService.instance.getUserArmy(userId);
        Assertion.notNull(army, "userId:%s no hospital", userId);
        long warId = army.getCurrentJoinWarId();
        WorldAllianceWar war = WorldAllianceWarManager.instance.getWarRead(warId);
        if (war == null) {
            LoggerService.debug("finishTreatment war is null userId:{}", userId);
            return;
        }

        long finishTime = army.getFinishTime();
        Assertion.isTrue(finishTime <= Time.nowLong(), "userId:%s,finishTime:%s,now:%s", userId, finishTime, Time.nowLong());

        LoggerService.debug("heal soldier before userId:{},soldier:{},wounded:{},treatment:{}", userId, JsonUtils.toString(army.getGarrisonSoldier()), JsonUtils.toString(army.getWoundedSoldier()),
                JsonUtils.toString(army.getTreatmentSoldier()));

        army.addGarrisonSoldier(army.getTreatmentSoldier());

        LoggerService.debug("heal soldier after userId:{},soldier:{},wounded:{},treatment:{}", userId, JsonUtils.toString(army.getGarrisonSoldier()), JsonUtils.toString(army.getWoundedSoldier()),
                JsonUtils.toString(army.getTreatmentSoldier()));

        army.clear();
        BattleUserService.instance.updateUserArmy(army);
    }

    public CrossAlliance getAlliance(long allianceId) {
        return storageManager.get(CrossAlliance.class, allianceId);
    }

    public List<Long> getAllianceUsers(long attackAllianceId) {
        String sql = "select id from " + CrossUser.EntryTableName + " where alliance_id = ?";
        List<Map> mapList = storageManager.getMysqlStorageProvider().getDbTool().getList(sql, new Object[] { attackAllianceId });
        List<Long> retList = new ArrayList<Long>();
        for (Map m : mapList) {
            long id = ((Number) m.get("id")).longValue();
            retList.add(id);
        }
        return retList;
    }

    public Map<Long, CrossUser> getUserMapByReadDbTool(List<Long> allUser) {
        Map<Long, CrossUser> ret = new HashMap<Long, CrossUser>();
        if (allUser == null || allUser.size() == 0) {
            return ret;
        }
        String sql = "select * from " + CrossUser.EntryTableName + " where id in (" + StringUtils.join(allUser, ",") + ");";
        List<CrossUser> userList = readDbTool.queryList(sql, CrossUser.class, new Object[0]);
        for (CrossUser user : userList) {
            ret.put(user.getId(), user);
        }
        return ret;

    }

    public Map<Long, CrossAlliance> getCrossAllianceByReadDbTool(Map<Long, CrossUser> allUserMap) {
        Map<Long, CrossAlliance> ret = new HashMap<Long, CrossAlliance>();
        if (allUserMap == null || allUserMap.size() == 0) {
            return ret;
        }

        List<Long> allianceIds = new ArrayList<Long>();
        for (CrossUser user : allUserMap.values()) {
            if (!allianceIds.contains(user.getAllianceId())) {
                allianceIds.add(user.getAllianceId());
            }
        }

        String sql = "select * from " + CrossAlliance.EntryTableName + " where id in (" + StringUtils.join(allianceIds, ",") + ");";
        List<CrossAlliance> allianceList = readDbTool.queryList(sql, CrossAlliance.class, new Object[0]);
        for (CrossAlliance alliance : allianceList) {
            ret.put(alliance.getId(), alliance);
        }
        return ret;
    }
}
