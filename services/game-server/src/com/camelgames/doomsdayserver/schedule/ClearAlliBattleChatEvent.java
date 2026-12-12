package com.camelgames.doomsdayserver.schedule;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.GameEnums.ViewChatType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.trans.AllianceChatText;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class ClearAlliBattleChatEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            
            clearExpireAllianceMsg(dbTool, 2, Lists.newArrayList(ViewChatType.AlliBattle.id(), ViewChatType.AlliBattleSpy.id(), ViewChatType.AlliBattleCommand.id()));
            clearExpireAllianceMsg(dbTool, 10, Lists.newArrayList(ViewChatType.CrossKingdomWarMessage.id(), ViewChatType.CrossKingdomWarMessageShare.id()));
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

    @SuppressWarnings("rawtypes")
    private void clearExpireAllianceMsg(JdbcDBTool dbTool, int expireHour, List<Integer> allibattleType) {
        int expireTime = (int) ((Time.nowLong() - expireHour * Time.Hour) / 1000);

        Set<Long> texts = Sets.newHashSet();
        Set<Long> chats = Sets.newHashSet();
        List<Map> expireMsgs = dbTool.getList("select id,alliance_id,type,text_id from alliance_chat where send_time < " + expireTime + " and type in (" + GameUtility.convertListToString(
                allibattleType) + ")", new Object[] {});
        for (Map row : expireMsgs) {
            long id = ((Number) row.get("id")).longValue();

            long textId = ((Number) row.get("text_id")).longValue();
            texts.add(textId);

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

        LoggerService.debug(this.getClass().getSimpleName() + "  delete expire alliance chats : " + JSON.toJSONString(chats));
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }
}
