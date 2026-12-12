package com.camelgames.doomsdayserver.cross.schedule;

import com.camelgames.doomsdayserver.battlechat.BattleChatService;
import com.camelgames.doomsdayserver.catchfish.CatchFishDataManager;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarDataManager;
import com.camelgames.doomsdayserver.crosslaba.CrossLabaDataManager;
import com.camelgames.doomsdayserver.crossmine.CrossMineDataManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarDataManager;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingDataManager;
import com.camelgames.doomsdayserver.legendwar.LegendWarDataManager;
import com.camelgames.doomsdayserver.nppa.NppaDataManager;
import com.camelgames.doomsdayserver.race.AlliVsDataManager;
import com.camelgames.doomsdayserver.royalwar.RoyalWarDataManager;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDataManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDataManager;

public class CheckBattleServerConnectionEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            LoggerService.debug("CheckBattleServerConnectionEvent");
            AlliBattleDataManager.instance.createConnections();
        } catch (Throwable e) {
            LoggerService.error("check AlliBattleDataManager error " + e.getMessage());
        }
        try {
            LoggerService.debug("CheckAlliVsServerConnectionEvent");
            AlliVsDataManager.instance.createConnections();
        } catch (Throwable e) {
            LoggerService.error("check AlliVsDataManager error " + e.getMessage());
        }
        try {
            LoggerService.debug("CheckCrossKingdomWarServerConnectionEvent");
            CrossKingdomWarDataManager.instance.createConnections();
        } catch (Throwable e) {
            LoggerService.error("check CrossKingdomWarDataManager error " + e.getMessage());
        }
        try {
            LoggerService.debug("CheckLegendWarServerConnectionEvent");
            LegendWarDataManager.instance.createConnections();
        } catch (Throwable e) {
            LoggerService.error("check LegendWarDataManager error " + e.getMessage());
        }
        try {
            LoggerService.debug("CheckExpeditionWarServerConnectionEvent");
            ExpeditionWarDataManager.instance.createConnections();
        } catch (Throwable e) {
            LoggerService.error("check LegendWarDataManager error " + e.getMessage());
        }
        try {
            LoggerService.debug("CheckBattleChatServerConnectionEvent");
            BattleChatService.instance.createConnections();
        } catch (Throwable e) {
            LoggerService.error("check BattleChatServerConnection error " + e.getMessage());
        }

        try {
            LoggerService.debug("CheckCrossLabaServerConnectionEvent");
            CrossLabaDataManager.instance.createConnections();
        } catch (Throwable e) {
            LoggerService.error("check CrossLabaDataManager error " + e.getMessage());
        }

        try {
            LoggerService.debug("CheckCrossMineServerConnectionEvent");
            CrossMineDataManager.instance.createConnections();
        } catch (Throwable e) {
            LoggerService.error("check CrossMineDataManager error " + e.getMessage());
        }

        try {
            LoggerService.debug("CheckNppaServerConnectionEvent");
            NppaDataManager.instance.createConnections();
        } catch (Throwable e) {
            LoggerService.error("check CrossNppaDataManager error " + e.getMessage());
        }
        
        try {
            LoggerService.debug("CheckValleyWarServerConnectionEvent");
            ValleyWarDataManager.instance.createConnections();
        } catch (Throwable e) {
            LoggerService.error("check ValleyWarDataManager error " + e.getMessage());
        }
        
        try {
            LoggerService.debug("CheckGroupPurchasingServerConnectionEvent");
            GroupPurchasingDataManager.instance.createConnections();
        } catch (Throwable e) {
            LoggerService.error("check GroupPurchasingDataManager error " + e.getMessage());
        }
        
        try {
            LoggerService.debug("CheckCatchFishServerConnectionEvent");
            CatchFishDataManager.instance.createConnections();
        } catch (Exception e) {
            LoggerService.error("check CatchFishCrossDataManager error " + e.getMessage());
        }

        try {
            LoggerService.debug("CheckRoyalWarServerConnectionEvent");
            RoyalWarDataManager.instance.createConnections();
        } catch (Exception e) {
            LoggerService.error("check RoyalWarDataManager error " + e.getMessage());
        }
        
        try {
            LoggerService.debug("CheckSurvivalWarServerConnectionEvent");
            SurvivalWarDataManager.instance.createConnections();
        } catch (Exception e) {
            LoggerService.error("check SurvivalWarDataManager error " + e.getMessage());
        }
    }

    @Override
    public String getId() {
        return this.getClass().getName();
    }

}
