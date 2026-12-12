package com.camelgames.crosslabaserver.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.camelgames.Assertion;
import com.camelgames.crosslabaserver.GameStorageManager;
import com.camelgames.crosslabaserver.world.WorldLabaActManager;
import com.camelgames.crosslabaserver.world.WorldLabaAlli;
import com.camelgames.crosslabaserver.world.WorldLabaAlliManager;
import com.camelgames.crosslabaserver.world.WorldLabaMessage;
import com.camelgames.crosslabaserver.world.WorldLabaMessageManager;
import com.camelgames.crosslabaserver.world.WorldLabaUser;
import com.camelgames.crosslabaserver.world.WorldLabaUserManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.CrossLabaActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.CrossLabaActivityConf.CrossLabaConf;
import com.camelgames.doomsdayserver.bean.activity.common.CrossLabaActivityConf.CrossLabaGroupConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaActInfo;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaActMojoLog;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaActUser;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaAlliInfo;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCrossLabaTicker;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPlayLaba;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLabaPlayDada;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLabaTopUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLabaUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendUserInfo;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;

public class CrossLabaService {

    public static CrossLabaService instance;

    protected GameStorageManager storageManager;

    public CrossLabaService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createUser(CrossLabaUserInfo user) {
        this.storageManager.create(user);
    }

    public void updateUser(CrossLabaUserInfo user) {
        this.storageManager.update(user);
    }

    public CrossLabaUserInfo findUser(long userId) {
        return this.storageManager.get(CrossLabaUserInfo.class, userId);
    }

    public void createAlli(CrossLabaAlliInfo alli) {
        this.storageManager.create(alli);
    }

    public void updateAlli(CrossLabaAlliInfo alli) {
        this.storageManager.update(alli);
    }

    public CrossLabaAlliInfo findAlli(long userId) {
        return this.storageManager.get(CrossLabaAlliInfo.class, userId);
    }

    public void createActInfo(CrossLabaActInfo act) {
        this.storageManager.create(act);
    }

    public void updateActInfo(CrossLabaActInfo act) {
        this.storageManager.update(act);
    }

    public CrossLabaActInfo findActInfo(long activityId, long groupId) {
        List<CrossLabaActInfo> list = this.storageManager.query(CrossLabaActInfo.class, activityId);
        for (CrossLabaActInfo l : list) {
            if (l.getGroupId() == groupId) {
                return l;
            }
        }
        return null;
    }

    public void createActUser(CrossLabaActUser act) {
        this.storageManager.create(act);
    }

    public void updateActUser(CrossLabaActUser act) {
        this.storageManager.update(act);
    }

    public CrossLabaActUser findActUser(long userId, long activityId, long groupId) {
        List<CrossLabaActUser> list = this.storageManager.query(CrossLabaActUser.class, userId);
        for (CrossLabaActUser l : list) {
            if (l.getActivityId() == activityId && l.getGroupId() == groupId) {
                return l;
            }
        }
        return null;
    }

    public void updateAlliUserData(ViewLegendAlliInfo viewAlli, ViewLegendUserInfo viewUser) {
        if (viewAlli != null) {
            CrossLabaAlliInfo alli = this.findAlli(viewAlli.id);
            if (alli == null) {
                alli = new CrossLabaAlliInfo();
                alli.fillData(viewAlli);
                this.createAlli(alli);
            } else {
                alli.fillData(viewAlli);
                this.updateAlli(alli);
            }
            WorldLabaAlliManager.getInstance().refreshAlliance(alli.getId());
        }
        if (viewUser != null) {
            CrossLabaUserInfo user = this.findUser(viewUser.id);
            if (user == null) {
                user = new CrossLabaUserInfo();
                user.fill(viewUser);
                this.createUser(user);
            } else {
                user.fill(viewUser);
                this.updateUser(user);
            }
            WorldLabaUserManager.getInstance().refreshUser(user.getId());
        }
    }

