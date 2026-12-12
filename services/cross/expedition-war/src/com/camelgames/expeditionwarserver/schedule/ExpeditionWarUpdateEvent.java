package com.camelgames.expeditionwarserver.schedule;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.expeditionwarserver.service.ExpeditionWarFlagService;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.BattleChatCate;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.battlechat.BattleChatType;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatTopic;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatTopicContentText;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ExpeditionRealmScoreConf;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagServer;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;

public class ExpeditionWarUpdateEvent extends ExpeditionScheduleEvent {

    private long warId;

    public ExpeditionWarUpdateEvent(long warId) {
        super(Time.Second);
        this.warId = warId;
    }

    @Override
    public void exec() {
        try {
            ExpeditionWar war = ExpeditionService.instance.findExpeditionWar(warId);
            if (war == null) {
                LoggerService.debug("expedition_war " + warId + " is null");
                return;
            } else {
                ExpeditionWarStatus cur = war.getWarStatus();
                if (cur == ExpeditionWarStatus.Cancel)
                    return;

                long now = Time.nowLong();
                if (now < war.getFight1()) {
                    cur = ExpeditionWarStatus.Wait1;
                } else if (now < war.getFight1End()) {
                    cur = ExpeditionWarStatus.Fight1;
                } else if (now < war.getFight2()) {
                    cur = ExpeditionWarStatus.Wait2;
                } else if (now < war.getFight2End()) {
                    cur = ExpeditionWarStatus.Fight2;
                } else if (now < war.getFight3()) {
                    cur = ExpeditionWarStatus.Wait3;
                } else if (now < war.getFight3End()) {
                    cur = ExpeditionWarStatus.Fight3;
                } else if (now < war.getEndTime()) {
                    cur = ExpeditionWarStatus.WaitFinish;
                } else if (war.getEndTime() <= now) {
                    cur = ExpeditionWarStatus.Finish;
                }
                if (war.getWarStatus() != cur) {
                    LoggerService.debug("expedition_war" + warId + " update status event, old:" + war.getWarStatus().name() + " new:" + cur.name());
                    war.setWarStatus(cur);
                    ExpeditionService.instance.updateExpeditionWar(war);
                }
                if (war.getWinServer() == 0 && war.inFinishStage()) { // 结算联盟排名
                    List<ExpeditionWarFlagServer> flags = ExpeditionWarFlagService.instance.findFlagServer(war.getId());
                    Collections.sort(flags, new Comparator<ExpeditionWarFlagServer>() {
                        @Override
                        public int compare(ExpeditionWarFlagServer f1, ExpeditionWarFlagServer f2) {
                            long s1 = f1.getScore1() + f1.getScore2() + f1.getScore3();
                            long s2 = f2.getScore1() + f2.getScore2() + f2.getScore3();
                            if (s1 - s2 == 0) {
                                return Integer.compare(f1.getServerId(), f2.getServerId());
                            }
                            return Long.compare(s2, s1);
                        }
                    });
                    StringBuilder sb = new StringBuilder();
                    for (int rank = 1; rank <= flags.size(); rank++) {
                        ExpeditionWarFlagServer flag = flags.get(rank - 1);
                        if (rank == 1) {
                            war.setWinServer(flag.getServerId());
                            ExpeditionService.instance.updateExpeditionWar(war);
                        }
                        if (flag.isNoUse()) {
                            continue;
                        }
                        int addScore = 0;
                        ExpeditionRealmScoreConf conf = ConfigManager.getInstance().getExpeditionRealmScoreConfMap().get(rank);
                        if (conf != null) {
                            addScore = conf.getScore(war.getWarType());
                        }
                        if (addScore == 0) {
                            continue;
                        }
                        flag.setWarScore(addScore);
                        ExpeditionWarFlagService.instance.updateFlag(flag);
                        sb.append(ExpeditionService.instance.getKingdomStr(flag.getServerId()) + ",");
                        LoggerService.error("log_expedition_war_flag_server warId:{} serverId:{} warScore:{}", warId, flag.getServerId(), flag.getWarScore());
                    }
//                    String contentString = ExpeditionService.instance.getKingdomStr(war.getWinServer());
                    long chatWarId = war.getActivityId() * 100000L + war.getSeasonIdx();
                    long chatBattleId = chatWarId * 10000 + BattleChatType.ExpeditionWar.id();
//                    BattleChatTopicContentText topicContent = ExpeditionService.instance.createTopicContextText(IdEnum.get(GameLanguage.class, GameLanguage.en_US.id()), contentString);
                    BattleChatTopic topic = new BattleChatTopic();
                    topic.setBattleId(chatBattleId);
                    topic.setWarId(chatWarId);
                    topic.setWarType(BattleChatType.ExpeditionWar);
                    ViewUserSimple viewUser = new ViewUserSimple();
                    viewUser.id = UserInfo.ADMIN_USER;
                    viewUser.name = "admin";
                    topic.setCreateUser(viewUser);
                    topic.setTextId(-1);
                    topic.setDefaultText("");
                    topic.setEwServers(war.getSeasonIdx(), sb.toString());
                    topic.setCate(BattleChatCate.ExpeditionTop1.id());
                    ExpeditionService.instance.createTopic(topic);
                }
            }
        } catch (Throwable e) {
            LoggerService.error("update expedition_war " + warId + " error", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + warId;
    }

}
