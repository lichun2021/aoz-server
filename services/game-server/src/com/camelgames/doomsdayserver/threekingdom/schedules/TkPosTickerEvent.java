package com.camelgames.doomsdayserver.threekingdom.schedules;

import java.util.List;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.bean.activity.common.threekingdom.ThreeKingdomActivityConf;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.activity.common.threekingdom.ThreeKingdomActivityManager;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomDataManager;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomDbToolManager;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAct;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomGrade;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWar;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarRealm;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class TkPosTickerEvent extends ScheduleEvent {

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        if (act == null) {
            return;
        }
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        if (conf == null) {
            return;
        }

        long now = Time.nowLong();
        long startOfDay = Time.startOfDay(now);
        long offset = now - startOfDay;
        if ((offset >= 16 * Time.Hour && offset <= 16 * Time.Hour + Time.Minute)
                || (offset >= 22 * Time.Hour && offset <= 22 * Time.Hour + Time.Minute)) {

            if (act.canLayout()) {
                checkLayout(act);
            }
        }

        if ((offset >= 17 * Time.Hour && offset <= 17 * Time.Hour + Time.Minute)
                || (offset >= 23 * Time.Hour && offset <= 23 * Time.Hour + Time.Minute)) {
            if (act.inFight()) {
                checkFight(act);
            }
        }
    }

    private void checkFight(ThreeKingdomAct act) {
        List<ThreeKingdomGrade> grades = ThreeKingdomDataManager.instance.getGrades(act.getActId());
        if (grades == null || grades.size() == 0) {
            return;
        }
        int currentGrade = act.getCurrentGrade();
        for (ThreeKingdomGrade grade : grades) {
            if (grade.getServerId() == ConstantConfig.server_id && grade.getGrade() == currentGrade) {
                List<ThreeKingdomWar> wars = ThreeKingdomDbToolManager.instance.getCurrentWarList(grade.getAllianceId(), act.getActId(), Time.startOfDay(Time.nowLong()));
                boolean needSend = false;
                for (ThreeKingdomWar war : wars) {
                    List<ThreeKingdomWarRealm> matches = ThreeKingdomDbToolManager.instance.findWarRealm(war.getId());

                    int attackScore = 0;
                    List<ThreeKingdomWarRealm> defRealms = Lists.newArrayList();
                    for (ThreeKingdomWarRealm r : matches) {
                        if (r.getAttAllianceId() == grade.getAllianceId()) {
                            attackScore = r.getAtkScore();
                        } else {
                            defRealms.add(r);
                        }
                    }
                    needSend = sendAllianceBraodcast(attackScore, defRealms);
                }
                if (needSend) {
                    ScheduleEventManager.instance.submit(new ScheduleEvent() {
                        @Override
                        public void exec() {
                            AllianceChat chatMsg = ChatService.instance.addSystemTkWarMessage(grade.getAllianceId(), "newgvg_tip62");
                            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
                        }
                    });
                }

            }
        }
    }

    private boolean sendAllianceBraodcast(int atkScore, List<ThreeKingdomWarRealm> defRealms) {
        for (ThreeKingdomWarRealm def : defRealms) {
            if (def.getAtkScore() > atkScore) {
                return true;
            }
        }

        return false;
    }

    private void checkLayout(ThreeKingdomAct act) {
        List<ThreeKingdomGrade> grades = ThreeKingdomDataManager.instance.getGrades(act.getActId());
        if (grades == null || grades.size() == 0) {
            return;
        }
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        int currentGrade = act.getCurrentGrade();
        for (ThreeKingdomGrade grade : grades) {
            if (grade.getServerId() == ConstantConfig.server_id && grade.getGrade() == currentGrade) {
                int count = ThreeKingdomDbToolManager.instance.getFormationCountInNodeJDBC(grade.getAllianceId(), grade.getActId());
                if (count < conf.getPeopleMax()) {
                    ScheduleEventManager.instance.submit(new ScheduleEvent() {
                        @Override
                        public void exec() {
                            AllianceChat chatMsg = ChatService.instance.addSystemTkWarMessage(grade.getAllianceId(), "newgvg_tip61");
                            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
                        }
                    });
                }
            }
        }
    }

}