    public ViewLabaUserData getLabaUserDataView(long userId, long activityId, long groupId, CrossLabaActUser userData) {
        CrossLabaActivityConf activityConf = WorldLabaActManager.getIntance().getConf(activityId);
        Assertion.notNull(activityConf, RPCErrorType.ErrorDataError, "user %d laba activity %d not exists", userId, activityId);

        CrossLabaActInfo labaActivity = this.findActInfo(activityId, groupId);
        Assertion.notNull(labaActivity, RPCErrorType.ErrorDataError, "user %d laba activity %d is null", userId, activityId);

        CrossLabaActUser actData = this.findActUser(userId, activityId, groupId);

        ViewLabaUserData labaData = new ViewLabaUserData();
        labaData.leftCount = activityConf.getDayPlayMaxCount() - actData.getDayCount();
        labaData.totalMojo = labaActivity.getMojo();
        labaData.maxReward = new Reward(GlobalType.freeMojo.getId(), 0, (int) (labaData.totalMojo * (activityConf.getGemRewardRate() / 100.0)));
        labaData.maxRewardGSGid = labaData.maxReward.getId();
        labaData.maxRewardGSLvl = labaData.maxReward.getLevel();
        labaData.maxRewardGSCnt = labaData.maxReward.getCount();
        labaData.maxRewardCount = WorldLabaActManager.getIntance().rewardCountMap[2][0];
        List<Integer> viewRewardIdList = new ArrayList<Integer>();
        boolean isShuffle = true;
        if (actData != null && actData.getLastReward() != null && actData.getLastReward().size() > 0) {
            for (Integer value : actData.getLastReward()) {
                CrossLabaConf labaConf = activityConf.getLabaConf(value);
                if (labaConf != null) {
                    viewRewardIdList.add(value);
                }
            }
            isShuffle = false;
        }
        viewRewardIdList = getViewRewardList(activityId, groupId, viewRewardIdList);
        if (isShuffle) {
            Collections.shuffle(viewRewardIdList);
        }
        labaData.viewRewards = parseRewardIdToRewardList(activityId, viewRewardIdList);
        for (Reward rwd : labaData.viewRewards) {
            labaData.viewRewardsGS.add(rwd.getId());
            labaData.viewRewardsGS.add(rwd.getLevel());
            labaData.viewRewardsGS.add(rwd.getCount());
        }
        labaData.history = Lists.newArrayList();
        /*List<CrossLabaActUser> list = CrossLabaManager.getUserData(activityId, groupId);
        // this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select
        // * from " + CrossLabaActUser.EntryTableName + " where activity_id=?
        // and group_id=? and reward_count>0 order by reward_time desc limit 3",
        // CrossLabaActUser.class, new Object[] { activityId, groupId });
        Map<Long, CrossLabaActUser> map = Maps.newHashMap();
        for (CrossLabaActUser l : list) {
            map.put(l.getUserId(), l);
        }*/

        Map<Long, CrossLabaActUser> map = CrossLabaManager.getUserData(activityId, groupId);

        if (userData != null) {
            map.put(userData.getUserId(), userData);
        }

        List<CrossLabaActUser> list = Lists.newArrayList();
        list.addAll(map.values());

        Collections.sort(list, new Comparator<CrossLabaActUser>() {
            @Override
            public int compare(CrossLabaActUser arg0, CrossLabaActUser arg1) {
                return Integer.compare(arg1.getRewardTime(), arg0.getRewardTime());
            }
        });
        for (CrossLabaActUser l : list) {
            if (labaData.history.size() >= 30) {
                continue;
            }
            ViewLabaTopUser view = new ViewLabaTopUser();
            WorldLabaUser worldUser = WorldLabaUserManager.getInstance().getUserRead(l.getUserId());
            WorldLabaAlli worldAlli = WorldLabaAlliManager.getInstance().getAllianceRead(worldUser.getAllianceId());
            view.user = new ViewUserSimple();
            view.user.id = worldUser.getId();
            view.user.name = worldUser.getName();
            view.user.icon = worldUser.getSystemIcon();
            view.user.customIcon = worldUser.getCustomIcon();
            view.user.serverId = worldUser.getServerId();
            view.user.level = worldUser.getUserLevel();
            view.user.language = worldUser.getLanguage().id();
            view.user.iconBox = worldUser.getIconBox();
            int cnServerId = GameUtility.transferServerIdByDataServerId(worldUser.getServerId());
            view.user.cnServerId = cnServerId > 0 ? cnServerId : null;

            if (worldAlli == null) {
                view.user.allianceId = 0l;
            } else {
                view.user.allianceId = worldUser.getAllianceId();
                view.user.allianceShortName = worldAlli.getShortName();
            }
            view.time = l.getRewardTime();
            view.count = l.getRewrdCount() * l.getRate();
            labaData.history.add(view);
        }
        return labaData;
    }

