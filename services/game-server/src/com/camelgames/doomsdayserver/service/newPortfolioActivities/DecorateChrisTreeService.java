package com.camelgames.doomsdayserver.service.newPortfolioActivities;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.DecorateChrisTreeAlli;
import com.camelgames.doomsdayserver.bean.DecorateChrisTreeState;
import com.camelgames.doomsdayserver.bean.DecorateChrisTreeUser;
import com.camelgames.doomsdayserver.bean.DecorateChrisTreeUserCross;
import com.camelgames.doomsdayserver.bean.DecorateChrisTreeUserLog;
import com.camelgames.doomsdayserver.bean.DecorateChrisTreeUserOperation;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.BroadcastMail;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.configs.DecorateChrisTreeActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankInfo;
import com.camelgames.doomsdayserver.schedule.DecorateChriTreeActivityStateEvent;
import com.camelgames.doomsdayserver.schedule.DecorateChrisTreeUserOperationEvent;
import com.camelgames.doomsdayserver.schedule.FinishDecorateChriTreeActivityEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.activity.common.DecorateChrisTreeActivityManager;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class DecorateChrisTreeService {

    public static DecorateChrisTreeService instance;

    protected GameStorageManager storageManager;
    private final ConcurrentHashMap<Long, Integer> lastRequestTimeMap = new ConcurrentHashMap<Long, Integer>();
    public static int broadcast_valid_time = 3600 * 24;

    public JdbcDBTool getWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

    public DecorateChrisTreeService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(DecorateChrisTreeUser tree) {
        this.storageManager.create(tree);
    }

    public void update(DecorateChrisTreeUser tree) {
        this.storageManager.update(tree);
    }

    public void delete(DecorateChrisTreeUser tree) {
        this.storageManager.delete(tree);
    }

    public void create(DecorateChrisTreeState state) {
        this.storageManager.create(state);
    }

    public void update(DecorateChrisTreeState state) {
        this.storageManager.update(state);
    }

    public void create(DecorateChrisTreeAlli state) {
        this.storageManager.create(state);
    }

    public void update(DecorateChrisTreeAlli tree) {
        this.storageManager.update(tree);
    }

    public void create(DecorateChrisTreeUserLog log) {
        this.storageManager.create(log);
    }

    public DecorateChrisTreeUserCross createCrossUser(DecorateChrisTreeUserCross crossUser) {
        return this.getWriteDbTool().save(crossUser);
    }

    public void updateCrossUser(DecorateChrisTreeUserCross crossUser) {
        this.getWriteDbTool().update(crossUser);
    }

    public void create(DecorateChrisTreeUserOperation operation) {
        this.storageManager.create(operation);
    }

    public DecorateChrisTreeState getDecorateChrisTreeState(Long activityId) {
        return this.storageManager.getCross(DecorateChrisTreeState.class, activityId);
    }

    public void checkCommentFrequency(long userId) {
        int time = this.lastRequestTimeMap.containsKey(userId) ? this.lastRequestTimeMap.get(userId) : 0;
        Assertion.isTrue(Time.nowInt() - time >= 2, RPCErrorType.ErrorDataError, "user %d request too much", userId);
    }

    public void recordCommentFrequency(long userId) {
        this.lastRequestTimeMap.put(userId, Time.nowInt());
    }

    public DecorateChrisTreeUser getUserDecorateChrisTree(long userId, long activityId) {
        List<DecorateChrisTreeUser> treeList = storageManager.query(DecorateChrisTreeUser.class, userId);
        for (DecorateChrisTreeUser tree : treeList) {
            if (tree.getActivityId() == activityId) {
                return tree;
            }
        }
        return creat(userId, activityId);
    }

    public DecorateChrisTreeUserCross getUserDecorateChrisTreeCross(long userId, long activityId, int groupId) {
        List<DecorateChrisTreeUserCross> treeList = this.getWriteDbTool().findBy(DecorateChrisTreeUserCross.class, "user_id", userId);
        for (DecorateChrisTreeUserCross tree : treeList) {
            if (tree.getActivityId() == activityId) {
                return tree;
            }
        }

        return null;
    }

    public DecorateChrisTreeAlli getAlliDecorateChrisTree(long alliId, long activityId) {
        List<DecorateChrisTreeAlli> treeList = storageManager.query(DecorateChrisTreeAlli.class, alliId);
        for (DecorateChrisTreeAlli tree : treeList) {
            if (tree.getActivityId() == activityId) {
                return tree;
            }
        }
        return creatAlliTree(alliId, activityId);
    }

    public DecorateChrisTreeUser creat(long userId, long activityId) {
        DecorateChrisTreeUser tree = new DecorateChrisTreeUser();
        tree.setUserId(userId);
        tree.setActivityId(activityId);
        tree.setLastUpdateTimeInt(Time.nowInt());
        this.create(tree);
        return tree;
    }

    public void creatOperation(long userId, long activityId, int groupId, String allianceName, String allianceShortName) {
        DecorateChrisTreeUserOperation operation = new DecorateChrisTreeUserOperation();
        operation.setUserId(userId);
        operation.setActivityId(activityId);
        operation.setGroupId(groupId);
        operation.setAllianceName(allianceName);
        operation.setAllianceShortName(allianceShortName);
        this.create(operation);
    }

    public DecorateChrisTreeAlli creatAlliTree(long alliId, long activityId) {
        DecorateChrisTreeAlli tree = new DecorateChrisTreeAlli();
        tree.setAlliId(alliId);
        tree.setActivityId(activityId);
        this.create(tree);
        return tree;
    }

    public List<DecorateChrisTreeState> getDecorateChrisTreeState() {
        List<DecorateChrisTreeState> list = this.storageManager.getDbTool().findAll(DecorateChrisTreeState.class);
        List<DecorateChrisTreeState> newList = Lists.newArrayList();
        for (DecorateChrisTreeState state : list) {
            if (state.getSendMailTime() == 0) {
                newList.add(state);
            }
        }
        return newList;
    }

    public List<DecorateChrisTreeUser> getUserRankInfo(long activityId, int num) {
        List<Map> listMap = GameStorageManager.getInstance().getDbTool().getJdbcTemplate().queryForList("select user_id,score from " + DecorateChrisTreeUser.EntryTableName + " where act_id = "
                + activityId + " and score > 0 " + " order by score DESC, last_update_time_int asc limit " + num, new Object[]{});
        List<DecorateChrisTreeUser> list = Lists.newArrayList();
        for (Map map : listMap) {
            DecorateChrisTreeUser tree = new DecorateChrisTreeUser();
            tree.setUserId(((Number) map.get("user_id")).intValue());
            tree.setScore(((Number) map.get("score")).intValue());
            list.add(tree);
        }
        return list;
    }

    public List<DecorateChrisTreeUserCross> getUserRankInfoCross(long activityId, int num, int groupId, int scoreLimit) {
        List<Map> listMap = getReadDbTool().getJdbcTemplate().queryForList("select user_id,score,alliance_short_name,user_name,icon,custom_icon,icon_box,server_id from " + DecorateChrisTreeUserCross.EntryTableName + " where act_id = "
                + activityId + " and group_id =" + groupId + " and score >=  " + scoreLimit + " order by score DESC,last_update_time_int asc limit " + num, new Object[]{});
        List<DecorateChrisTreeUserCross> list = Lists.newArrayList();
        for (Map map : listMap) {
            DecorateChrisTreeUserCross tree = new DecorateChrisTreeUserCross();
            tree.setUserId(((Number) map.get("user_id")).intValue());
            tree.setScore(((Number) map.get("score")).intValue());
            tree.setAllianceShortName((String) map.get("alliance_short_name"));
            tree.setUserName((String) map.get("user_name"));
            tree.setIcon(((Number) map.get("icon")).longValue());
            tree.setCustomIcon(((Number) map.get("custom_icon")).longValue());
            tree.setIconBox(((Number) map.get("icon_box")).intValue());
            tree.setServerId(((Number) map.get("server_id")).intValue());
            list.add(tree);
        }
        return list;
    }

    public ViewRankInfo viewUserRankInfo(long userId, long activityId, int rank, int groupId, int scoreLimit) {

        ViewRankInfo info = new ViewRankInfo();
        List<DecorateChrisTreeUserCross> treeMapList = getUserRankInfoCross(activityId, rank, groupId, scoreLimit);

        DecorateChrisTreeUserCross treeSelf = DecorateChrisTreeService.instance.getUserDecorateChrisTreeCross(userId, activityId, groupId);
        boolean rankContainsSelf = false;
        int index = 0;
        for (DecorateChrisTreeUserCross treeCross : treeMapList) {
            if (index < rank) {
                ViewUserSimple view = createUserInfoView(treeCross);
                if (view == null) {
                    continue;
                }
                view.commonRankIndex = index;
                view.commnRankScore = (long) treeCross.getScore();
                info.ranks.add(view);
            }

            if (userId == treeCross.getUserId()) {
                rankContainsSelf = true;
                ViewUserSimple view = createUserInfoView(treeCross);
                view.commonRankIndex = index;
                view.commnRankScore = (long) treeCross.getScore();
                info.info = view;
            }
            index++;
        }
        if (!rankContainsSelf && treeSelf != null) {
            ViewUserSimple view = createUserInfoView(treeSelf);
            view.commnRankScore = (long) treeSelf.getScore();
            info.info = view;
        }
        return info;
    }

    public ViewUserSimple createUserInfoView(DecorateChrisTreeUserCross treeCross) {
        ViewUserSimple userSimple = new ViewUserSimple();
        userSimple.id = treeCross.getUserId();
        userSimple.icon = treeCross.getIcon();
        userSimple.customIcon = treeCross.getCustomIcon();
        userSimple.name = treeCross.getUserName();
        if (!StringUtil.isNullOrTrimEmpty(treeCross.getAllianceShortName())) {
            userSimple.allianceShortName = treeCross.getAllianceShortName();
        }
        userSimple.serverId = treeCross.getServerId();
        int cnServerId = GameUtility.transferServerIdByDataServerId(treeCross.getServerId());
        userSimple.cnServerId = cnServerId > 0 ?
                cnServerId : null;

        return userSimple;
    }


    public void finishActivity(DecorateChrisTreeState state) {
        DecorateChrisTreeActivityConf conf = DecorateChrisTreeActivityManager.instance.getActivity(state.getActivityId());
        if (conf == null) {
            LoggerService.debug("DecorateChrisTreeState send reward mail error! can not find conf!id={}", state.getActivityId());
        } else {
            if (state.getSendMailTime() == 0 && state.getFinishTime() != 0 && state.getFinishTime() < Time.nowInt()) {
                List<DecorateChrisTreeUserCross> treeUserList = this.getUserRankInfoCross(conf.getId(), conf.getPerRankConfList().get(conf.getPerRankConfList().size() - 1).getEndIndex(), conf.getGroupId(), conf.getRankScoreLimit());
                this.broadcastUserRankMail(conf, treeUserList);
                this.sendUserRankReward(conf, treeUserList);

                state.setSendMailTime(Time.nowInt());
                this.update(state);
                LoggerService.debug("finish DecorateChrisTreeState mail !id={}", state.getActivityId());
            }
        }
    }

    public void sendUserRankReward(DecorateChrisTreeActivityConf conf, List<DecorateChrisTreeUserCross> treeList) {
        LoggerService.debug("send sendUserRankReward rank reward!activity id={}, confcount={}", conf.getId(), treeList.size());

        for (int i = 0; i < treeList.size(); i++) {
            DecorateChrisTreeUserCross tree = treeList.get(i);

            int confIndex = 0;
            while (confIndex < conf.getPerRankConfList().size() && !conf.getPerRankConfList().get(confIndex).isCurrentReward(i + 1)) {
                confIndex++;
            }
            if (confIndex < conf.getPerRankConfList().size()) {
                List<Reward> rewards = conf.getPerRankConfList().get(confIndex).getRewards();
                UserInfo user = AccountService.instance.getUserInfo(tree.getUserId());
                if (user != null && user.isLocalUser()) {
                    Mails.sendUserDecorateChrisTreeRankMail(user, conf, i + 1, rewards);
                    LoggerService.debug("send sendUserRankReward activity rank reward!user = {}, activity id={}, rankNumber={}, rewards={}", tree.getUserId(),
                            conf.getId(), i, rewards);
                } else {
                    LoggerService.debug(
                            "send sendUserRankReward activity rank reward error!!! maybe not local user!user = {}, activity id={}, rankNumber={}, rewards={}",
                            tree.getUserId(), conf.getId(), i, rewards);
                }
            }
        }

    }


    private void broadcastUserRankMail(DecorateChrisTreeActivityConf conf, List<DecorateChrisTreeUserCross> treeList) {
        int rankEnd = 10;
        if (treeList.size() == 0) {
            LoggerService.error("broadcase DecorateChrisTreeUser rank size is 0!id={}", conf.getId());
        }
        String[] rankNames = new String[rankEnd];
        int index = 0;
        for (DecorateChrisTreeUserCross treeUser : treeList) {
            if (index == rankEnd) {
                break;
            }
            String serverIdStr = GameUtility.transferServerIdStrByDataServerId(treeUser.getServerId());
            rankNames[index] = serverIdStr + " " + treeUser.getUserName();
            if (!StringUtil.isNullOrTrimEmpty(treeUser.getAllianceShortName())) {
                rankNames[index] = serverIdStr + " " + "(" + treeUser.getAllianceShortName() + ")" + treeUser.getUserName();
            }

            index++;

        }

        for (int i = treeList.size(); i < rankNames.length; ++i) {
            rankNames[i] = "";
        }

        if (conf.getBase().getl10nTextNull(DecorateChrisTreeActivityConf.userNoticeTitle, GameLanguage.en_US) == null || conf.getBase().getl10nTextNull(DecorateChrisTreeActivityConf.userNoticeContent,
                GameLanguage.en_US) == null) {
            LoggerService.error("broadcast lucky draw rank error, title or content is null ");
            return;
        }

        MailText titleText = new MailText();
        titleText.setType(MailTextType.Title);
        titleText.setDefaultLan(GameLanguage.en_US);

        MailText contentText = new MailText();
        contentText.setDefaultLan(GameLanguage.en_US);
        contentText.setType(MailTextType.Content);
        TextService.instance.create(titleText);
        TextService.instance.create(contentText);
        for (GameLanguage lan : GameLanguage.values()) {
            String mailTitle = conf.getBase().getTitle(lan);
            String title = conf.getBase().getl10nTextNull(DecorateChrisTreeActivityConf.userNoticeTitle, lan, mailTitle);
            String content = conf.getBase().getl10nTextNull(DecorateChrisTreeActivityConf.userNoticeContent, lan, mailTitle, rankNames[0], rankNames[0], rankNames[1], rankNames[2], rankNames[3],
                    rankNames[4], rankNames[5], rankNames[6], rankNames[7], rankNames[8], rankNames[9]);
            if (content != null) {
                TextService.instance.addMailLanguageText(contentText, lan, content);
            }
            if (title != null) {
                TextService.instance.addMailLanguageText(titleText, lan, title);
            }
        }
        TextService.instance.loadMailLanguageTextList(UserInfo.ADMIN_USER, titleText);
        TextService.instance.loadMailLanguageTextList(UserInfo.ADMIN_USER, contentText);
        BroadcastMail broadcast = new BroadcastMail();
        broadcast.setTitleId(titleText.getId());
        broadcast.setContentId(contentText.getId());
        broadcast.setSendTime(Time.nowInt());
        broadcast.setStart(Time.nowInt());
        broadcast.setEnd(Time.nowInt() + broadcast_valid_time);
        broadcast.setMailType(MailType.SysAnno);
        MailService.instance.create(broadcast);

    }


    public DecorateChrisTreeUser refShopTime(DecorateChrisTreeUser tree) {
        if (!Time.isSameDay(tree.getRefShopTime() * Time.Second, Time.nowLong())) {
            tree.setRefShopTime(Time.nowInt());
            List<Reward> haveBuyShop = Lists.newArrayList();
            tree.setHaveBuyShop(haveBuyShop);
            DecorateChrisTreeService.instance.update(tree);
        }
        return tree;
    }


    public void onBootstrap() {
        ScheduleEventManager.instance.submitWithFixedDelay(new DecorateChriTreeActivityStateEvent(), Time.Minute, Time.Minute);
        ScheduleEventManager.instance.submitWithFixedDelay(new FinishDecorateChriTreeActivityEvent(), Time.Minute * 2, Time.Minute * 5);
        ScheduleEventManager.instance.submitWithFixedDelay(new DecorateChrisTreeUserOperationEvent(), Time.Minute * 1, Time.Second * 1);
    }

}
