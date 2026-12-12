package com.camelgames.doomsdayserver.schedule;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AllianceItemService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;


public class CheckAllianceChiefEvent extends ScheduleEvent {

    @Override
    public void exec() {
        List<Map> rows = GameStorageManager.getInstance().getDbTool().getList(
                "select alliance_id, max(member_rank) as max_rank from " + AllianceMember.EntryTableName + " group by alliance_id having max_rank < ?",
                new Object[] { ConstantConfig.alliance_member_rank5 });
        for (Map row : rows) {
            long allianceId = ((Number) row.get("alliance_id")).longValue();
            //            long maxRank = ((Number) row.get("max_rank")).longValue();
            //            if (maxRank == ConstantConfig.alliance_member_rank5) {
            //                continue;
            //            }
            AllianceMember chief = AllianceService.instance.getAllianceChief(allianceId);
            if (chief != null) {
                continue;
            }
            for (int rank = ConstantConfig.alliance_member_rank5; rank >= ConstantConfig.alliance_member_rank1; rank--) {
                int lastSyncTime = 0;
                List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
                for (AllianceMember mem : members) {
                    if (mem.getRank() != rank) {
                        continue;
                    }
                    UserInfo user = AccountService.instance.getUserInfo(mem.getUserId());
                    if (user != null && lastSyncTime <= user.getLastSyncTime()) {
                        lastSyncTime = user.getLastSyncTime();
                        chief = mem;
                    }
                }
                if (chief != null) {
                    break;
                }
            }
            if (chief != null) {
                AllianceService.instance.setRank(chief.getUserId(), ConstantConfig.alliance_member_rank5, "checkNoChief");
                AllianceItemService.instance.tryUpdateAlliShopTarget(chief.getAllianceId(), chief.getUserId());
                //CommonResponse.getUpdate(chief.getUserId()).uploadFlagTime = AllianceService.instance.getNextUploadTime(chief.getUserId());
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
