package com.camelgames.doomsdayserver.crossmine;

import java.util.List;
import java.util.concurrent.ConcurrentMap;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.cross.client.CrossAliBattleMessagePackCodecFactory;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.crossmine.bean.CrossMineNewsFeed;
import com.camelgames.doomsdayserver.crossmine.bean.CrossMineServerConfig;
import com.camelgames.doomsdayserver.messagepack.messages.view.crossmine.ViewMineNewsFeed;
import com.camelgames.doomsdayserver.schedule.RefreshCrossMineServerStatus;
import com.camelgames.doomsdayserver.schedule.RefreshCrossMineUserCountEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class CrossMineDataManager {

    public static CrossMineDataManager instance = new CrossMineDataManager();

    private ConcurrentMap<Integer, CrossMineServerConfig> serverConfMap = Maps.newConcurrentMap();
    private int mineServerId = 0;
    private int groupId;

    private long lastStatusTime;

    private boolean serverOpen = false;

    /*
     * 缓存的矿区动态记录,按照id倒序排列，每1分钟刷新一次
     */
    private volatile List<CrossMineNewsFeed> cachedNewsFeed = Lists.newArrayList();

    /**
     * 上一次完全刷新矿区动态的时间
     */
    private long lastFullRefreshNewsFeedTime = 0;

    private final static int MAX_FEED_COUNT = 1000; //本地最多缓存的矿区动态数量
    private final static int QUERY_FEED_COUNT = 20; //矿区动态每次查询的数量

    public synchronized void loadServerConfigMap() {
        ConcurrentMap<Integer, CrossMineServerConfig> temp = Maps.newConcurrentMap();
        List<CrossMineServerConfig> list = CrossMineDbToolManager.instance.findServerConfigList();

        if (list != null && list.size() > 0) {
            for (CrossMineServerConfig l : list) {
                temp.put(l.getId(), l);
            }
        }
        this.serverConfMap = temp;
    }

    public synchronized void loadServerMapping() {
        mineServerId = CrossMineDbToolManager.instance.findMineServerId(ConstantConfig.server_id);
        this.groupId = CrossMineDbToolManager.instance.findGroupId(ConstantConfig.server_id);
    }

    public void createConnections() {
        for (CrossMineServerConfig conf : serverConfMap.values()) {
            try {
                boolean success = CrossServerProxy.instance.createConnection(conf, new CrossAliBattleMessagePackCodecFactory(), "CrossMineDataManager");
                if (success) {
                    ScheduleEventManager.instance.submit(new RefreshCrossMineUserCountEvent(15 * Time.Second));
                }
            } catch (Throwable exp) {
                LoggerService.error("checkCrossMineServer error serverId" + conf.getId() + "  details: " + exp.getMessage());
            }
        }
    }

    public int getMineServerId() {
        return mineServerId;
    }


    public boolean isServerOpen() {
        if (lastStatusTime == 0 || Time.nowLong() - lastStatusTime > 10 * Time.Minute) {
            return false;
        }
        return serverOpen;
    }

    public void setServerStatus(int serverId, boolean serverOpenNew) {
        if (serverId == mineServerId) {
            LoggerService.debug("cross mine server {} new open status {}", serverId, serverOpenNew);
            if (serverOpenNew != serverOpen || this.lastStatusTime == 0) {
                this.serverOpen = serverOpenNew;
                ScheduleEventManager.instance.submit(new RefreshCrossMineServerStatus(null));
            }
            this.lastStatusTime = Time.nowLong();
        }
    }

    public synchronized void refreshNewsFeed() {
        boolean fullRefresh = false;
        if (Time.nowLong() - this.lastFullRefreshNewsFeedTime > Time.Hour) { //每一小时做一次全局的数据载入
            fullRefresh = true;
        }

        if (cachedNewsFeed.size() == 0) {
            fullRefresh = true;
        }
        List<CrossMineNewsFeed> list = CrossMineDbToolManager.instance.queryNewsFeed(this.groupId, fullRefresh ? 0 : cachedNewsFeed.get(0).getId(),
                MAX_FEED_COUNT);
        if (list.size() == MAX_FEED_COUNT) {
            fullRefresh = true;
        }

        if (fullRefresh) {
            this.cachedNewsFeed = list;
            this.lastFullRefreshNewsFeedTime = Time.nowLong();
        } else {
            int oldCount = Math.min(cachedNewsFeed.size(), MAX_FEED_COUNT - list.size());
            list.addAll(cachedNewsFeed.subList(0, oldCount));
            this.cachedNewsFeed = list;
        }
    }

    public List<CrossMineNewsFeed> queryNewsFeed(long userId, long startId) {
        List<CrossMineNewsFeed> list = this.cachedNewsFeed;

        int startIndex = 0;
        if (startId > 0) {
            startIndex = 0;
            while (startIndex < list.size() && list.get(startIndex).getId() >= startId) {
                startIndex++;
            }
        }
        List<CrossMineNewsFeed> resultList = Lists.newArrayList();
        for (int i = startIndex; i < list.size(); ++i) {
            CrossMineNewsFeed feed = list.get(i);
            if (feed.getAttackUserId() == userId || feed.getDefenceUserId() == userId) {
                continue;
            }
            resultList.add(feed);
            if (resultList.size() >= QUERY_FEED_COUNT) {
                break;
            }
        }
        return resultList;
    }

    public List<ViewMineNewsFeed> queryNewsFeedView(long userId, long startId) {
        List<ViewMineNewsFeed> viewList = Lists.newArrayList();
        List<CrossMineNewsFeed> feedList = queryNewsFeed(userId, startId);
        for (CrossMineNewsFeed feed : feedList) {
            ViewMineNewsFeed view = new ViewMineNewsFeed();
            view.id = feed.getId();
            view.newsType = feed.getNewsType();
            view.time = (int) (feed.getCreateTime() / 1000);
            view.attackWin = feed.isAttackWin();
            view.attackUser = feed.getAttackerView();
            view.defendUser = feed.getDefenderView();
            viewList.add(view);
        }
        return viewList;
    }
}
