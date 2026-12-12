package com.camelgames.doomsdayserver.raid;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaidArmy;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattleUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataUserData;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public class AllianceRaidArmyService {

    public static AllianceRaidArmyService instance;

    protected GameStorageManager storageManager;

    public AllianceRaidArmyService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(AllianceRaidArmy army) {
        this.storageManager.create(army);

        tryPushViewAlliBattleUpdateUserData(army);
    }

    public void updateOnly(AllianceRaidArmy army) {
        this.storageManager.update(army);
    }

    public void update(AllianceRaidArmy army) {
        updateOnly(army);

        tryPushViewAlliBattleUpdateUserData(army);
    }

    public AllianceRaidArmy getRaidArmy(long userId) {
        return this.storageManager.get(AllianceRaidArmy.class, userId);
    }

    public List<AllianceRaidArmy> findAll() {
        return this.storageManager.getMysqlStorageProvider().getDbTool().findAll(AllianceRaidArmy.class);
    }

    public List<AllianceRaidArmy> findByWarId(long warId) {
        return this.storageManager.query(AllianceRaidArmy.class, warId);
    }

    public void checkJoin(long allianceId, long userId) {
        AllianceMember mem = AllianceService.instance.getAllianceMember(allianceId, userId);
        Assertion.notNull(mem, RPCErrorType.ErrorDataError, "alliance %d userId %d not exists", allianceId, userId);
        Assertion.isTrue(Time.nowInt() - mem.getJoinTime() >= (int) (GlobalConf.instance.getAllianceMemberJoinAlliRaidTimeLimit() * Time.Day / 1000), RPCErrorType.ErrorAlliRaidJoinAllianceTimeLimit,
                "user %d join alliance time is less than one day", userId);
        int cityLevel = CityService.instance.getCityLevel(userId);
        Assertion.isTrue(cityLevel >= GlobalConf.instance.getAlliRaidMinCityLevel(), RPCErrorType.ErrorAlliancRaidCityLevelLimit, "user %d city level %d is less than %d", userId, cityLevel,
                GlobalConf.instance.getAlliRaidMinCityLevel());
    }

    public void finishTreatment(long raidId, long userId) {
        AllianceRaidArmy army = this.getRaidArmy(userId);
        if (army.getWarId() == raidId) {
            Assertion.notNull(army, "userId:%s no hospital", userId);
            long finishTime = army.getFinishTime();
            Assertion.isTrue(finishTime <= Time.nowLong(), "userId:%s,finishTime:%s,now:%s", userId, finishTime, Time.nowLong());

            LoggerService.debug("raid {} heal soldier before userId:{},soldier:{},wounded:{},treatment:{}", raidId, userId, JsonUtils.toString(army.getGarrisonSoldier()), JsonUtils.toString(army
                    .getWoundedSoldier()), JsonUtils.toString(army.getTreatmentSoldier()));

            army.addGarrisonSoldier(army.getTreatmentSoldier());

            LoggerService.debug("raid {} heal soldier after userId:{},soldier:{},wounded:{},treatment:{}", raidId, userId, JsonUtils.toString(army.getGarrisonSoldier()), JsonUtils.toString(army
                    .getWoundedSoldier()), JsonUtils.toString(army.getTreatmentSoldier()));
            army.clear();
            this.update(army);
        }
    }

    private void tryPushViewAlliBattleUpdateUserData(AllianceRaidArmy army) {
        RPCUpdateAlliBattleUserData.Response response = new RPCUpdateAlliBattleUserData.Response();
        response.userData = new ViewAlliBattleUpdataUserData();
        response.userData.army = GameUtility.convertMapToIntList(army.getGarrisonSoldier());
        response.userData.wounded = GameUtility.convertMapToIntList(army.getWoundedSoldier());
        response.userData.treatment = GameUtility.convertMapToIntList(army.getTreatmentSoldier());
        response.userData.treatmentTime = army.getTimeLeft();
        response.success = true;
        response.sid = 0;
        WorldMessageManager.instance.send(army.getUserId(), response);
    }

    public void resetRaid(long warId) {
        List<AllianceRaidArmy> armys = AllianceRaidArmyService.instance.findByWarId(warId);
        for (AllianceRaidArmy army : armys) {
            army.reset();
            this.storageManager.update(army);
        }
    }

}
