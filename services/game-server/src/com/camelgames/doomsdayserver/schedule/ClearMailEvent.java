package com.camelgames.doomsdayserver.schedule;

import java.util.List;
import java.util.Map;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.mail.GroupChatMail;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.mail.MailCo;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.SysMail;
import com.camelgames.doomsdayserver.bean.trans.TransBasic;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.world.MailManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class ClearMailEvent extends ScheduleEvent {

    private static final long INTERVAL_TIME = 5 * Time.Minute;

    public ClearMailEvent() {
        super(INTERVAL_TIME);
    }

    private int lastSuccessExpireTime = 0;
    private static final int MAX_DELETE_COUNT = 10000;

    @SuppressWarnings({ "rawtypes", "unchecked" })
    @Override
    public void exec() {
        try {
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            int expireTime = Time.nowInt() - (int) Time.Day * 7 * 2 / 1000;

            List<Map> idTypeList;
            boolean clearSpecialReward = SystemConfigService.instance.canClearSpecialRewardMail();
            if (clearSpecialReward) {
                /**
                 * 删除的条件： 1. 邮件是2周以前 2. 邮件没有奖励 3. 邮件有奖励，属于特定类型，并且玩家已经2周没有登录了
                 * 逻辑关系是 1 & （2 or 3)
                 */
                idTypeList = (List<Map>) dbTool.getJdbcTemplate().queryForList(
                        "select id, mail_type from " + MailCo.EntryTableName
                                + " where send_time <=? and send_time >=? and collect = 0 and (can_reward=0 || (mail_type in (?,?) and user_id in (select id from user_info where last_sync_time < ?))) limit ?",
                        new Object[] { expireTime, lastSuccessExpireTime, MailType.AllianceTerritory.id(), MailType.ActivityMonsterKilled.id(), expireTime,
                                MAX_DELETE_COUNT });
            } else {
                idTypeList = (List<Map>) dbTool.getJdbcTemplate()
                        .queryForList("select id, mail_type from " + MailCo.EntryTableName + " where can_reward=0 and send_time <=" + expireTime
                                + " and send_time >=" + lastSuccessExpireTime + " and collect = 0 limit " + MAX_DELETE_COUNT);
            }
            int count = 0;
            for (Map m : idTypeList) {
                long mailId = Long.parseLong(m.get("id").toString());
                int typeId = Integer.parseInt(m.get("mail_type").toString());
                GameEnum typeEnum = IdEnum.tryGet(MailType.class, typeId);
                if (typeEnum != null) {
                    deleteMail(dbTool, mailId, (MailType) typeEnum);
                    count++;
                }
            }
            if (count > 0) {
                LoggerService.info("clear mail event , send_time in {},{} count {}, clearSpecialReward {}", lastSuccessExpireTime, expireTime, count,
                        clearSpecialReward);
            }
            if (idTypeList.size() < MAX_DELETE_COUNT) {
                lastSuccessExpireTime = expireTime;
            }
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

    private void deleteMail(JdbcDBTool dbTool, long mailId, MailType mt) {
        MailBasic mb = MailService.instance.findById(MailManager.MailTypeCo.get(mt), -1, mailId);
        if (mb != null) {
            if (!(mb instanceof GroupChatMail) && !(mb instanceof SysMail)) {
                if (mb.getTitle() != TransBasic.NO_TEXT)
                    TextService.instance.delete(MailText.class, mb.getUserId(), mb.getTitle());
                if (mb.getContent() != TransBasic.NO_TEXT)
                    TextService.instance.delete(MailText.class, mb.getUserId(), mb.getContent());
            }
            dbTool.delete(mb);
        }
        MailCo co = MailService.instance.findById(MailCo.class, -1, mailId);
        if (co != null) {
            if (co.isCanReward()) {
                LoggerService.debug("ClearMailEvent remove mail with reward! id={}, user={}, type={}", co.getId(), co.getUserId(), co.getMailType().toString());
            }
            dbTool.delete(co);
        }
    }

}
