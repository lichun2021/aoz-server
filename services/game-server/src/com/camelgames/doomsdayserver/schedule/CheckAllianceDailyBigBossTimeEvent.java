package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.AllianceDailyBigBossAlli;
import com.camelgames.doomsdayserver.bean.AllianceDailyBigBossTime;
import com.camelgames.doomsdayserver.bean.AllianceDailyBigBossUser;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.AllianceDailyBigBossMail;
import com.camelgames.doomsdayserver.configs.AllianceDailyBigBossConstantConf;
import com.camelgames.doomsdayserver.configs.AllianceDailyBigBossRankConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AllianceDailyBigBossService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.storage.mysql.JdbcDBTool;

import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class CheckAllianceDailyBigBossTimeEvent extends ScheduleEvent {

    public CheckAllianceDailyBigBossTimeEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        checkTime();
        checkReward();
    }

    /**
     * 创建本轮,下轮,下下轮数据,防止在本轮和下轮中间首次打死25级怪时下下轮数据未生成bug
     */
    private void checkTime() {
        AllianceDailyBigBossConstantConf conf = ConfigManager.getInstance().getAllianceDailyBigBossConstantConf();
        for (int i = 0; i < 3; i++) {
            long startTime = Time.mondayOfCurrentWeek(Time.nowLong()) + conf.getLoopCD() * i;
            AllianceDailyBigBossTime bossTime = AllianceDailyBigBossService.instance.findBossTime(startTime);
            if (bossTime != null) {
                continue;
            }
            bossTime = new AllianceDailyBigBossTime();
            bossTime.setStartTime(startTime);
            bossTime.setEndTime(startTime + conf.getLoopCD());
            AllianceDailyBigBossService.instance.createBossTime(bossTime);
        }
    }

    private void checkReward() {
        List<AllianceDailyBigBossTime> bossTimes = AllianceDailyBigBossService.instance.findBossTimeList();
        for (AllianceDailyBigBossTime bossTime : bossTimes) {
            if (bossTime.getRewardTime() == 0 && bossTime.getEndTime() + Time.Minute * 3 <= Time.nowLong()) {
                JdbcDBTool dbTool = AllianceDailyBigBossService.instance.getStorageManager().getMysqlStorageProvider().getDbTool();
                List<Long> allianceIds = dbTool.getJdbcTemplate().queryForList("select alliance_id from " + AllianceDailyBigBossAlli.EntryTableName + " where start_time=" + bossTime.getStartTime(),
                        Long.class);
                for (long allianceId : allianceIds) {
                    List<Long> userIds = dbTool.getJdbcTemplate().queryForList("select user_id from " + AllianceDailyBigBossUser.EntryTableName + " where alliance_id=" + allianceId
                            + " and start_time=" + bossTime.getStartTime() + " order by damage desc, user_id asc", Long.class);
                    int rank = 1;
                    for (long userId : userIds) {
                        UserInfo user = AccountService.instance.getUserInfo(userId);
                        if (user == null || !user.isLocalUser() || user.getAllianceId() != allianceId) {
                            continue;
                        }

                        List<Reward> rwds = Lists.newArrayList();
                        for (AllianceDailyBigBossRankConf conf : ConfigManager.getInstance().getAllianceDailyBigBossRankConfList()) {
                            if (conf.getMin() <= rank && rank <= conf.getMax()) {
                                rwds.addAll(conf.getReward());
                            }
                        }
                        if (rwds.isEmpty()) {
                            continue;
                        }
                        AllianceDailyBigBossMail mail = new AllianceDailyBigBossMail();
                        mail.setReceiver(userId);
                        mail.setUserId(userId);
                        mail.setMailType(GameEnums.MailType.AllianceDailyBigBoss);
                        mail.setReward(RewardUtil.toList(rwds));
                        mail.setRank(rank);
                        MailService.instance.createRewardMail(mail);

                        rank++;
                    }
                }
                bossTime.setRewardTime(Time.nowLong());
                AllianceDailyBigBossService.instance.updateBossTime(bossTime);

                break;
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}