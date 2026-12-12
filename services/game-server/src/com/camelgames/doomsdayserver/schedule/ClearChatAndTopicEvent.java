package com.camelgames.doomsdayserver.schedule;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.alibaba.fastjson.JSON;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.ViewChatType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.chat.AlliBattleShareReport;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.chat.AllianceShare;
import com.camelgames.doomsdayserver.bean.chat.TopicFollow;
import com.camelgames.doomsdayserver.bean.chat.TopicInfo;
import com.camelgames.doomsdayserver.bean.trans.AllianceChatText;
import com.camelgames.doomsdayserver.bean.trans.TopicCommentText;
import com.camelgames.doomsdayserver.bean.trans.TopicContentText;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.chat.ChatLogger;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class ClearChatAndTopicEvent extends ScheduleEvent {

    private static final long INTERVAL_TIME = 5 * Time.Hour;
    private static final int PRIVATE_TOPIC_LIMIT_COUNT = 10;
    private static final int MAX_EXPIRE_DAY = 3;

    public ClearChatAndTopicEvent() {
        super(INTERVAL_TIME);
    }

    @Override
    public void exec() {
        try {
            int expireTime = (int) ((Time.nowLong() - MAX_EXPIRE_DAY * Time.Day) / 1000);
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();

            clearExpireAllianceMsg(dbTool, expireTime);

            clearExpireTopicMsg(dbTool, expireTime);

            clearExpirePrivateTopicMsg(dbTool);
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

    @SuppressWarnings("rawtypes")
    private void clearExpireAllianceMsg(JdbcDBTool dbTool, int expireTime) {
        List<Integer> allibattleType = Lists.newArrayList(ViewChatType.AlliBattle.id(), ViewChatType.AlliBattleSpy.id(), ViewChatType.CrossKingdomWarMessage.id(),
                ViewChatType.CrossKingdomWarMessageShare.id(), ViewChatType.AlliBattleCommand.id());

        Set<Long> texts = Sets.newHashSet();
        Set<Long> chats = Sets.newHashSet();
        Set<Long> battleReports = Sets.newHashSet();
        List<Map> expireMsgs = dbTool.getList("select id,alliance_id,type,text_id from alliance_chat where send_time < " + expireTime + " and type not in (" + GameUtility.convertListToString(
                allibattleType) + ")", new Object[] {});
        for (Map row : expireMsgs) {
            long id = ((Number) row.get("id")).longValue();
            long alliance_id = ((Number) row.get("alliance_id")).longValue();
            ViewChatType type = IdEnum.get(ViewChatType.class, ((Number) row.get("type")).intValue());

            ChatLogger logger = ChatService.instance.getAllianceLogger(alliance_id);
            logger.remove(id);

            long textId = ((Number) row.get("text_id")).longValue();
            if (type == ViewChatType.Message) {
                texts.add(textId);
            } else if (type == ViewChatType.Share) {
                battleReports.add(textId);
            }

            chats.add(id);
        }

        if (texts.size() > 0) {
            List<AllianceChatText> list = dbTool.queryList("select * from alliance_chat_text where id in (" + GameUtility.convertListToString(texts) + ")", AllianceChatText.class, new Object[] {});
            for (AllianceChatText l : list) {
                TextService.instance.delete(l);
            }
        }
        if (chats.size() > 0) {
            List<AllianceChat> list = dbTool.queryList("select * from alliance_chat where id in (" + GameUtility.convertListToString(chats) + ")", AllianceChat.class, new Object[] {});
            for (AllianceChat l : list)
                ChatService.instance.delete(l);
        }
        if (battleReports.size() > 0) {
            List<AllianceShare> list = dbTool.queryList("select * from alliance_share where id in (" + GameUtility.convertListToString(battleReports) + ")", AllianceShare.class, new Object[] {});
            for (AllianceShare l : list)
                ChatService.instance.delete(l);
        }

        LoggerService.debug(this.getClass().getSimpleName() + "  delete expire alliance chats : " + JSON.toJSONString(chats));
    }

    @SuppressWarnings("rawtypes")
    private void clearExpireTopicMsg(JdbcDBTool dbTool, int expireTime) {
        Set<Long> follows = Sets.newHashSet();
        List<Map> followTopicsMap = dbTool.getList("select topic_id from " + TopicFollow.EntryTableName, new Object[] {});
        for (Map row : followTopicsMap) {
            long topicId = ((Number) row.get("topic_id")).longValue();
            follows.add(topicId);
        }
        Set<Long> topics = Sets.newHashSet();
        Set<Long> contents = Sets.newHashSet();
        Set<Long> comments = Sets.newHashSet();
        Set<Long> battleReports = Sets.newHashSet();
        Set<Long> alliBattleReports = Sets.newHashSet();

        List<Map> expireTopics = dbTool.getList("select id, comments, title_id, text_id, draw_id, battle_report, last_comment_time, alli_battle_report from " + TopicInfo.EntryTableName
                + " where share=1 and last_comment_time < " + expireTime, new Object[] {});
        for (Map row : expireTopics) {
            long topicId = ((Number) row.get("id")).longValue();
            if (follows.contains(topicId))
                continue;

            long battleReport = ((Number) row.get("battle_report")).longValue();
            int lastCommentTime = ((Number) row.get("last_comment_time")).intValue();
            if (battleReport != 0 && Time.nowLong() <= lastCommentTime * Time.Second + Time.Week * 4) {
                continue;
            }
            long alliBattleReport = ((Number) row.get("alli_battle_report")).longValue();
            if (alliBattleReport != 0 && Time.nowLong() <= lastCommentTime * Time.Second + Time.Week * 4) {
                continue;
            }
            ChatService.instance.getWorldTopicLogger().remove(topicId);

            topics.add(topicId);
            contents.add(((Number) row.get("text_id")).longValue());
            comments.addAll(GameUtility.convertStringToList(row.get("comments").toString(), Long.class));
            battleReports.add(battleReport);
            alliBattleReports.add(alliBattleReport);
        }

        if (topics.size() > 0) {
            List<TopicInfo> list = dbTool.queryList("select * from " + TopicInfo.EntryTableName + " where id in(" + GameUtility.convertListToString(topics) + ")", TopicInfo.class, new Object[] {});
            for (TopicInfo l : list)
                ChatService.instance.delete(l);
        }

        if (contents.size() > 0) {
            List<TopicContentText> list = dbTool.queryList("select * from " + TopicContentText.EntryTableName + " where id in(" + GameUtility.convertListToString(contents) + ")",
                    TopicContentText.class, new Object[] {});
            for (TopicContentText l : list)
                TextService.instance.delete(l);
        }
        if (comments.size() > 0) {
            List<TopicCommentText> list = dbTool.queryList("select * from " + TopicCommentText.EntryTableName + " where id in(" + GameUtility.convertListToString(comments) + ")",
                    TopicCommentText.class, new Object[] {});
            for (TopicCommentText l : list)
                TextService.instance.delete(l);
        }
        if (battleReports.size() > 0) {
            List<AllianceShare> list = dbTool.queryList("select * from " + AllianceShare.EntryTableName + " where id in (" + GameUtility.convertListToString(battleReports) + ")", AllianceShare.class,
                    new Object[] {});
            for (AllianceShare l : list)
                ChatService.instance.delete(l);
        }
        if (alliBattleReports.size() > 0) {
            List<AlliBattleShareReport> list = dbTool.queryList("select * from " + AlliBattleShareReport.EntryTableName + " where id in (" + GameUtility.convertListToString(battleReports) + ")",
                    AlliBattleShareReport.class, new Object[] {});
            for (AlliBattleShareReport l : list)
                ChatService.instance.delete(l);
        }

        LoggerService.debug(this.getClass().getSimpleName() + "  delete topic : " + JSON.toJSONString(topics));
    }

    /**
     * 0022760: 个人动态（即世界聊天）：个人动态数量应该有数量上限或者时间上限
     * 当玩家记录的主题数超过10条时,清除超过24小时，且没人评论的主题。(低于10条不做判断。避免不爱发言的玩家主题显示是空的。)
     */
    @SuppressWarnings("rawtypes")
    private void clearExpirePrivateTopicMsg(JdbcDBTool dbTool) {
        int expireTime = (int) ((Time.nowLong() - Time.Day) / 1000);
        List<Map> expireTopics = dbTool.getList("select user_id,numb from (select user_id, count(*) as numb from " + TopicInfo.EntryTableName + " where share=0 and last_comment_time <" + expireTime
                + " group by user_id) as my_table where numb>" + PRIVATE_TOPIC_LIMIT_COUNT, new Object[] {});

        Set<Long> topics = Sets.newHashSet();
        Set<Long> contents = Sets.newHashSet();
        Set<Long> comments = Sets.newHashSet();

        for (Map rowItem : expireTopics) {
            long userId = ((Number) rowItem.get("user_id")).longValue();
            int numb = ((Number) rowItem.get("numb")).intValue() - PRIVATE_TOPIC_LIMIT_COUNT;

            List<Map> map = dbTool.getList("select id, comments, text_id, title_id from " + TopicInfo.EntryTableName + " where user_id=" + userId + " and share=0 and last_comment_time <" + expireTime
                    + " order by id asc limit " + numb, new Object[] {});
            for (Map row : map) {
                long topicId = ((Number) row.get("id")).longValue();
                ChatService.instance.getWorldTopicLogger().remove(topicId);

                topics.add(topicId);
                contents.add(((Number) row.get("text_id")).longValue());
                comments.addAll(GameUtility.convertStringToList(row.get("comments").toString(), Long.class));
            }
        }

        if (topics.size() > 0) {
            List<TopicInfo> list = dbTool.queryList("select * from " + TopicInfo.EntryTableName + " where id in(" + GameUtility.convertListToString(topics) + ")", TopicInfo.class, new Object[] {});
            for (TopicInfo l : list)
                ChatService.instance.delete(l);
        }

        if (contents.size() > 0) {
            List<TopicContentText> list = dbTool.queryList("select * from " + TopicContentText.EntryTableName + " where id in(" + GameUtility.convertListToString(contents) + ")",
                    TopicContentText.class, new Object[] {});
            for (TopicContentText l : list)
                TextService.instance.delete(l);
        }
        if (comments.size() > 0) {
            List<TopicCommentText> list = dbTool.queryList("select * from " + TopicCommentText.EntryTableName + " where id in (" + GameUtility.convertListToString(comments) + ")",
                    TopicCommentText.class, new Object[] {});
            for (TopicCommentText l : list)
                TextService.instance.delete(l);
        }

        LoggerService.debug(this.getClass().getSimpleName() + "  delete private topic : " + JSON.toJSONString(topics));
    }
}
