package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.ZombiePet;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.doomsdayserver.service.ZombiePetService;
import com.camelgames.doomsdayserver.service.alliance.AllianceHelpService;
import com.camelgames.tools.Time;

public class FinishZombiePetExploreEvent extends ScheduleEvent {
    long userId;
    int petGid;

    @Override
    public void exec() {
        ZombiePet pet = ZombiePetService.instance.getZombiePet(userId, petGid);
        if(pet == null || pet.getExploreStatus() != 1){
            return;
        }
        
        if (pet != null && pet.getExploreStatus() == 1) {
            pet.setExploreStatus(2);//可收获状态
            LoggerService.debug("FinishZombiePetExploreEvent setStatus harvest now {}",Time.nowLong());
//            ZombiePetService.instance.refreshZombiePetExploreRewards(userId,true);
            ZombiePetService.instance.updateZombiePet(pet);
            UserInfo user = AccountService.instance.getUserInfo(userId);
            Building building = CityService.instance.getBuilding(user, GlobalType.zombiePetBuilding.id());
            AllianceHelpService.instance.tryRemoveAllianceHelpRequest(building);
            
            OfflineMsgService.instance.recordMessage(userId, NoticeType.ZombiePetExploreFinish, petGid);
        } else {
            if(pet != null){
                LoggerService.error("FinishZombiePetExploreEvent pet status wrong  ! user={} petGid={} ,status = {}", userId, petGid, pet.getExploreStatus());
            }
        }
    }

    public FinishZombiePetExploreEvent(long userId, int petGid, long finishExploreTime) {
        super(finishExploreTime - Time.nowLong());
        LoggerService.debug("FinishZombiePetExploreEvent finishExploreTime {} now {}",finishExploreTime,Time.nowLong());
        this.petGid = petGid;
        this.userId = userId;
    }

    @Override
    public void onFailed(Throwable e) {
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() +userId + "_" + petGid;
    }
}
