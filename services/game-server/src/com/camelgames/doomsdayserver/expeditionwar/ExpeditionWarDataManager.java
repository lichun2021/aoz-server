package com.camelgames.doomsdayserver.expeditionwar;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.battlechat.BattleChatService;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.cross.client.CrossAliBattleMessagePackCodecFactory;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionServerConfig;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionServerInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionServerInfoExt;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionStar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagServer;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.BattleChatSyncExpeditionWarEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ExpeditionWarPrepareService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.activity.common.ExpeditionWarActivityConf;
import com.camelgames.doomsdayserver.service.activity.common.ExpeditionWarActivityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

public class ExpeditionWarDataManager {

    public static ExpeditionWarDataManager instance = new ExpeditionWarDataManager();

    private ConcurrentMap<Integer, ExpeditionServerConfig> confMap = Maps.newConcurrentMap();
    private ConcurrentMap<Integer, ExpeditionServerInfo> infoMap = Maps.newConcurrentMap();
    private ConcurrentMap<Long, ExpeditionWar> warMap = Maps.newConcurrentMap();
    private ExpeditionServerInfoExt infoExt = null;
    private ConcurrentMap<Integer, ExpeditionStar> starMap = Maps.newConcurrentMap();
    private ConcurrentMap<Long, ExpeditionWarFlagServer> flagServerMap = Maps.newConcurrentMap();

    public synchronized void loadConfMap() {
        ConcurrentMap<Integer, ExpeditionServerConfig> map = Maps.newConcurrentMap();
        List<ExpeditionServerConfig> list = ExpeditionWarDbToolManager.instance.findAllExpeditionServerConfigList();
        for (ExpeditionServerConfig l : list) {
            map.put(l.getId(), l);
        }
        this.confMap = map;
    }

    public synchronized void loadInfoMap() {
        ConcurrentMap<Integer, ExpeditionServerInfo> map = Maps.newConcurrentMap();
        List<ExpeditionServerInfo> list = ExpeditionWarDbToolManager.instance.findAllExpeditionServerInfoList();
        for (ExpeditionServerInfo l : list) {
            map.put(l.getId(), l);
        }
        this.infoMap = map;
    }

    public synchronized void loadInfoExtMap() {
        infoExt = ExpeditionWarDbToolManager.instance.findExpeditionServerInfoExt();
    }

    public synchronized void loadWarMap() {
        ConcurrentMap<Long, ExpeditionWar> map = Maps.newConcurrentMap();
        List<ExpeditionWar> list = ExpeditionWarDbToolManager.instance.findAllExpeditionWarList();
        for (ExpeditionWar l : list) {
            map.put(l.getId(), l);
            if (!BattleChatService.instance.closeExpeditionWarBattleChat()) {
                if (l.getFight1() > Time.nowLong()) {
                    BattleChatSyncExpeditionWarEvent.submitEvent(l.getId(), l.getFight1(), false);
                }
                if (l.getFight3End() > Time.nowLong()) {
                    BattleChatSyncExpeditionWarEvent.submitEvent(l.getId(), l.getFight3End(), true);
                }
            }
        }
        this.warMap = map;
    }

    public synchronized void loadStarMap() {
        ConcurrentMap<Integer, ExpeditionStar> map = Maps.newConcurrentMap();
        List<ExpeditionStar> list = ExpeditionWarDbToolManager.instance.findAllExpeditionStarList();
        for (ExpeditionStar l : list) {
            map.put(l.getId(), l);
        }
        this.starMap = map;
    }

    public synchronized void loadFlagServerMap() {
        ConcurrentMap<Long, ExpeditionWarFlagServer> map = Maps.newConcurrentMap();
        List<ExpeditionWarFlagServer> list = ExpeditionWarDbToolManager.instance.findExpeditionWarFlagServerList();
        for (ExpeditionWarFlagServer l : list) {
            map.put(l.getId(), l);
        }
        this.flagServerMap = map;
    }

