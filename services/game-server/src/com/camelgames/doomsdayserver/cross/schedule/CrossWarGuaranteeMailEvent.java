package com.camelgames.doomsdayserver.cross.schedule;

import java.util.List;
import java.util.Set;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.mail.CrossWarGuaranteeMail;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.cross.AlliBattleDBToolManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceExt;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.Time;

public class CrossWarGuaranteeMailEvent extends ScheduleEvent {

    public CrossWarGuaranteeMailEvent() {
        super(0);
    }

    @Override
    public void exec() {
        long now = Time.nowLong();
        long currentWeek = Time.startOfWeek(now);
        if (now <= currentWeek + Time.Day * 3)
            return;
        if (!AlliBattleService.instance.isOpenAlliBattle())
            return;
        // 巅峰开启后第二周再检查
        if (Time.startOfWeek(ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second + Time.Day * 7 * GlobalConf.instance.getAlliBattleOpenCondition()) + Time.Week * 2 > now)
            return;
        List<Long> all = AlliBattleDBToolManager.instance.getReadDbTool().getJdbcTemplate().queryForList("select a.id from " + CrossAlliance.EntryTableName + " as a , " + CrossAllianceExt.EntryTableName
                + " as e where a.id=e.id and a.server_id=" + ConstantConfig.server_id + " and (e.lose_count + e.win_count)>0", Long.class);
        List<Long> def = AlliBattleDBToolManager.instance.getReadDbTool().getJdbcTemplate().queryForList("select defend_alliance_id from " + AlliBattle.EntryTableName + " where defend_server_id="
                + ConstantConfig.server_id + " and week_start=" + (currentWeek - Time.Week), Long.class);
        all.removeAll(def);
        for (long allianceId : all) {
            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
            if (alliance == null || alliance.getGuaranteeTime() == currentWeek) {
                continue;
            }
            alliance.setGuaranteeTime(currentWeek);
            AllianceService.instance.update(alliance);

            Set<Long> mems = AllianceService.instance.getAllianceMemberIdList(allianceId);
            for (long userId : mems) {
                CrossWarGuaranteeMail mail = new CrossWarGuaranteeMail();
                mail.setUserId(userId);
                mail.setReceiver(userId);
                mail.setMailType(MailType.CrossWarGuarantee);
                mail.setReward(RewardUtil.toList(GlobalConf.instance.getCrossWarGuaranteeRewards()));
                mail.setAllianceId(allianceId);
                mail.setWeek(currentWeek);
                if (mail.getReward().size() > 0) {
                    MailService.instance.createRewardMail(mail);
                } else {
                    MailService.instance.createNewMail(mail);
                }
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
