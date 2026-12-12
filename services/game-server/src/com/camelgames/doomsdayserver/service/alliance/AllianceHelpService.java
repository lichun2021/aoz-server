package com.camelgames.doomsdayserver.service.alliance;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.AllianceTaskType;
import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.GameEnums.DiligenceType;
import com.camelgames.doomsdayserver.GameEnums.HelpRequestType;
import com.camelgames.doomsdayserver.GameEnums.OpenServerStarType;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.AlliMissionType;
import com.camelgames.doomsdayserver.ServerEnums.DailyTaskType;
import com.camelgames.doomsdayserver.ServerEnums.NewBattlePassTaskType;
import com.camelgames.doomsdayserver.bean.AllianceHelpRequest;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.UserDailyTaskLog;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserSwitch;
import com.camelgames.doomsdayserver.bean.ZombiePet;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAcceptAllianceHelp;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AllianceStageTaskService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.ExpeditionWarPrepareService;
import com.camelgames.doomsdayserver.service.NewBattlePassService;
import com.camelgames.doomsdayserver.service.OpenServerActivityService;
import com.camelgames.doomsdayserver.service.UserDailyTaskService;
import com.camelgames.doomsdayserver.service.UserDiligenceService;
import com.camelgames.doomsdayserver.service.UserRealmExciteService;
import com.camelgames.doomsdayserver.service.UserRealmTaskService;
import com.camelgames.doomsdayserver.service.UserStageTaskService;
import com.camelgames.doomsdayserver.service.UserSwitchService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.ZombiePetService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.doomsdayserver.service.building.BuildingOperator;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;

import java.util.ArrayList;
import java.util.List;

public class AllianceHelpService {

    public static AllianceHelpService instance;
    GameStorageManager storageManager;

    public AllianceHelpService() {
        instance = this;
    }

    public void create(AllianceHelpRequest request) {
        storageManager.create(request);
        updateAllianceMemberHelpCount(request.getAllianceId());
    }

    public void delete(AllianceHelpRequest request) {
        storageManager.delete(request);
        updateAllianceMemberHelpCount(request.getAllianceId());
    }

    public void update(AllianceHelpRequest request) {
        storageManager.update(request);
        updateAllianceMemberHelpCount(request.getAllianceId());
    }

