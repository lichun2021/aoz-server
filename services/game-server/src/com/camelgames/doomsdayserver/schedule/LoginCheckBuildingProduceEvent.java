package com.camelgames.doomsdayserver.schedule;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.building.BuildingOperator;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class LoginCheckBuildingProduceEvent extends ScheduleEvent {

    private long userId;

    public LoginCheckBuildingProduceEvent(long userId) {
        super(Time.Minute);
        this.userId = userId;
    }

    @Override
    public void exec() {
        try {
            if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                return;
            }
            UserInfo user = AccountService.instance.getUserInfo(userId);

            int now = Time.nowInt();
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            List<Map> resultMap = dbTool.getList(
                    "select id from " + Building.EntryTableName + " where user_id=? and status=? and finish_time<? and gid in (?,?,?,?,?)",
                    new Object[] { userId, BuildingStatus.producing.id(), now, GlobalType.cityBarracks.id(), GlobalType.cityHospital.id(),
                            GlobalType.cityMachineBarrack.id(), GlobalType.cityHightechBarrack.id(), GlobalType.zombiePetBuilding.id() });

            if (resultMap.size() > 0) {
                for (Map resultItem : resultMap) {
                    long id = ((Number) resultItem.get("id")).longValue();
                    Building build = CityService.instance.getBuildingById(user, id);
                    if (build.getFinishTime() < now) {
                        build.setStatus(BuildingStatus.harvest);
                        CityService.instance.update(build);
                    }
                }
            }

            Building hospital = CityService.instance.getBuilding(user, GlobalType.cityHospital.id());
            if (hospital.getStatus() == BuildingStatus.harvest && hospital.getProduction().size() == 0 && hospital.getFinishTime() <= now) {
                hospital.setStatus(BuildingStatus.idle);
                CityService.instance.update(hospital);
            }
            
            Building drill = CityService.instance.getBuilding(user, GlobalType.cityDrillField.id());
            if (drill != null && drill.getStatus() == BuildingStatus.producing && drill.getFinishTime() <= now) {
                drill.setStatus(BuildingStatus.harvest);
                CityService.instance.update(drill);
            }
            
            for (int techGid : new int[] { GlobalType.cityAcademy.id(), GlobalType.cityVehicleFactory.id() }) {
                Building techBuilding = CityService.instance.getBuilding(user, techGid);
                if (techBuilding != null && techBuilding.getStatus() == BuildingStatus.producing && techBuilding.getFinishTime() <= now) {
                    techBuilding.setStatus(BuildingStatus.harvest);
                    CityService.instance.update(techBuilding);
                    BuildingOperator.wrapBuildingOperator(techBuilding).harvestProducing();
                }
            }

        } catch (Exception e) {
            LoggerService.debug(getId() + " error ");
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + userId;
    }

}
