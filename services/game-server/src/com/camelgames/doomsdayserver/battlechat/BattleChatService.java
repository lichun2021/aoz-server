package com.camelgames.doomsdayserver.battlechat;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.ConnectionHandle;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatServerConfig;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatShare;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatTopicContentText;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatTopicContentTextTranslate;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.trans.TransBasic;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryGiveFlowerConf;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.client.CrossAliBattleMessagePackCodecFactory;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarDataManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarDbToolManager;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopic;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopicComment;
import com.camelgames.doomsdayserver.royalwar.RoyalWarDbToolManager;
import com.camelgames.doomsdayserver.royalwar.RoyalWarService;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryGiveFlowerActivityManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.doomsdayserver.trans.TranslateCacher;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import org.apache.commons.lang.StringUtils;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 跨服战场聊天,服务器通过battle_chat_func表的标记位控制功能的开启
 * 
 * 涉及到两个服务器数据交互,所以采用客户端每隔5秒钟主动拉的方式来更新数据
 * 
 * 巅峰,新远征,时空的warId有可能会冲突, 所以用battleId=warId*10000+warType的方式来唯一区分一场战斗
 */
public class BattleChatService implements ConnectionHandle {

    public static BattleChatService instance = new BattleChatService();

    private ConcurrentMap<Integer, BattleChatServerConfig> serverConfMap = Maps.newConcurrentMap();
    private final ConcurrentHashMap<Long, Integer> giveFlowerLastChatTimeMap = new ConcurrentHashMap<Long, Integer>();
    private final ConcurrentHashMap<Long, Integer> giveFlowerLastCommentTimeMap = new ConcurrentHashMap<Long, Integer>();
    private final ConcurrentHashMap<Long, Integer> giveFlowerLastShareTimeMap = new ConcurrentHashMap<Long, Integer>();
    private int closeAlliBattleChatFlag = 0;// 1:开启 0:关闭
    private int closeSpaceWarChatFlag = 0;// 1:开启 0:关闭
    private int closeExpeditionWarChatFlag = 0;// 1:开启 0:关闭
    private int closeRoyalWarChatFlag = 0;// 1:开启 0:关闭
    private int closeGiveFlowerChatFlag = 0;// 1:开启 0:关闭


    public JdbcDBTool getWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

    public BattleChatShare getBattleChatShare(long id) {
        return this.getReadDbTool().get(BattleChatShare.class, id);
    }

