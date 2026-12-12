package com.camelgames.doomsdayserver.schedule;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPowerStatistic;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class ReplaceAllianceChiefEvent extends ScheduleEvent {

    @SuppressWarnings("rawtypes")
    @Override
    public void exec() {
        try {
            int chiefExpireTime = (int) ((Time.nowLong() - GlobalConf.instance.getAllianceChiefExpireDay() * Time.Day) / 1000);
            int memberExpireTime = (int) ((Time.nowLong() - GlobalConf.instance.getAllianceMemberExpireDay() * Time.Day) / 1000);
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            List<Map> rows = dbTool.getList("select a.id, b.alliance_id from " + UserInfo.EntryTableName + " as a inner join " + AllianceMember.EntryTableName
                    + " as b where a.id = b.user_id and b.member_rank=" + ConstantConfig.alliance_member_rank5 + " and a.last_sync_time < " + chiefExpireTime, new Object[] {});
            // 找到5天没有连续登陆的联盟和盟主
            for (Map row : rows) {
                long chiefId = ((Number) row.get("id")).longValue();
                long allianceId = ((Number) row.get("alliance_id")).longValue();

                long newChiefId = UserInfo.NO_USER;
                for (int rank = ConstantConfig.alliance_member_rank4; rank >= ConstantConfig.alliance_member_rank1; rank--) {
                    if (newChiefId != UserInfo.NO_USER)
                        break;
                    String sql = "select d.id as id, sum(e.troop+e.building+e.academy_tech+e.defence+e.equip+e.pure) as power from (select a.id from " + AllianceMember.EntryTableName
                            + " as b inner join " + UserInfo.EntryTableName + " as a where a.id = b.user_id and b.member_rank=" + rank + " and b.alliance_id=" + allianceId + " and a.last_sync_time>"
                            + memberExpireTime + ") as d left join " + UserPowerStatistic.EntryTableName + " as e on d.id=e.user_id group by id order by power desc limit 1";
                    List<Map> memberSize = dbTool.getList(sql, new Object[] {});
                    for (Map r : memberSize) {
                        newChiefId = ((Number) r.get("id")).longValue();
                        break;
                    }
                }

                if (newChiefId == UserInfo.NO_USER)
                    continue;

                AllianceService.instance.setRank(newChiefId, ConstantConfig.alliance_member_rank5, "ReplaceAllianceChiefEvent");
                AllianceService.instance.setRank(chiefId, ConstantConfig.alliance_member_rank1, "ReplaceAllianceChiefEvent");
                WorldAllianceManager.getInstance().refreshAlliance(allianceId);
                WorldAllianceManager.getInstance().getAllianceLogger(allianceId).addChangeChiefEvent(newChiefId);

                // 被替换下来的盟主会收到相关邮件信息：由于你长时间未登录，被降职为成员。
                Mails.sendReplaceAllianceChiefMail(allianceId, chiefId, chiefId, newChiefId);

                // 替换上来的盟主会收到相关邮件信息：由于盟主长时间未登录，你被任命位盟主了！带领你的联盟一起走向辉煌吧
                Mails.sendReplaceAllianceChiefMail(allianceId, newChiefId, chiefId, newChiefId);
            }
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }
}
