package com.camelgames.doomsdayserver.valleywar.schedules;

import java.util.Calendar;
import java.util.List;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.ValleyWarActivityManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDataManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDbToolManager;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAct;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyGrade;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWar;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarNode;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarUser;
import com.camelgames.tools.Time;

public class ValleyWarPosTickerEvent extends ScheduleEvent {

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        if (act == null) {
            return;
        }
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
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
//        Calendar calendar = Calendar.getInstance();
//        calendar.setTimeInMillis(now);
//        if (calendar.get(Calendar.MINUTE) % 5 == 0) {
//            if (act.canLayout()) {
//                LoggerService.debug("ValleyWarPosTickerEvent canLayout");
//                checkLayout(act);
//            }
//        } else if (calendar.get(Calendar.MINUTE) % 5 == 3) {
//            if (act.inFight()) {
//                LoggerService.debug("ValleyWarPosTickerEvent inFight");
//                checkFight(act);
//            }
//        }
    }
    
    private void checkFight(ValleyAct act) {
        List<ValleyGrade> grades = ValleyWarDataManager.instance.getGrades(act.getActId());
        if (grades == null || grades.size() == 0) {
            return;
        }
        int currentGrade = act.getCurrentGrade();
        for (ValleyGrade grade : grades) {
            if (grade.getServerId() == ConstantConfig.server_id && grade.getGrade() == currentGrade) {
                List<ValleyWar> wars = ValleyWarDbToolManager.instance.getCurrentWarList(grade.getAllianceId(), act.getActId(), Time.startOfDay(Time.nowLong()));
                boolean needSend = false;
                for (ValleyWar war : wars) {
                    if (war.getAttAllianceId() == grade.getAllianceId()) {
                        boolean incomplete = false;
                        List<ValleyWarNode> nodes = ValleyWarDbToolManager.instance.findValleyWarNodes(war.getId());
                        for (ValleyWarNode node : nodes) {
                            if (node.getWinUserId() == 0) {
                                incomplete = true;
                                break;
                            }
                        }
                        if (incomplete) {
                            long defWarId = 0;
                            for (ValleyWar w : wars) {
                                if (w.getAttAllianceId() == war.getDefAllianceId() && w.getDefAllianceId() == war.getAttAllianceId()) {
                                    defWarId = w.getId();
                                    break;
                                }
                            }
                            if (defWarId > 0) {
                                int attackerCount = 0;
                                List<ValleyWarNode> defNodes = ValleyWarDbToolManager.instance.findValleyWarNodes(defWarId);
                                for (ValleyWarNode node : defNodes) {
                                    if (node.getUserId() > 0) {
                                        attackerCount++;
                                    }
                                }
                                List<ValleyWarUser> users = ValleyWarDbToolManager.instance.findValleyWarUser(war.getId());
                                int deadCount = 0;
                                for (ValleyWarUser user : users) {
                                    if (user.getNewSoliders() == null || user.getNewSoliders().size() == 0) {
                                        deadCount++;
                                    }
                                }
                                if (deadCount < attackerCount) {
                                    needSend = true;
                                }
                            }
                        }
                    }
                    if (needSend) {
                        break;
                    }
                }
                if (needSend) {
                    ScheduleEventManager.instance.submit(new ScheduleEvent() {
                        @Override
                        public void exec() {
                            AllianceChat chatMsg = ChatService.instance.addSystemValleyWarMessage(grade.getAllianceId(), "gvg_tips_86");
                            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
                        }
                    }); 
                }
                
            } 
        }
    }
    
    private void checkLayout(ValleyAct act) {
        List<ValleyGrade> grades = ValleyWarDataManager.instance.getGrades(act.getActId());
        if (grades == null || grades.size() == 0) {
            return;
        }
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        int currentGrade = act.getCurrentGrade();
        for (ValleyGrade grade : grades) {
            if (grade.getServerId() == ConstantConfig.server_id && grade.getGrade() == currentGrade) {
                int count = ValleyWarDbToolManager.instance.getFormationCountInNodeJDBC(grade.getAllianceId(), grade.getActId());
                if (count < conf.getPeopleMax()) {
                    ScheduleEventManager.instance.submit(new ScheduleEvent() {
                        @Override
                        public void exec() {
                            AllianceChat chatMsg = ChatService.instance.addSystemValleyWarMessage(grade.getAllianceId(), "gvg_tips_85");
                            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
                        }
                    });
                }
            }
        }
    }

}