    public void updateBattleChatTypes() {
        List<Long> userIds = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : userIds) {
            CommonResponse.getUpdate(userId).battleChatTypes = this.getBattleChatWarTypes(userId);
        }
    }

    public void onBootstrap() {
        loadInitData();

        ScheduleEventManager.instance.submitWithFixedDelay(new ScheduleEvent() {
            @Override
            public void exec() {
                loadInitData();
            }

            @Override
            public String getId() {
                return BattleChatService.class.getSimpleName();
            }
        }, Time.Minute, Time.Second * 5);
    }

    private void loadInitData() {
//        int newCloseAlliBattleChatFlag = 0;
//        int newCloseSpaceWarChatFlag = 0;
//        int newCloseExpeditionWarChatFlag = 0;
//        List<Map> rows = this.getReadDbTool().getList("select * from battle_chat_func where server_id=" + ConstantConfig.server_id, new Object[] {});
//        for (Map row : rows) {
//            newCloseAlliBattleChatFlag = ((Number) row.get("alli_battle")).intValue();
//            newCloseSpaceWarChatFlag = ((Number) row.get("space_war")).intValue();
//            newCloseExpeditionWarChatFlag = ((Number) row.get("expedition_war")).intValue();
//        }
//        this.closeAlliBattleChatFlag = newCloseAlliBattleChatFlag;
//        this.closeSpaceWarChatFlag = newCloseSpaceWarChatFlag;
//        this.closeExpeditionWarChatFlag = newCloseExpeditionWarChatFlag;
    	
    	this.closeExpeditionWarChatFlag = 1;
        this.closeRoyalWarChatFlag = 1;
        this.closeGiveFlowerChatFlag = 1;

        ConcurrentMap<Integer, BattleChatServerConfig> map = Maps.newConcurrentMap();
        List<BattleChatServerConfig> svrList = this.getReadDbTool().queryList("select * from " + BattleChatServerConfig.EntryTableName + " where status=1", BattleChatServerConfig.class,
                new Object[] {});
        for (BattleChatServerConfig l : svrList) {
            map.put(l.getId(), l);
        }
        this.serverConfMap = map;
    }

    public void createConnections() {
        for (BattleChatServerConfig conf : serverConfMap.values()) {
            try {
                CrossServerProxy.instance.createConnection(conf, new CrossAliBattleMessagePackCodecFactory(), "BattleChatService");
            } catch (Throwable exp) {
                LoggerService.error("checkBttleChatServer error serverId" + conf.getId() + "  details: " + exp.getMessage());
            }
        }
    }

    public boolean closeAlliBattleBattleChat() {
        return this.closeAlliBattleChatFlag == 0;
    }

    public boolean closeSpaceWarBattleChat() {
        return this.closeSpaceWarChatFlag == 0;
    }

    public boolean closeExpeditionWarBattleChat() {
        return this.closeExpeditionWarChatFlag == 0;
    }

    public boolean closeRoyalWarBattleChat() {
        return this.closeRoyalWarChatFlag == 0;
    }

    public boolean closeGiveFlowerBattleChat() {
        return this.closeGiveFlowerChatFlag == 0;
    }

    public List<Integer> getBattleChatWarTypes(long userId) {
        List<Integer> ret = Lists.newArrayList();
        if (!closeAlliBattleBattleChat()) {
            AlliBattle alliBattle = getValidAlliBattle(userId);
            if (alliBattle != null) {
                ret.add(BattleChatType.AlliBattle.id());
            }
        }
        if (!closeSpaceWarBattleChat()) {
            SpaceWar spaceWar = getValidSpaceWar();
            if (spaceWar != null) {
                ret.add(BattleChatType.SpaceWar.id());
            }
        }
        if (!closeExpeditionWarBattleChat()) {
            ExpeditionWar expeditionWar = getValidExpeditionWar();
            if (expeditionWar != null) {
                ret.add(BattleChatType.ExpeditionWar.id());
            }
        }
//        if (!closeRoyalWarBattleChat()) {
//            RoyalWar war = RoyalWarService.instance.getCurrentWar();
//            if (war != null) {
//                ret.add(BattleChatType.RoyalWar.id());
//            }
//        } 不需要吃鸡聊天，后面需要再增加
        if (!closeGiveFlowerBattleChat()) {
            FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
            if (conf != null) {
                int cityLevel = CityService.instance.getCityLevel(userId);
                if (cityLevel >= conf.getNeedCityLevel()) {
                    ret.add(BattleChatType.GiveFlower.id());
                }
            }
        }
        if (ret.isEmpty()) {
            ret.add(0);
        }
        return ret;
    }

    public long getBattleChatWarId(long userId, int warType) {
        BattleChatType t = IdEnum.get(BattleChatType.class, warType);
        long warId = 0l;
        switch (t) {
        case AlliBattle: {
            AlliBattle alliBattle = getValidAlliBattle(userId);
            if (alliBattle != null) {
                warId = alliBattle.getId();
            }
        }
            break;
        case SpaceWar: {
            SpaceWar spaceWar = getValidSpaceWar();
            if (spaceWar != null) {
                warId = spaceWar.getId();
            }
        }
            break;
        case ExpeditionWar: {
            ExpeditionWar expeditionWar = getValidExpeditionWar();
            if (expeditionWar != null) {
                warId = expeditionWar.getActivityId() * 100000L + expeditionWar.getSeasonIdx();
            }
        }
            break;
        case RoyalWar: {
            RoyalWar war = RoyalWarService.instance.getCurrentWar();
            if (war != null) {
                warId = war.getId();
            }
        }
            break;
        case GiveFlower: {
            FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
            if (conf != null) {
                warId = conf.id() * 1000 + conf.getServerGroupId(ConstantConfig.server_id);
            }
        }
            break;
        }
        return warId;
    }

    /**
     * 这个方法只在创建话题,评论的时候调用
     */
    public List<Integer> getBattleChatServerIds(long userId, int warType) {
        List<Integer> ret = Lists.newArrayList();
        BattleChatType t = IdEnum.get(BattleChatType.class, warType);
        switch (t) {
        case AlliBattle: {
            AlliBattle war = getValidAlliBattle(userId);
            Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d wartype %d is null", userId, warType);
            ret = Lists.newArrayList(war.getAttackServerId(), war.getDefendServerId());
        }
            break;
        case SpaceWar: {
            SpaceWar war = getValidSpaceWar();
            Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d wartype %d is null", userId, warType);
            Assertion.isTrue(war.getAttackServerId() == ConstantConfig.server_id || war.getDefendServerId() == ConstantConfig.server_id, RPCErrorType.ErrorDataError,
                    "user %d space wartype %d chat error", userId, warType);
            ret = Lists.newArrayList(war.getAttackServerId(), war.getDefendServerId());
        }
            break;
        case ExpeditionWar: {
            ExpeditionWar war = getValidExpeditionWar();
            Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d wartype %d is null", userId, warType);
            List<Integer> warServers = ExpeditionWarDbToolManager.instance.findValidServerByWarIds(war.getActivityId(), war.getSeasonIdx());
            Assertion.isTrue(warServers.contains(ConstantConfig.server_id), RPCErrorType.ErrorDataError, "user %d expedition wartype %d chat error", userId, warType);
            // ret.addAll(warServers); 表的数据量太大没法改字段长度,所以这个给注释掉了
        }
            break;
        case RoyalWar: {
            RoyalWar war = RoyalWarService.instance.getCurrentWar();
            Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d wartype %d is null", userId, warType);
            List<Integer> warServers = RoyalWarDbToolManager.instance.findFlagServerIdsList(war.getId());
            Assertion.isTrue(warServers.contains(ConstantConfig.server_id), RPCErrorType.ErrorDataError, "user %d royal wartype %d chat error", userId, warType);
            ret.addAll(warServers);
        }
            break;
        case GiveFlower: {
            FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
            Assertion.notNull(conf, RPCErrorType.ErrorDataError, "user %d wartype %d is null", userId, warType);
            List<Integer> servers = conf.getGroupServers(conf.getGroupId());
            ret.addAll(servers);
        }
            break;
        }
        return ret;
    }

    private AlliBattle getValidAlliBattle(long userId) {
        AlliBattle alliBattle = AlliBattleDataManager.instance.getCurrentBattle(userId);
        return alliBattle != null && Time.nowLong() >= alliBattle.getDeclareTime() - GlobalConf.instance.getJoinAlliBattleTime() * Time.Minute && Time.nowLong() <= alliBattle.getFinishTime()
                ? alliBattle : null;
    }

    private SpaceWar getValidSpaceWar() {
        SpaceWar spaceWar = SpaceWarService.instance.getCurrentWar();
        return spaceWar != null && spaceWar.isFight() ? spaceWar : null;
    }

    private ExpeditionWar getValidExpeditionWar() {
        Multimap<String, ExpeditionWar> wars = ArrayListMultimap.create();
        for (ExpeditionWar war : ExpeditionWarDataManager.instance.getWarMap().values()) {
            wars.put(war.getActivityId() + "_" + war.getSeasonIdx(), war);
        }
        for (Map.Entry<String, Collection<ExpeditionWar>> entry : wars.asMap().entrySet()) {
            long st = entry.getValue().stream().mapToLong(l -> l.getStartTime()).min().getAsLong();
            long et = entry.getValue().stream().mapToLong(l -> l.getEndTime()).max().getAsLong();
            if (st <= Time.nowLong() && Time.nowLong() <= et) {
                return entry.getValue().stream().sorted(Comparator.comparing(ExpeditionWar::getId)).findFirst().get();
            }
        }
        return null;
    }

    public int findMinBattleServer() {
        return GameUtility.min(serverConfMap.keySet());
    }

	@Override
	public void onDisconnected(int serverId) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void onConnected(int serverId) {
		// TODO Auto-generated method stub
		
	}
	
	public <T extends TransBasic> T getText(Class<T> clazz, long id) {
        if (id == -1) {
            return null;
        }
        T text = TranslateCacher.instance.findText(clazz, id);
        if (text == null) {
            text = this.getReadDbTool().get(clazz, id);
            if (text != null) {
                TranslateCacher.instance.addToCache(text);
            }
        }
        return text;
    } 
	
	public void fillTopicComment(ViewTopicComment comment, GameLanguage lan) {
	    if (comment.textId != -1) {
            BattleChatTopicContentText contentText = getText(BattleChatTopicContentText.class, comment.textId);
            if (contentText != null) {
                GameLanguage fromLan = contentText.getDefaultLan();
                comment.content = contentText.getText(fromLan);
                if (lan != fromLan) {
                    comment.content2 = this.getTopicContentTextTranslateStr(contentText.getId(), lan.id());
                    if (StringUtils.isEmpty(comment.content2) || StringUtils.equals(comment.content, comment.content2)) {
                        comment.content2 = null;
                    }
                }
            }
	    }
	}
	
	public void fillTopicContent(ViewTopic topic, GameLanguage lan) {
	    if (topic.textId != -1) {
	        BattleChatTopicContentText contentText = getText(BattleChatTopicContentText.class, topic.textId);
	        if (contentText != null) {
                GameLanguage fromLan = contentText.getDefaultLan();
                topic.content = contentText.getText(fromLan);
                if (lan != fromLan) {
                    topic.content2 = this.getTopicContentTextTranslateStr(contentText.getId(), lan.id());
                    if (StringUtils.isEmpty(topic.content2) || StringUtils.equals(topic.content, topic.content2)) {
                        topic.content2 = null;
                    }
                }
            }
	    }
	}
	
	public BattleChatTopicContentTextTranslate findTopicContentTextTranslate(long contentId, int lan) {
        List<BattleChatTopicContentTextTranslate> list = this.getReadDbTool().findBy(BattleChatTopicContentTextTranslate.class, "content_id", contentId);
        for (BattleChatTopicContentTextTranslate l : list) {
            if (l.getTranLan() == lan) {
                return l;
            }
        }
        return null;
    }
    
    public String getTopicContentTextTranslateStr(long contentId, int lan) {
        BattleChatTopicContentTextTranslate tran = this.findTopicContentTextTranslate(contentId, lan);
        return tran == null ? "" : tran.getTranText();
    }

    public boolean isUserMojoOk(UserInfo user, int type) {
        if (type == BattleChatType.GiveFlower.id()) {
            FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
            if (conf != null) {
                return user.getMojoAndFreeMojo() >= conf.getChatCost();
            }
        } else {
            return user.getMojoAndFreeMojo() >= GlobalConf.instance.getBattleChatTopic();
        }
        return false;
    }

    public void checkGiveFlowerChatFrequency(long userId, int CD) {
        int time = this.giveFlowerLastChatTimeMap.getOrDefault(userId, 0);
        Assertion.isTrue(Time.nowInt() - time >= CD, RPCErrorType.ErrorActivityGiveFlowerChat, "user %d chat too much", userId);
        this.giveFlowerLastChatTimeMap.put(userId, Time.nowInt());
    }

    public int getGiveFlowerNextChatTime(long userId) {
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
        if (conf != null) {
            int CD = conf.getChatCD();
            int time = this.giveFlowerLastChatTimeMap.getOrDefault(userId, 0);
            return Math.min(CD, Math.max(0, time + CD - Time.nowInt()));
        }
        return 0;
    }

    public void checkGiveFlowerCommentFrequency(long userId, int CD) {
        int time = this.giveFlowerLastCommentTimeMap.getOrDefault(userId, 0);
        Assertion.isTrue(Time.nowInt() - time >= CD, RPCErrorType.ErrorActivityGiveFlowerChat, "user %d commment too much", userId);
        this.giveFlowerLastCommentTimeMap.put(userId, Time.nowInt());
    }

    public int getGiveFlowerNextCommentTime(long userId) {
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
        if (conf != null) {
            int CD = conf.getChatCD();
            int time = this.giveFlowerLastCommentTimeMap.getOrDefault(userId, 0);
            return Math.min(CD, Math.max(0, time + CD - Time.nowInt()));
        }
        return 0;
    }

    public void checkGiveFlowerShareFrequency(long userId, int CD) {
        int time = this.giveFlowerLastShareTimeMap.getOrDefault(userId, 0);
        Assertion.isTrue(Time.nowInt() - time >= CD, RPCErrorType.ErrorActivityGiveFlowerChat, "user %d share too much", userId);
        this.giveFlowerLastShareTimeMap.put(userId, Time.nowInt());
    }

    public int getGiveFlowerNextShareTime(long userId) {
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
        if (conf != null) {
            int CD = conf.getChatCD();
            int time = this.giveFlowerLastShareTimeMap.getOrDefault(userId, 0);
            return Math.min(CD, Math.max(0, time + CD - Time.nowInt()));
        }
        return 0;
    }

}
