package com.camelgames.doomsdayserver.service.mod;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.ModChatMail;
import com.camelgames.doomsdayserver.bean.mail.ModChatMailSync;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class ModService {
    protected JdbcDBTool activityDBTool;
    protected GameStorageManager storageManager;
    public static ModService instance;

    public ModService() {
        instance = this;
    }

    public JdbcDBTool getActivityDBTool() {
        return activityDBTool;
    }

    public void setActivityDBTool(JdbcDBTool activityTool) {
        this.activityDBTool = activityTool;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void sendModMail(UserInfo user, ViewUserSimple receiver, String content, boolean isReveiverMod) {
        // 向中心点存一条记录
        boolean failed = false;
        ViewUserSimple userSimple = ViewService.instance.createSimplestUserInfoView(user.getId());
        try {
            activityDBTool.beginTransaction();
            ModMailText text = new ModMailText();
            text.setType(MailTextType.Content);
            text.setSendTime(Time.nowInt());
            text.setText(user.getLanguage(), content);
            activityDBTool.save(text);

            ModChatMail mail = new ModChatMail();
            mail.setSender(user.getId());
            mail.setReceiver(receiver.id);
            mail.setUserId(user.getId());
            mail.setMailType(MailType.ModChat);
            mail.setContent(text.getId());
            mail.setSenderInfo(userSimple);
            mail.setReceiverInfo(receiver);
            mail.setSenderMod(user.isMod());
            mail.setReceiverMod(isReveiverMod);
            activityDBTool.save(mail);
        } catch (Exception e) {
            Assertion.isFalse(true, e.getMessage(), e);
            e.printStackTrace();
        } finally {
            try {
                if (!failed) {
                    activityDBTool.commitTransaction();
                } else {
                    activityDBTool.rollbackTransaction();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // 本地创建一条记录
        Mails.addModChatMail(userSimple, receiver, user.getId(), content, user.isMod(), isReveiverMod);
    }

    public ModChatMailSync getSyncedMail(long id) {
        return storageManager.get(ModChatMailSync.class, id);

    }

    public void createSyncMail(ModChatMailSync syncedMail) {
        storageManager.create(syncedMail);

    }

    // 向中心节点注册mod
    public void tryToAddModUser(UserInfo user, boolean beforeMod) {
        boolean failed = false;
        
        if (user.isMod() == beforeMod) {
            return;
        }
        try {
            activityDBTool.beginTransaction();

            // 尝试增加
            if (user.isMod()) {
                ModUserOnline modOnline = activityDBTool.get(ModUserOnline.class, user.getId());
                if (modOnline == null) {
                    modOnline = new ModUserOnline();
                    modOnline.setUserId(user.getId());
                    modOnline.setOnline(WorldUserManager.getInstance().isOnline(user.getId()));
                    modOnline.setServerId(ConstantConfig.server_id);
                    modOnline.setSimple(ViewService.instance.createSimplestUserInfoView(user.getId()));
                    activityDBTool.save(modOnline);
                }
            } else {
                // 去除mod身份,删除中心记录
                ModUserOnline modOnline = activityDBTool.get(ModUserOnline.class, user.getId());
                activityDBTool.delete(modOnline);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Assertion.isFalse(true, e.getMessage(), e);
        } finally {
            try {
                if (!failed) {
                    activityDBTool.commitTransaction();
                } else {
                    activityDBTool.rollbackTransaction();
                }
            } catch (Exception e) {
                Assertion.isFalse(true, e.getMessage(), e);
            }
        }

    }

    public ViewUserSimple findModUserInfoByVmId(long userId, long vmId) {
        ModChatMail mail = MailService.instance.findById(ModChatMail.class, userId, vmId);
        if (mail == null) {
            return null;
        } else {
            ViewUserSimple simple = null;
            if (mail.getSender() == userId) {
                simple = mail.getSenderInfo();
            } else if (mail.getReceiver() == userId) {
                simple = mail.getReceiverInfo();
            }
            return simple;
        }
    }

    public ViewUserSimple findModUserInfoByReceiverId(long ownerId, long other) {
        List<ModChatMail> mailList = MailService.instance.findByOwnerId(ModChatMail.class, ownerId);
        for (ModChatMail mail : mailList) {
            if (mail.getSender() == other) {
                return mail.getSenderInfo();
            } else if (mail.getReceiver() == other) {
                return mail.getReceiverInfo();
            }
        }
        return null;
    }

    public ViewUserSimple filterModSimple(ViewUserSimple simple) {
        simple.name = ModService.instance.getModName(simple.id);
        simple.allianceId = 0L;
        simple.allianceFullName = "";
        simple.icon = null;
        simple.customIcon = null;
        return simple;
    }

    private String getModName(long userId) {
        return "MOD" + userId;
    }

}
