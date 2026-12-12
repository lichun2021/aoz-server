package com.camelgames.doomsdayserver.crosskingdomwar;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class CrossKingdomWarChatManager {

    public static CrossKingdomWarChatManager instance = new CrossKingdomWarChatManager();

    private static long previewTime = GlobalConf.instance.getKingdomCrossWarPreviewTime();
    private static long endviewTime = GlobalConf.instance.getKingdomCrossWarMoveCityTime();

    private List<Long> open = Lists.newArrayList();
    private List<Long> close = Lists.newArrayList();

    public boolean isCrossKingdomWarChatOpen(long allianceId) {
        long now = Time.nowLong();
        CrossKingdomWar currentWar = CrossKingdomWarService.instance.getCurrentWar();
        if (currentWar != null && currentWar.getStartTime() - previewTime <= now && now <= currentWar.getFinishTime() + endviewTime) {
            if (currentWar.isAllianceInWar(allianceId)) {
                return true;
            }
        }
        return false;
    }

    public void check() {
        for (CrossKingdomWar war : CrossKingdomWarDataManager.instance.getWarMap().values()) {
            int crossKingdomWarChatOpen = -1;
            long now = Time.nowLong();
            if (war.getStartTime() - previewTime - Time.Minute <= now && now <= war.getStartTime() - previewTime + Time.Minute && !open.contains(war.getId())) {
                crossKingdomWarChatOpen = 1;
                open.add(war.getId());
            }
            if (war.getFinishTime() + endviewTime - Time.Minute <= now && now <= war.getFinishTime() + endviewTime + Time.Minute && !close.contains(war.getId())) {
                crossKingdomWarChatOpen = 0;
                close.add(war.getId());
            }
            if (crossKingdomWarChatOpen > -1) {
                List<Long> users = queryFromSql(war);
                for (long userId : users) {
                    CommonResponse.getUpdate(userId).crossKingdomWarChatOpen = crossKingdomWarChatOpen;
                }
            }
        }
    }

    public void joinAlliance(long userId, long allianceId) {
        boolean isOpen = isCrossKingdomWarChatOpen(allianceId);
        if (isOpen) {
            CommonResponse.getUpdate(userId).crossKingdomWarChatOpen = 1;
        }
    }

    public void leaveAlliance(long userId, long allianceId) {
        boolean isOpen = isCrossKingdomWarChatOpen(allianceId);
        if (isOpen) {
            CommonResponse.getUpdate(userId).crossKingdomWarChatOpen = 0;
        }
    }

    public List<Long> getAllJoinedUser() {
        long now = Time.nowLong();
        CrossKingdomWar war = CrossKingdomWarService.instance.getCurrentWar();
        if (war != null && war.getStartTime() - previewTime <= now && now <= war.getFinishTime() + endviewTime) {
            return queryFromSql(war);
        }
        return new ArrayList<Long>();
    }

    private List<Long> queryFromSql(CrossKingdomWar war) {
        List<Long> users = Lists.newArrayList();
        List<Long> alliances = war.isDefSvrInWar() ? war.getDefendAlliance() : war.getAttackAlliance();
        if (alliances.size() > 0) {
            users = GameStorageManager.getInstance().getDbTool().getJdbcTemplate().queryForList("select user_id from " + AllianceMember.EntryTableName + " where alliance_id in (" + GameUtility
                    .convertListToString(alliances) + ")", Long.class);
        }
        return users;
    }

}
