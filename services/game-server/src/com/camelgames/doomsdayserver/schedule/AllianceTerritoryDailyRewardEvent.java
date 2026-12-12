package com.camelgames.doomsdayserver.schedule;

import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.TerritoryManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class AllianceTerritoryDailyRewardEvent extends ScheduleEvent {

    public AllianceTerritoryDailyRewardEvent() {
        super(0);
    }

    @Override
    public void exec() {
        try {
            long now = Time.nowLong();
            Calendar calendar = Time.calendar(now);
            if (calendar.get(Calendar.HOUR_OF_DAY) >= 5) {
                JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
                Set<Long> allianceIds = Sets.newHashSet();
                List<Map> list = dbTool.getList("select id, last_territory_reward_time from " + AllianceInfo.EntryTableName, new Object[] {});
                for (Map<?, ?> row : list) {
                    long id = ((Number) row.get("id")).longValue();
                    long lastTerritoryRewardTime = ((Number) row.get("last_territory_reward_time")).longValue();
                    if (Time.isSameDay(now, lastTerritoryRewardTime))
                        continue;
                    if (allianceIds.size() >= Math.max(20, list.size() / 60))
                        continue;
                    allianceIds.add(id);
                }

                Map<Integer, Float> coefficientMap = Maps.newHashMap();
                for (int rank = ConstantConfig.alliance_member_rank1; rank <= ConstantConfig.alliance_member_rank5; rank++) {
                    coefficientMap.put(rank, GlobalConf.instance.getAllianceTerritoryRankCoefficient().get(ConstantConfig.alliance_member_rank5 - rank));
                }
                for (long allianceId : allianceIds) {
                    AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
                    alliance.setLastTerritoryRewardTime(now);
                    AllianceService.instance.update(alliance);

                    int territory = TerritoryManager.instance.getAllianceTerritories(allianceId, false).length;
                    if (territory == 0)
                        continue;

                    List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
                    for (AllianceMember member : members) {
                        if (!WorldUserManager.getInstance().isActiveUser(member.getUserId())) {
                            LoggerService.debug("AllianceTerritoryDailyRewardEvent, user {} not active user and no territory mail!", member.getUserId());
                            continue;
                        }
                        List<Reward> rewards = Lists.newArrayList();
                        for (Reward temp : GlobalConf.instance.getAllianceTerritoryBaseReward()) {
                            int gid = temp.getId();
                            int level = temp.getLevel();
                            int count = (int) (temp.getCount() * territory * coefficientMap.get(member.getRank()));
                            if (count > 0)
                                rewards.add(new Reward(gid, level, count));
                        }

                        if (rewards.size() > 0)
                            Mails.sendAllianceTerritoryMail(allianceId, member.getUserId(), rewards, territory, (int) (now / Time.Second));
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }
}