    public List<Integer> getViewRewardList(long activityId, long groupId, List<Integer> oldRewardList) {
        CrossLabaActivityConf activityConf = WorldLabaActManager.getIntance().getConf(activityId);
        Assertion.notNull(activityConf, RPCErrorType.ErrorDataError, "user laba activity is finished");
        CrossLabaActInfo labaActivity = this.findActInfo(activityId, groupId);
        Assertion.notNull(labaActivity, RPCErrorType.ErrorDataError, "laba activity data is null");
        if (oldRewardList == null) {
            oldRewardList = new ArrayList<Integer>();
        }
        List<CrossLabaConf> list = new ArrayList<CrossLabaConf>(activityConf.getLabaList());
        if (oldRewardList.size() == 0) {
            int ind = findSpecialRewardIndex(list);
            if (ind != -1) {
                for (int i = 0; i < Math.min(CrossLabaActivityConf.max_reward_count, CrossLabaActivityConf.special_reward_view_count); ++i) {
                    oldRewardList.add(list.get(ind).getId());
                }
                list.remove(ind);
            }
        }

        while (oldRewardList.size() < CrossLabaActivityConf.max_reward_count) {
            int ind = new Random().nextInt(list.size());
            CrossLabaConf newConf = list.get(ind);
            list.remove(ind);
            if (!oldRewardList.contains(newConf.getId())) {
                int showCount = getShowCountByRewardCount(activityId, groupId, 0);
                for (int i = 0; i < showCount && oldRewardList.size() < CrossLabaActivityConf.max_reward_count; i++) {
                    oldRewardList.add(newConf.getId());
                }
            }
        }
        return oldRewardList;
    }

    private int findSpecialRewardIndex(List<CrossLabaConf> list) {
        for (int i = 0; i < list.size(); ++i) {
            if (list.get(i).getGid() == CrossLabaActivityConf.special_reward_gid) {
                return i;
            }
        }
        return -1;
    }

    public int getShowCountByRewardCount(long activityId, long groupId, int rewardCount) {
        if (rewardCount == 0) {
            int showCount = 0;
            showCount = WorldLabaActManager.getIntance().getRandom(activityId, groupId).nextInt(4);
            return (showCount < 3) ? 1 : 2;
        }
        for (int i = 0; i < WorldLabaActManager.getIntance().rewardCountMap.length; i++) {
            if (rewardCount == WorldLabaActManager.getIntance().rewardCountMap[i][0]) {
                return WorldLabaActManager.getIntance().rewardCountMap[i][1];
            }
        }
        return 1;
    }

    public List<Reward> parseRewardIdToRewardList(long activityId, List<Integer> rewardIdList) {
        CrossLabaActivityConf activityConf = WorldLabaActManager.getIntance().getConf(activityId);
        List<Reward> rewardList = new ArrayList<Reward>();
        for (Integer rewardId : rewardIdList) {
            CrossLabaConf conf = activityConf.getLabaConf(rewardId);
            rewardList.add(conf.getReward());
        }
        return rewardList;
    }