    public void updateAllianceMemberHelpCount(long allianceId) {
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember member : members) {
            WorldUser user = WorldUserManager.getInstance().getUserWrite(member.getUserId());
            int count = AllianceHelpService.instance.getAllianceHelpListCount(user.getId());
            if (count != user.getLastUpdateHelpCount()) {
                user.setLastUpdateHelpCount(count);
                user.update();
                CommonResponse.getUpdate(user.getId()).helpCount = count;
            }
        }
    }

    public List<AllianceHelpRequest> getAllianceHelpList(long allianceId) {
        return storageManager.query(AllianceHelpRequest.class, allianceId);
    }

    public AllianceHelpRequest getAllianceHelpRequest(long allianceId, long requestId) {
        List<AllianceHelpRequest> list = this.getAllianceHelpList(allianceId);
        for (AllianceHelpRequest request : list) {
            if (request.getId() == requestId) {
                return request;
            }
        }
        return null;
    }

    public List<AllianceHelpRequest> getAllianceHelpListByUser(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        return getAllianceHelpList(user);
    }

    public List<AllianceHelpRequest> getAllianceHelpList(WorldUser user) {
        List<AllianceHelpRequest> list = new ArrayList<AllianceHelpRequest>();
        List<AllianceHelpRequest> requestList = AllianceHelpService.instance.getAllianceHelpList(user.getAllianceId());
        for (AllianceHelpRequest helpRequest : requestList) {
            if (!helpRequest.isHelped(user.getId())) {
                list.add(helpRequest);
            }
        }
        return list;
    }

    public int getAllianceHelpListCount(long userId) {
        List<AllianceHelpRequest> helpReqeusts = AllianceHelpService.instance.getAllianceHelpListByUser(userId);
        int helpCount = 0;
        for (AllianceHelpRequest request : helpReqeusts) {
            if (request.canHelp(userId))
                helpCount++;
        }
        return helpCount;
    }

    public AllianceHelpRequest getAllianceHelpRequest(long allianceId, Building building) {
        List<AllianceHelpRequest> list = this.getAllianceHelpList(allianceId);
        for (AllianceHelpRequest request : list) {
            if (building.getId() == request.getBuildingId()) {
                return request;
            }
        }
        return null;
    }

    public void removeAllUserAllianceHelpRequest(UserInfo user) {
        if (user.hasAlliance()) {
            List<AllianceHelpRequest> list = this.getAllianceHelpList(user.getAllianceId());
            for (AllianceHelpRequest request : list) {
                if (request.getUserId() == user.getId()) {
                    this.delete(request);
                }
            }
        }
    }

    public void requestHelp(UserInfo userInfo, long buildingId) {
        Building building = CityService.instance.getBuildingById(userInfo, buildingId);
        AllianceHelpRequest request = getAllianceHelpRequest(userInfo.getAllianceId(), building);
        if(building.getGid() == GlobalType.zombiePetBuilding.id()){
            requestHelpZombieExplore(userInfo,building);
        }else {
            // 己存在请求就直接忽略掉，不用报错
            if (request == null) {
                if (!building.isCanRequestHelp()) { // 当前不可生成请求帮助，且未成请求过，逻辑报错
                    throw RPCExceptions.error(RPCErrorType.ErrorDataError);
                }
                building.setCanRequestHelp(false);
                CityService.instance.update(building);
                request = new AllianceHelpRequest();
                request.setAllianceId(userInfo.getAllianceId());
                request.setBuildingId(building.getId());
                request.setBuildingGid(building.getGid());
                request.setUserId(building.getUserId());
                int totalCount = GlobalConf.instance.getAllianceHelpCount() + CityService.instance.getUserEffectValue(userInfo, TechEffectType.helpNumber);
                if (building.getGid() == GlobalType.cityHospital.id() && building.getStatus() == BuildingStatus.producing) {
                    UserSwitchService.instance.refreshAcceptHelp(userInfo.getId());
                    UserSwitch swi = UserSwitchService.instance.findByUserId(building.getUserId());
                    if (swi != null) {
                        totalCount = Math.min(swi.getAcceptHelpCount(), totalCount);
                    }
                }
                request.setTotalCount(totalCount);
                request.setHelpedCount(0);
                switch (building.getStatus()) {
                case upgrading:
                    request.setType(HelpRequestType.upgrade);
                    request.setValue1(building.getLevel());
                    break;
                case construct:
                    request.setType(HelpRequestType.construct);
                    break;
                case producing:
                    GlobalType type = GlobalType.get(building.getGid());
                    if (type == GlobalType.cityAcademy || type == GlobalType.cityVehicleFactory) {
                        request.setType(HelpRequestType.tech);
                        BuildingProduction product = building.getProduction().get(0);
                        request.setValue1(product.getProductionType());
                        request.setValue2(product.getProductionCount());
                    } else if (type == GlobalType.cityHospital) {
                        request.setType(HelpRequestType.heal);
                    } else if (type == GlobalType.citySoulForge) {
                        request.setType(HelpRequestType.synthEquip);
                        BuildingProduction product = building.getProduction().get(0);
                        request.setValue1(product.getProductionType());
                        request.setValue2(product.getProductionCount());
                    }
                    break;
                case demolishing:
                    request.setType(HelpRequestType.demolishing);
                    break;
                default:
                    break;
                }
                try {
                    this.create(request); // 有可能点快了出现了两次插入，数据库building字段是唯一键，会报错
                } catch (Exception e) {
                    throw RPCExceptions.error(RPCErrorType.ErrorDataError);
                }
            }
        }
    }

    public void requestHelpZombieExplore(UserInfo user, Building building) {
        AllianceHelpRequest request = getAllianceHelpRequest(user.getAllianceId(), building);
        // 己存在请求就直接忽略掉，不用报错
        if (request == null) {
            if (!building.isCanRequestHelp()) { // 当前不可生成请求帮助，且未成请求过，逻辑报错
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
            List<ZombiePet> zombiePets = ZombiePetService.instance.getZombiePets(user.getId());
            boolean exploreing = false;
            if(zombiePets != null && zombiePets.size() > 0){
                for(ZombiePet pet : zombiePets){
                    if(pet.getExploreStatus() == 1){
                        exploreing = true;
                        break;
                    }
                }
            }
            
            if(!exploreing)
                return;
            
            building.setCanRequestHelp(false);
            CityService.instance.update(building);
            request = new AllianceHelpRequest();
            request.setAllianceId(user.getAllianceId());
            request.setBuildingId(building.getId());
            request.setBuildingGid(building.getGid());
            request.setUserId(user.getId());
            int totalCount = GlobalConf.instance.getAllianceHelpCount() + CityService.instance.getUserEffectValue(user, TechEffectType.helpNumber);
            request.setTotalCount(totalCount);
            request.setHelpedCount(0);
            
            request.setType(HelpRequestType.zombieExploing);
 
            try {
                this.create(request); // 有可能点快了出现了两次插入，数据库building字段是唯一键，会报错
            } catch (Exception e) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        }
    }

    public void helpAllRequest(UserInfo user) {
        List<AllianceHelpRequest> requests = this.getAllianceHelpList(user.getAllianceId());
        for (AllianceHelpRequest request : requests) {
            helpRequest(user, request);
        }
    }

    public void helpRequest(UserInfo helper, AllianceHelpRequest request) {
        if(request.getBuildingGid() == GlobalType.zombiePetBuilding.id()){
            helpZombieExploreRequest(helper, request);
        }else {
            if (request.canHelp(helper.getId())) {
                UserInfo targetUser = AccountService.instance.getUserInfo(request.getUserId());
                Building building = CityService.instance.getBuildingById(targetUser, request.getBuildingId());
                if (building == null || building.isIdle() || building.isHarvest()) {
                    this.delete(request);
                } else {
                    request.setHelpedCount(request.getHelpedCount() + 1);
                    request.addHelper(helper.getId());
                    update(request);
                    int time = GlobalConf.instance.getAllianceHelpTime() + CityService.instance.getUserEffectValue(helper, TechEffectType.helpTime);
                    BuildingOperator.wrapBuildingOperator(building).speedUp(time);
                    RPCAcceptAllianceHelp.Response response = ViewService.instance.createAcceptAllianceHelpResponse(helper, request);
                    response.helpRequest.speedTime = time;
                    WorldMessageManager.instance.send(request.getUserId(), response);
                    
                    CityService.instance.addBuildTimeLeftLog(building, "alli_help");
                    UserSwitchService.instance.doAcceptHelp(building);
                }

                UserDailyTaskService.instance.record(helper, DailyTaskType.AllianceHelp, UserDailyTaskLog.DefaultTimes);
                AllianceMissionService.instance.recordMissionValue(helper.getId(), helper.getAllianceId(), AlliMissionType.HelpReq, 1);
                AllianceStageTaskService.instance.recordStageTask(helper.getAllianceId(), AllianceTaskType.HelpReq, 0);
                OpenServerActivityService.instance.recordAllianceHelpAndDonationStar(helper.getId(), OpenServerStarType.One);
                OpenServerActivityService.instance.recordAllianceHelpAndDonationStar(helper.getId(), OpenServerStarType.Two);
                UserStageTaskService.instance.recordStageTask(helper.getId(), StageTaskType.AllianceHelp, 1);
                UserDiligenceService.instance.record(helper.getId(), DiligenceType.AllianceHelp, 1);
                UserRealmExciteService.instance.recordAllianceHelpRequest(helper.getId());
                NewBattlePassService.instance.asynRecord(helper, NewBattlePassTaskType.AllianceHelp, 1);
                AllianceBountyActivityManager.instance.recordBounty(helper.getId(), GameEnums.allianceBountyTaskType.allianceHelp.id(), 1);
                EmergencyTrainingActivityService.instance.recordTask(helper.getId(), GameEnums.EmergencyTrainingTaskType.allianceHelp, 1);
                //黑五帮助
                ConnectLineActivityService.instance.recordTaskProgress(helper.getId(), TaskTypeEnum.ALLIANCE_HELP.id(), 1);

                //新手活动合集
                AcClActivityService.instance.recordTaskProgress(helper.getId(), TaskTypeEnum.ALLIANCE_HELP.id(), 1);

                UserRealmTaskService.instance.recordLog(helper.getId(), RealmTaskType.AllianceHelp, 1);
            }
        }
       
    }

    private void helpZombieExploreRequest(UserInfo herlper, AllianceHelpRequest request) {
        if (request.canHelp(herlper.getId())) {
            UserInfo targetUser = AccountService.instance.getUserInfo(request.getUserId());
            Building building = CityService.instance.getBuildingById(targetUser, request.getBuildingId());
            List<ZombiePet> zombiePets = ZombiePetService.instance.getZombiePets(targetUser.getId());
            ZombiePet exploringPet = null;
            boolean exploreing = false;
            if(zombiePets != null && zombiePets.size() > 0){
                for(ZombiePet pet : zombiePets){
                    if(pet.getExploreStatus() == 1){
                        exploreing = true;
                        exploringPet = pet;
                        break;
                    }
                }
            }
            
            if(!exploreing){
                this.delete(request);
            }else {
                request.setHelpedCount(request.getHelpedCount() + 1);
                request.addHelper(herlper.getId());
                update(request);
                int time = GlobalConf.instance.getAllianceHelpTime() + CityService.instance.getUserEffectValue(herlper, TechEffectType.helpTime);
                
                ZombiePetService.instance.speedUpExplore(exploringPet, time);
                
                RPCAcceptAllianceHelp.Response response = ViewService.instance.createAcceptAllianceHelpResponse(herlper, request);
                response.helpRequest.speedTime = time;
                WorldMessageManager.instance.send(request.getUserId(), response);
                
                CityService.instance.addBuildTimeLeftLog(building, "alli_help");
                
                ZombiePetService.instance.addExploreTimeLeftLog(exploringPet,"alli_help");
            }

            UserDailyTaskService.instance.record(herlper, DailyTaskType.AllianceHelp, UserDailyTaskLog.DefaultTimes);
            AllianceMissionService.instance.recordMissionValue(herlper.getId(), herlper.getAllianceId(), AlliMissionType.HelpReq, 1);
            AllianceStageTaskService.instance.recordStageTask(herlper.getAllianceId(), AllianceTaskType.HelpReq, 0);
            OpenServerActivityService.instance.recordAllianceHelpAndDonationStar(herlper.getId(), OpenServerStarType.One);
            OpenServerActivityService.instance.recordAllianceHelpAndDonationStar(herlper.getId(), OpenServerStarType.Two);
            UserStageTaskService.instance.recordStageTask(herlper.getId(), StageTaskType.AllianceHelp, 1);
            UserDiligenceService.instance.record(herlper.getId(), DiligenceType.AllianceHelp, 1);
            UserRealmExciteService.instance.recordAllianceHelpRequest(herlper.getId());
            AllianceBountyActivityManager.instance.recordBounty(herlper.getId(), GameEnums.allianceBountyTaskType.allianceHelp.id(), 1);
            EmergencyTrainingActivityService.instance.recordTask(herlper.getId(), GameEnums.EmergencyTrainingTaskType.allianceHelp, 1);
            UserRealmTaskService.instance.recordLog(herlper.getId(), RealmTaskType.AllianceHelp, 1);

            //黑五帮助
            ConnectLineActivityService.instance.recordTaskProgress(herlper.getId(), TaskTypeEnum.ALLIANCE_HELP.id(), 1);

            //新手活动合集
            AcClActivityService.instance.recordTaskProgress(herlper.getId(), TaskTypeEnum.ALLIANCE_HELP.id(), 1);

            ExpeditionWarPrepareService.instance.recordPrepareTask(herlper.getId(), TaskTypeEnum.ALLIANCE_HELP, 1);
        }
        
    }

    public void tryRemoveAllianceHelpRequest(Building building) {
        UserInfo userInfo = AccountService.instance.getUserInfo(building.getUserId());
        if (userInfo.hasAlliance()) {
            AllianceHelpRequest request = getAllianceHelpRequest(userInfo.getAllianceId(), building);
            if (request != null) {
                this.delete(request);
            }
        }
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

}