    public void createConnections() {
        for (ExpeditionServerConfig conf : this.confMap.values()) {
            try {
                CrossServerProxy.instance.createConnection(conf, new CrossAliBattleMessagePackCodecFactory(), "ExpedtionWarDataManager");
            } catch (Throwable exp) {
                LoggerService.error("checkExpeditionServer error serverId" + conf.getId() + "  details: " + exp.getMessage());
            }
        }
    }

    public void trySyncExpeditionPrepare() {
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        if (Objects.nonNull(war)) {
            ExpeditionWarActivityConf activityConf = ExpeditionWarActivityManager.instance.getActById(war.getActivityId());
            if (Objects.nonNull(activityConf)) {
                boolean hasPrepare = ExpeditionWarPrepareService.instance.hasPrepareAllianceActivity();
                if (hasPrepare) {
                    long startOfDay = Time.startOfDay(war.getFight1());
                    long startTime = startOfDay + activityConf.getStartOffset() * Time.Minute;
                    long endTime = startOfDay + activityConf.getEndOffset() * Time.Minute;
                    long duration = Time.Minute;
                    if (Time.nowLong() > endTime && Time.nowLong() - duration < endTime) {
                        syncActivityExhibition(activityConf, true);
                    } else if (Time.nowLong() > startTime && Time.nowLong() - duration < startTime) {
                        syncActivityExhibition(activityConf, false);
                    }

                    if (Time.nowLong() > startTime && Time.nowLong() < endTime)
                        ExpeditionWarPrepareService.instance.initExpeditionWarPrepare(war);
                    if (Time.nowLong() > endTime) {
                        ExpeditionWarPrepareService.instance.endExpeditionWarPrepare(war);
                    }
                }
            }
        }
    }

    public void syncActivityExhibition(ExpeditionWarActivityConf conf, boolean delete) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        if (delete) {
            for (Long userId : allUser) {
                CommonResponse.get(userId).addDeleteView(ActivityExhibitionItem.class, ExpeditionWarActivityConf.ExpeditionWarPrepareActivityId);
            }
        } else {
            for (Long userId : allUser) {
                UserInfo user = AccountService.instance.getUserInfo(userId);
                if (Objects.nonNull(user)) {
                    CommonResponse.get(userId).addCreateView(conf.toPrepareExhibitionItem(userId));
                    CommonResponse.getUpdate(userId).viewExpeditionWarPreparePayment = PaymentService.instance.createExpeditionWarPaymentView(user);
                }
            }
        }
        LoggerService.debug("sync expedition prepare activity. expedition activityId: %d, delete: %b", conf.getId(), delete);
    }

    public ConcurrentMap<Integer, ExpeditionServerConfig> getConfMap() {
        return confMap;
    }

    public ConcurrentMap<Integer, ExpeditionServerInfo> getInfoMap() {
        return infoMap;
    }

    public ConcurrentMap<Long, ExpeditionWar> getWarMap() {
        return warMap;
    }

    public ExpeditionServerInfo findInfo(int serverId) {
        return this.infoMap.get(serverId);
    }

    public ExpeditionWar findWar(long warId) {
        return this.warMap.get(warId);
    }

    public void addWar(ExpeditionWar war) {
        this.warMap.put(war.getId(), war);
    }

    public int findMinBattleServer() {
        return GameUtility.min(this.confMap.keySet());
    }

    public boolean hasBattleSvr(int battleSvrId) {
        return this.confMap.containsKey(battleSvrId);
    }

    public ExpeditionServerInfoExt getInfoExt() {
        return infoExt;
    }

    public String getKingdomStr(int serverId) {
        ExpeditionServerInfo info = this.findInfo(serverId);
        return info != null && !info.getKingdomName().isEmpty() ? info.getKingdomStr() : "#" + serverId;
    }

    public ExpeditionStar findStar(int starId) {
        return this.starMap.get(starId);
    }

    public ExpeditionWarFlagServer findServerFlag(long warId, int serverId) {
        for (ExpeditionWarFlagServer l : this.flagServerMap.values()) {
            if (l.getWarId() == warId && l.getServerId() == serverId) {
                return l;
            }
        }
        return null;
    }

}