    public ViewLabaPlayDada playLaba(WorldLabaUser user, long activityId, long groupId, boolean useMojo, RPCPlayLaba.Response resp, int totalMojo, int totalItem) {
        CrossLabaActivityConf actConf = WorldLabaActManager.getIntance().getConf(activityId);
        Assertion.notNull(actConf, RPCErrorType.ErrorDataError, "user %d laba activity %d not exists", user.getId(), activityId);
        CrossLabaGroupConf groupConf = actConf.getGroupMap().get(groupId);

        CrossLabaActUser userData = this.findActUser(user.getId(), actConf.getId(), groupConf.getGroupId());
        Assertion.notNull(userData, RPCErrorType.ErrorDataError, "user %d play laba user activity data is null", user.getId());
        if (!GameUtility.isIntTimeSameDate(userData.getLastTime(), Time.nowInt())) {
            userData.setDayCount(0);
            this.updateActUser(userData);
        }
        Assertion.isTrue(actConf.getDayPlayMaxCount() > userData.getDayCount(), RPCErrorType.ErrorDataError, "user %d play laba day max count is out count=%d", user.getId(), userData.getDayCount());

        CrossLabaActInfo activityData = this.findActInfo(actConf.getId(), groupConf.getGroupId());
        Assertion.notNull(activityData, RPCErrorType.ErrorDataError, "user %d laba activity %d is null", user.getId(), actConf.getId());

        if (useMojo) {
            resp.crossLabaCost.add(GlobalType.freeMojo.id());
            resp.crossLabaCost.add(0);
            resp.crossLabaCost.add(actConf.getPayMojo());
            activityData.setMojo(activityData.getMojo() + (int) (actConf.getPayMojo() * actConf.getRate()));
            Assertion.isTrue(actConf.getPayMojo() <= totalMojo, RPCErrorType.ErrorNoMoreSource, "user %d no more mojo", user.getId());
        } else {
            Assertion.isTrue(actConf.isOldType(), RPCErrorType.ErrorDataError, "user {} only allowed to use item in old crosslaba act", user.getId());
            resp.crossLabaCost.add(actConf.getGid());
            resp.crossLabaCost.add(0);
            resp.crossLabaCost.add(actConf.getPayCount());
            Assertion.isTrue(actConf.getPayCount() <= totalItem, RPCErrorType.ErrorNoMoreSource, "user %d no more item", user.getId());
        }

        String tickerValue1 = "";
        int tickerValue2 = 0;
        ViewLabaPlayDada rewardData = getRandomReward(actConf.getId(), groupConf.getGroupId(), user.getId(), useMojo);
        if (rewardData.count > 0) {
            Reward reward = rewardData.reward.clone();
            if (reward.getId() == GlobalType.labaGemAward.getId()) {
                int trueCount = (int) (activityData.getMojo() * (reward.getCount() / 100.0));
                rewardData.reward = new Reward(GlobalType.freeMojo.getId(), 0, trueCount);
                int totalMojoCount = trueCount * rewardData.count;
                resp.crossLabaReward.add(GlobalType.freeMojo.getId());
                resp.crossLabaReward.add(0);
                resp.crossLabaReward.add(totalMojoCount);
                activityData.setMojo(activityData.getMojo() - trueCount * rewardData.count);

                userData.setRewardId(rewardData.reward.getId());
                userData.setRewardTime(Time.nowInt());
                userData.setRewrdCount(rewardData.reward.getCount());
                userData.setRate(rewardData.count);
                StringBuilder sb = new StringBuilder();

                String showServerStr = GameUtility.transferServerIdStrByDataServerId(user.getServerId());
                sb.append(showServerStr);


                if (user.hasAlliance()) {
                    WorldLabaAlli alli = WorldLabaAlliManager.getInstance().getAllianceRead(user.getAllianceId());
                    if (alli != null) {
                        sb.append(" (" + alli.getShortName() + ")");
                    }
                }
                sb.append(" " + user.getName());
                tickerValue1 = sb.toString();
                tickerValue2 = totalMojoCount;
                activityData.setHistroyReward(0);
            } else {
                resp.crossLabaReward.add(reward.getId());
                resp.crossLabaReward.add(reward.getLevel());
                resp.crossLabaReward.add(reward.getCount() * rewardData.count);
                if (useMojo) {
                    activityData.setHistroyReward(activityData.getHistroyReward() + 1);
                }
            }
        } else if (useMojo) {
            activityData.setHistroyReward(activityData.getHistroyReward() + 1);
        }
        this.updateActInfo(activityData);
        List<Integer> showRewardIdList = new ArrayList<Integer>();
        if (rewardData.reward != null) {
            int showCount = getShowCountByRewardCount(actConf.getId(), groupConf.getGroupId(), rewardData.count);
            for (int i = 0; i < showCount; i++) {
                showRewardIdList.add(rewardData.rewardId);
            }
        }
        showRewardIdList = getViewRewardList(actConf.getId(), groupConf.getGroupId(), showRewardIdList);
        Collections.shuffle(showRewardIdList);
        userData.setDayCount(userData.getDayCount() + 1);
        userData.setTotalCount(userData.getTotalCount() + 1);
        userData.setLastTime(Time.nowInt());
        userData.setLastReward(showRewardIdList);
        this.updateActUser(userData);
        if (actConf.getResetMojo() > 0 && activityData.getMojo() < actConf.getResetMojo()) {
            LoggerService.instance.debug("Laba mojo pool reset value=" + activityData.getMojo());
            activityData.setMojo(actConf.getResetMojo());
        }
        this.updateActInfo(activityData);

        if (!Strings.isNullOrEmpty(tickerValue1) && tickerValue2 > 0) {
            for (int serverId : activityData.getServerIds()) {
                RPCCrossLabaTicker.Response tresp = new RPCCrossLabaTicker.Response();
                tresp.str1 = tickerValue1;
                tresp.str2 = tickerValue2;
                tresp.success = true;
                tresp.sid = 0;
                WorldLabaMessage msg = new WorldLabaMessage(serverId, tresp);
                WorldLabaMessageManager.instance.commitToSend(msg);
            }
        }
        logMojo(activityData);
        CrossLabaManager.putUserData(userData);
        return rewardData;
    }

