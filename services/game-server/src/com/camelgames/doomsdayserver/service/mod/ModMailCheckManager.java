package com.camelgames.doomsdayserver.service.mod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;

import org.apache.commons.lang.StringUtils;
import org.jboss.netty.util.internal.ConcurrentHashMap;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.ModChatMail;
import com.camelgames.doomsdayserver.bean.mail.ModChatMailSync;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.mysql.JdbcDBTool;

//指定间隔检查是否有新的跨服邮件
public class ModMailCheckManager {
    ConcurrentMap<Long, ModChatMail> oldMailMap = new ConcurrentHashMap<Long, ModChatMail>();
    public static ModMailCheckManager instance;

    public ModMailCheckManager() {
        instance = this;
    }

    public void init() {

    }

    // 每秒产生20条提问
    public void checkNewerMail() {
        String sql = "select * from " + ModChatMail.EntryTableName + " order by id desc limit 600";
        JdbcDBTool tool = GameStorageManager.getInstance().getActivityDBTool();
        List<ModChatMail> mailList = tool.queryList(sql, ModChatMail.class, new Object[0]);
        LoggerService.debug("newMailList size :" + mailList.size());

        List<ModChatMail> syncMailList = new ArrayList<ModChatMail>();
        Map<Long, ModChatMail> newMap = new HashMap<Long, ModChatMail>();
        List<Long> textIdList = new ArrayList<Long>();
        for (int index = 0; index < mailList.size(); index++) {
            ModChatMail cMail = mailList.get(index);
            ViewUserSimple simple = cMail.getReceiverInfo();
            if (ConstantConfig.server_id != simple.serverId) {
                continue;
            }

            ModChatMail mail = mailList.get(index);
            newMap.put(mail.getId(), mail);
            if (oldMailMap.containsKey(mail.getId())) {
                continue;
            } else {
                syncMailList.add(mail);
                textIdList.add(mail.getContent());
            }
        }

        if (syncMailList.size() > 0) {
            LoggerService.debug("syncMailList size :" + mailList.size());
            String textStr = StringUtils.join(textIdList, ",");
            sql = "select * from " + ModMailText.EntryTableName + " where  id in (" + textStr + ")";
            List<ModMailText> textList = tool.queryList(sql, ModMailText.class, new Object[0]);
            Map<Long, ModMailText> textMap = new HashMap<Long, ModMailText>();
            for (ModMailText t : textList) {
                textMap.put(t.getId(), t);
            }

            for (ModChatMail mail : syncMailList) {
                syncMail(mail, textMap.get(mail.getContent()));
            }
        }
        oldMailMap = new ConcurrentHashMap<Long, ModChatMail>(newMap);
    }

    private void syncMail(ModChatMail centerMail, ModMailText contentText) {
        ViewUserSimple simple = centerMail.getReceiverInfo();
        if (ConstantConfig.server_id == simple.serverId) {
            // 首先检查ModChatMailSync中是否有记录
            ModChatMailSync syncedMail = ModService.instance.getSyncedMail(centerMail.getId());
            if (syncedMail != null) {
                LoggerService.debug("syncMail:" + centerMail.getId() + ",receiver:" + centerMail.getReceiver() + " already synced");
                return;
            } else {
                syncedMail = new ModChatMailSync(centerMail);
                ModService.instance.createSyncMail(syncedMail);
            }

            UserInfo user = AccountService.instance.getUserInfo(simple.id);
            Mails.addModChatMail(centerMail.getSenderInfo(), ViewService.instance.createSimplestUserInfoView(user.getId()), user.getId(), contentText.getText(), centerMail.isSenderMod(), centerMail
                    .isReceiverMod());

        }

    }
}
