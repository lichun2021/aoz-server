package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.alibaba.fastjson.annotation.JSONField;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMail;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

/**
 * TODO: 备注:如果修改了Mail中的字段,注意AllianceShare中是否用到了这张表
 */
public abstract class MailBasic extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -6884505732644060528L;

    protected long id;
    protected long userId;
    protected long sender;
    protected long receiver;
    protected MailType mailType;
    protected int sendTime = Time.nowInt();
    protected long titleId;
    protected long contentId;
    protected List<Integer> reward = Lists.newArrayList();

    @JSONField(serialize = false, deserialize = false)
    protected transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.sender = rs.getLong("sender");
        this.receiver = rs.getLong("receiver");
        this.mailType = IdEnum.get(MailType.class, rs.getInt("mail_type"));
        this.sendTime = rs.getInt("send_time");
        this.titleId = rs.getLong("title");
        this.contentId = rs.getLong("content");
        this.reward = GameUtility.convertStringToList(rs.getString("reward"), Integer.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @JSONField(serialize = false, deserialize = false)
    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
    }

    @JSONField(serialize = false, deserialize = false)
    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @JSONField(serialize = false, deserialize = false)
    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "user_id" };
    }

    @JSONField(serialize = false, deserialize = false)
    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @JSONField(serialize = false, deserialize = false)
    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    public abstract String getEntryTableName();

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getSender() {
        return sender;
    }

    public void setSender(long sender) {
        this.sender = sender;
    }

    public long getReceiver() {
        return receiver;
    }

    public void setReceiver(long receiver) {
        this.receiver = receiver;
    }

    public MailType getMailType() {
        return mailType;
    }

    public void setMailType(MailType mailType) {
        this.mailType = mailType;
    }

    public long getSendTime() {
        return sendTime;
    }

    public void setSendTime(int sendTime) {
        this.sendTime = sendTime;
    }

    public long getTitle() {
        return titleId;
    }

    public void setTitle(long title) {
        this.titleId = title;
    }

    public long getContent() {
        return contentId;
    }

    public void setContent(long content) {
        this.contentId = content;
    }

    public List<Integer> getReward() {
        return reward;
    }

    public void setReward(List<Integer> reward) {
        this.reward = reward;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    @JSONField(serialize = false, deserialize = false)
    public ViewMail toViewMail() {
        if (!isValid())
            return null;
        ViewMail vm = null;
        try {
            vm = new ViewMail();
            vm.id = this.id;
            vm.type = this.mailType.id();
            vm.sendTime = this.sendTime;
            vm.userId = this.userId;
            if (this.reward.size() != 0)
                vm.reward = RewardUtil.fromList(reward);
            MailCo mailCo = MailService.instance.findById(MailCo.class, this.userId, this.id);
            if (mailCo == null)
                vm.canReward = false;
            else {
            	vm.canReward = mailCo.isCanReward();
            	vm.collect = mailCo.getCollect();
            }
            if (this.mailType.isMultiLanguageMail()) {
                MailText titleText = TextService.instance.getText(MailText.class, userId, titleId);
                GameLanguage toLan = WorldUserManager.getInstance().getLanguage(this.userId);
                if (titleText != null) {
                    String title = titleText.getText(toLan);
                    if (title == null) {
                        title = titleText.getText(titleText.getDefaultLan());
                    }
                    if (title == null) {
                        for (GameLanguage lan :  GameLanguage.values()) {
                            if (titleText.hasText(lan)) {
                                title = titleText.getText(lan);
                                break;
                            }
                        }
                    }
                    vm.title = title;
                }
                MailText contentText = TextService.instance.getText(MailText.class, userId, contentId);
                if (contentText != null) {
                    String content = contentText.getText(toLan);
                    vm.language = toLan.id();
                    if (content == null) {
                        content = contentText.getText(contentText.getDefaultLan());
                        vm.language = contentText.getDefaultLan().id();
                    }
                    if (content == null) {
                        for (GameLanguage lan :  GameLanguage.values()) {
                            if (contentText.hasText(lan)) {
                                content = contentText.getText(lan);
                                vm.language = lan.id();
                                break;
                            }
                        }
                    }
                    if (this.mailType == MailType.SingleChat || this.mailType == MailType.GroupChat) {
                        vm.content = BadWordManager.instance.removeInvalidWords(this.userId, content);
                    } else {
                        vm.content = content;
                    }
                }
            } else {
                GameLanguage toLan = WorldUserManager.getInstance().getLanguage(this.userId);
                MailText titleText = TextService.instance.getText(MailText.class, userId, titleId);
                if (titleText != null) {
                    GameLanguage fromLanguage = titleText.getDefaultLan();
                    vm.title = titleText.getText(fromLanguage);
                }

                MailText contentText = TextService.instance.getText(MailText.class, userId, contentId);
                if (contentText != null) {
                    GameLanguage fromLanguage = contentText.getDefaultLan();
                    if (this.mailType == MailType.SingleChat || this.mailType == MailType.GroupChat) {
                        vm.content = BadWordManager.instance.removeInvalidWords(this.userId, contentText.getText(fromLanguage));
                    } else {
                        vm.content = contentText.getText(fromLanguage);
                    }
                    if (this.mailType == MailType.SingleChat || this.mailType == MailType.GroupChat) {
                        vm.content2 = BadWordManager.instance.removeInvalidWords(this.userId, contentText.getText(toLan));
                    } else {
                        vm.content2 = contentText.getText(toLan);
                    }
                    if (StringUtils.isEmpty(vm.content2) || StringUtils.equals(vm.content, vm.content2)) {
                        vm.content2 = null;
                    }
                }

            }

            vm.sender = this.getSenderInfo();
            if (vm.sender == null) {
                vm.sender = new ViewUserSimple();
                vm.sender.id = UserInfo.ADMIN_USER;
            }

            MailText content = TextService.instance.getText(MailText.class, userId, this.contentId);
            if (content != null) {
                int festivalId = ChatService.instance.getFestvialId(content);
                if (festivalId > 0)
                    vm.festival = festivalId;
            }

            vm.extData = this.getExtData();
        } catch (Exception exp) {
            LoggerService.error(this.getClass().getSimpleName(), exp);
            return null;
        }
        return vm;
    }

    @JSONField(serialize = false, deserialize = false)
    public ViewUserSimple getSenderInfo() {
        return null;
    }

    @JSONField(serialize = false, deserialize = false)
    public abstract MessageBase getExtData();

    @JSONField(serialize = false, deserialize = false)
    public boolean isValid() {
        return true;
    }

    public ViewMail toViewMailShare(long watcherId) {
        ViewMail vm = this.toViewMail();
        if (vm != null) {
            MessageBase ext = getExtDataShare(watcherId);
            if (ext != null) {
                vm.extData = ext;
            }
            return vm;
        }
        return null;
    }

    public MessageBase getExtDataShare(long watcherId) {
        return null;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
}