    public synchronized ViewLabaPlayDada getRandomReward(long activityId, long groupId, long userId, boolean useMojo) {
        CrossLabaActivityConf activityConf = WorldLabaActManager.getIntance().getConf(activityId);
        Assertion.notNull(activityConf, RPCErrorType.ErrorDataError, "user laba activity is finished");

        int toalWeight = 0;
        CrossLabaActInfo labaActivity = this.findActInfo(activityId, groupId);
        Assertion.notNull(labaActivity, RPCErrorType.ErrorDataError, "laba activity data is null");

        int historys = labaActivity.getHistroyReward();
        int newHistory = historys;
        if (useMojo) {
            newHistory = historys + 1;
        }
        List<CrossLabaConf> confList = activityConf.getLabaList();
        int[] weights = new int[confList.size()];
        for (int i = 0; i < confList.size(); i++) {
            CrossLabaConf conf = confList.get(i);
            int weight = conf.getWeight();
            // 钻石大奖特殊处理
            if (conf.getGid() == GlobalType.labaGemAward.getId()) {
                if (WorldLabaActManager.getIntance().getGemAwardCount(activityId, groupId) != historys) {
                    LoggerService.debug("laba=" + activityId + " user_id=" + userId + " get randomReward gem award stat count not match old=" + WorldLabaActManager.getIntance().getGemAwardCount(
                            activityId, groupId) + " new=" + historys);
                    weight = 0;
                } else if (newHistory > activityConf.getWeightAdd()[0]) {
                    weight = weight + (newHistory - activityConf.getWeightAdd()[0]) * activityConf.getWeightAdd()[1];
                }
                if (!useMojo) {
                    weight = (int) (conf.getWeight() * GlobalConf.instance.getFreeLapaRate());
                }
                LoggerService.debug("laba=" + activityId + " user_id=" + userId + " get randomReward gem award source weight =" + conf.getWeight() + " weight=" + weight + "historys=" + historys);
            }
            toalWeight = toalWeight + weight;
            weights[i] = weight;

        }
        int pr = WorldLabaActManager.getIntance().getRandom(activityId, groupId).nextInt(toalWeight);
        CrossLabaConf conf = null;
        int value = 0;
        for (int i = 0; i < weights.length; i++) {
            value = value + weights[i];
            if (pr < value) {
                conf = confList.get(i);
                break;
            }
        }

        int count = conf.getRandomCount();
        ViewLabaPlayDada labaReward = new ViewLabaPlayDada();
        if (count > 0) {
            labaReward.reward = new Reward(conf.getGid(), conf.getLevel(), conf.getCount());
            labaReward.count = count;
            labaReward.rewardId = conf.getId();
        }
        if (labaReward.reward != null && labaReward.reward.getId() == GlobalType.labaGemAward.getId()) {
            WorldLabaActManager.getIntance().setGemAwardCount(activityId, groupId, 0);
        } else {
            WorldLabaActManager.getIntance().setGemAwardCount(activityId, groupId, newHistory);
        }
        return labaReward;
    }

    private void logMojo(CrossLabaActInfo activityData) {
        CrossLabaActMojoLog logMojo = new CrossLabaActMojoLog();
        logMojo.setActivityId(activityData.getActivityId());
        logMojo.setMojo(activityData.getMojo());
        logMojo.setGroupId(activityData.getGroupId());
        this.storageManager.create(logMojo);
    }

}
