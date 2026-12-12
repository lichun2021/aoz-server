package com.camelgames.doomsdayserver.battlechat.bean;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.battlechat.BattleChatType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopicComment;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "BattleChatTopic_")
public class BattleChatComment extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1;

    public static final String EntryTableName = "battle_chat_comment";

    protected long id;
    protected long topicId;
    protected long battleId;
    protected long warId;
    protected BattleChatType warType = BattleChatType.AlliBattle;
    protected long userId;
    protected int serverId;
    protected long createTime = Time.nowLong();
    protected int lan = GameLanguage.en_US.id();
    protected String name;
    protected long systemIcon;
    protected long customIcon;
    protected int iconBox;
    protected long allianceId;
    protected String allianceShortName;
    protected String defaultText = "";
    protected String atUser = "";
    protected int gif;
    protected int chatEffect;
   	protected int titleEffect;
   	protected int emojiGid;
   	protected long textId = -1;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.topicId = rs.getLong("topic_id");
        this.battleId = rs.getLong("battle_id");
        this.warId = rs.getLong("war_id");
        this.warType = IdEnum.get(BattleChatType.class, rs.getInt("war_type"));
        this.userId = rs.getLong("user_id");
        this.serverId = rs.getInt("server_id");
        this.createTime = rs.getLong("create_time");
        this.lan = rs.getInt("lan");
        this.name = rs.getString("name");
        this.systemIcon = rs.getLong("system_icon");
        this.customIcon = rs.getLong("custom_icon");
        this.iconBox = rs.getInt("icon_box");
        this.allianceId = rs.getLong("alliance_id");
        this.allianceShortName = rs.getString("short_name");
        try {
            this.defaultText = URLDecoder.decode(rs.getString("def_text"), "utf-8");
        } catch (Exception e) {
        }
        this.atUser = rs.getString("at_user");
        this.gif = rs.getInt("gif");
        this.chatEffect = rs.getInt("chat_effect");
        this.titleEffect = rs.getInt("title_effect");
        this.emojiGid = rs.getInt("emoji");
        this.textId = rs.getInt("text_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "topic_id", "battle_id", "war_id", "war_type", "user_id", "server_id", "create_time", "lan", "name", "system_icon", "custom_icon", "icon_box", "alliance_id",
                "short_name", "def_text", "at_user", "gif" ,"chat_effect", "title_effect", "emoji", "text_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        String defTxt = "";
        try {
            defTxt = URLEncoder.encode(this.defaultText, "utf8");
        } catch (Exception e) {
        }
        return new Object[] { id, topicId, battleId, warId, warType.id(), userId, serverId, createTime, lan, name, systemIcon, customIcon, iconBox, allianceId, allianceShortName, defTxt, atUser,
                gif ,chatEffect, titleEffect, emojiGid, textId };
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "topic_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.topicId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getTopicId() {
        return topicId;
    }

    public void setTopicId(long topicId) {
        this.topicId = topicId;
    }

    public long getBattleId() {
        return battleId;
    }

    public void setBattleId(long battleId) {
        this.battleId = battleId;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public BattleChatType getWarType() {
        return warType;
    }

    public void setWarType(BattleChatType warType) {
        this.warType = warType;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public int getLan() {
        return lan;
    }

    public void setLan(int lan) {
        this.lan = lan;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getSystemIcon() {
        return systemIcon;
    }

    public void setSystemIcon(long systemIcon) {
        this.systemIcon = systemIcon;
    }

    public long getCustomIcon() {
        return customIcon;
    }

    public void setCustomIcon(long customIcon) {
        this.customIcon = customIcon;
    }

    public int getIconBox() {
        return iconBox;
    }

    public void setIconBox(int iconBox) {
        this.iconBox = iconBox;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public String getAllianceShortName() {
        return allianceShortName;
    }

    public void setAllianceShortName(String allianceShortName) {
        this.allianceShortName = allianceShortName;
    }

    public String getDefaultText() {
        return defaultText;
    }

    public void setDefaultText(String defaultText) {
        this.defaultText = defaultText;
    }

    public String getAtUser() {
        return atUser;
    }

    public void setAtUser(String atUser) {
        this.atUser = atUser;
    }

    public int getGif() {
        return gif;
    }

    public void setGif(int gif) {
        this.gif = gif;
    }
    
    public int getChatEffect() {
		return chatEffect;
	}

	public void setChatEffect(int chatEffect) {
		this.chatEffect = chatEffect;
	}

	public int getTitleEffect() {
		return titleEffect;
	}

	public void setTitleEffect(int titleEffect) {
		this.titleEffect = titleEffect;
	}

    public int getEmojiGid() {
        return emojiGid;
    }

    public void setEmojiGid(int emojiGid) {
        this.emojiGid = emojiGid;
    }

    public long getTextId() {
        return textId;
    }

    public void setTextId(long textId) {
        this.textId = textId;
    }

    public void setCreateUser(ViewUserSimple view) {
        this.userId = view.id;
        this.serverId = view.serverId;
        this.lan = view.language;
        this.name = view.name;
        this.systemIcon = view.icon;
        this.customIcon = view.customIcon;
        if (view.iconBox != null) {
            this.iconBox = view.iconBox;
        }
        this.allianceId = view.allianceId;
        if (! StringUtil.isNullOrTrimEmpty(view.allianceShortName)) {
            this.allianceShortName = view.allianceShortName;
        }
        this.chatEffect = view.chatEffect == null?0: view.chatEffect;
    	this.titleEffect = view.titleEffect == null?0:view.titleEffect;
    }

    public ViewUserSimple getChatUser() {
        ViewUserSimple view = new ViewUserSimple();
        view.id = this.userId;
        view.language = this.lan;
        view.name = this.name;
        view.icon = this.systemIcon;
        view.customIcon = this.customIcon;
        view.iconBox = this.iconBox;
        view.allianceId = this.allianceId;
        view.serverId = this.serverId;
        if (this.allianceId != AllianceInfo.NO_ALLIANCE) {
            view.allianceShortName = this.allianceShortName;
        }
        view.chatEffect = this.chatEffect;
        view.titleEffect = this.titleEffect;
        if (this.allianceId != AllianceInfo.NO_ALLIANCE) {
            view.allianceShortName = this.allianceShortName;
        }
        
        return view;
    }

    public ViewTopicComment createViewComment() {
        ViewTopicComment view = new ViewTopicComment();
        view.commentId = this.id;
        view.topicId = this.topicId;
        view.sender = this.getChatUser();
        view.content = this.defaultText;
        view.textId = this.textId;
        if (!StringUtil.isNullOrTrimEmpty(this.atUser)) {
            view.atUserName = this.atUser;
        }
        view.sendTime = (int) (this.createTime / Time.Second);
        if (this.gif > 0) {
            view.gif = this.gif;
        }
        if (this.emojiGid > 0) {
            view.emoji = this.emojiGid;
        }
        return view;
    }

}
