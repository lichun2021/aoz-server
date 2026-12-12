package com.camelgames.doomsdayserver.battlechat.bean;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.BattleReportShareType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.ViewChatType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.battlechat.BattleChatType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.bean.mail.PvpUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBattleReportShare;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewChat;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWServers;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopic;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "BattleChatTopic_")
public class BattleChatTopic extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1;

    public static final String EntryTableName = "battle_chat_topic";

    protected long id;
    protected long battleId;
    protected long warId;
    protected BattleChatType warType = BattleChatType.AlliBattle;
    protected long userId;
    protected int serverId;
    protected long createTime = Time.nowLong();
    protected int fromServerId;
    protected int toServerId;
    protected int lan = GameLanguage.en_US.id();
    protected String name;
    protected long systemIcon;
    protected long customIcon;
    protected int iconBox;
    protected long allianceId;
    protected String allianceShortName;
    protected String defaultText = "";
    protected long changeTime = Time.nowLong();
    protected int likeNum;
    protected int commentNum;
    protected List<Integer> servers = Lists.newArrayList();
    protected long battleReport;
    protected int gif;
    protected int chatEffect;
	protected int titleEffect;
	protected int emojiGid;
	protected long textId = -1;
	protected int cate;
	protected String ewServers = "";

	private transient Object[] oldColumnValue;
	
	private static class EWServers {
        public long season;
        public String servers;//按排名 serverid,kingdomIcon,serverId,kingdomIcon
    }

    private static final TypeReference<EWServers> ewServerType = new TypeReference<EWServers>() {
    };

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.battleId = rs.getLong("battle_id");
        this.warId = rs.getLong("war_id");
        this.warType = IdEnum.get(BattleChatType.class, rs.getInt("war_type"));
        this.userId = rs.getLong("user_id");
        this.serverId = rs.getInt("server_id");
        this.createTime = rs.getLong("create_time");
        this.fromServerId = rs.getInt("from_svr");
        this.toServerId = rs.getInt("to_svr");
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
        this.changeTime = rs.getLong("change_time");
        this.likeNum = rs.getInt("like_num");
        this.commentNum = rs.getInt("comment_num");
        this.servers = GameUtility.convertStringToList(rs.getString("servers"), Integer.class);
        this.battleReport = rs.getLong("battle_report");
        this.gif = rs.getInt("gif");
        this.chatEffect = rs.getInt("chat_effect");
        this.titleEffect = rs.getInt("title_effect");
        this.emojiGid = rs.getInt("emoji");
        this.textId = rs.getLong("text_id");
        this.cate = rs.getInt("cate");
        this.ewServers = rs.getString("ew_servers");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "battle_id", "war_id", "war_type", "user_id", "server_id", "create_time", "from_svr", "to_svr", "lan", "name", "system_icon", "custom_icon", "icon_box",
                "alliance_id", "short_name", "def_text", "change_time", "like_num", "comment_num", "servers", "battle_report", "gif" , "chat_effect", "title_effect", "emoji", "text_id","cate","ew_servers"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        String defTxt = "";
        try {
            defTxt = URLEncoder.encode(this.defaultText, "utf8");
        } catch (Exception e) {
        }
        return new Object[] { this.id, this.battleId, this.warId, this.warType.id(), this.userId, this.serverId, this.createTime, this.fromServerId, this.toServerId, this.lan, this.name,
                this.systemIcon, this.customIcon, this.iconBox, this.allianceId, this.allianceShortName, defTxt, this.changeTime, this.likeNum, this.commentNum, GameUtility.convertListToString(
                        this.servers), this.battleReport, this.gif, this.chatEffect, this.titleEffect, this.emojiGid, this.textId, this.cate,this.ewServers};
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "battle_id" };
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
        return new long[] { this.battleId };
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

    public int getFromServerId() {
        return fromServerId;
    }

    public void setFromServerId(int fromServerId) {
        this.fromServerId = fromServerId;
    }

    public int getToServerId() {
        return toServerId;
    }

    public void setToServerId(int toServerId) {
        this.toServerId = toServerId;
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

    public long getChangeTime() {
        return changeTime;
    }

    public void setChangeTime(long changeTime) {
        this.changeTime = changeTime;
    }

    public int getLikeNum() {
        return likeNum;
    }

    public void setLikeNum(int likeNum) {
        this.likeNum = likeNum;
    }

    public int getCommentNum() {
        return commentNum;
    }

    public void setCommentNum(int commentNum) {
        this.commentNum = commentNum;
    }

    public List<Integer> getServers() {
        return servers;
    }

    public void setServers(List<Integer> servers) {
        this.servers = servers;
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

    public void setCreateUser(ViewUserSimple view) {
        this.userId = view.id;
        if(view.serverId != null) {
        	this.serverId = view.serverId;
        }
        if(view.language != null) {
        	this.lan = view.language;
        }
        this.name = view.name;
        if(view.icon != null) {
        	this.systemIcon = view.icon;
        }
        if(view.customIcon != null) {
        	this.customIcon = view.customIcon;
        }
        if (view.iconBox != null) {
            this.iconBox = view.iconBox;
        }
        if(view.allianceId != null) {
        	this.allianceId = view.allianceId;
        }
        if (! StringUtil.isNullOrTrimEmpty(view.allianceShortName)) {
            this.allianceShortName = view.allianceShortName;
        }
        this.chatEffect = view.chatEffect == null?0:view.chatEffect;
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
        if(this.serverId != 0) {
        	view.serverId = serverId;
        }
        view.chatEffect = this.chatEffect;
        view.titleEffect = this.titleEffect;
        if (this.allianceId != AllianceInfo.NO_ALLIANCE) {
            view.allianceShortName = this.allianceShortName;
        }
        return view;
    }

    public void addCommentNum() {
        this.commentNum += 1;
        this.changeTime = Time.nowLong();
    }

    public void subCommentNum() {
        this.commentNum -= 1;
        this.changeTime = Time.nowLong();
    }

    public void addLikeNum() {
        this.likeNum += 1;
        this.changeTime = Time.nowLong();
    }

    public long getBattleReport() {
        return battleReport;
    }

    public void setBattleReport(long battleReport) {
        this.battleReport = battleReport;
    }

    public int getGif() {
        return gif;
    }

    public void setGif(int gif) {
        this.gif = gif;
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
    
    public int getCate() {
		return cate;
	}

	public void setCate(int cate) {
		this.cate = cate;
	}

    public ViewTopic createViewTopic(boolean isFollow, BattleChatShare allianceShare, int newCommentNum) {
        ViewTopic view = new ViewTopic();
        view.id = this.id;
        view.title = "";
        view.sender = this.getChatUser();
        view.sendTime = (int) (this.createTime / Time.Second);
        view.likeNum = this.likeNum;
        view.commentNum = this.commentNum;
        view.lastCommentTime = (int) (this.changeTime / Time.Second);
        view.content = this.defaultText;
        view.textId = this.textId;
        view.battleChatSvr = this.serverId;
        view.battleChatFollow = isFollow ? 2 : 1;
        view.newCommentNum = newCommentNum;
        view.cate = this.cate;
        if (this.gif > 0) {
            view.gif = this.gif;
        }
        if (this.emojiGid > 0) {
            view.emoji = this.emojiGid;
        }
        if (this.battleReport > 0) {
            view.topicType = 20;
            ViewBattleReportShare shareReport = null;
            if (allianceShare != null && allianceShare.getMailType() == MailType.Pvp) {
                PvpMail mail = (PvpMail) allianceShare.fromData();
                shareReport = new ViewBattleReportShare();

                if (mail.isOld()) {
                    long otherUserId = UserInfo.NO_USER;

                    boolean isAttacker = mail.getAttackers().containsKey(allianceShare.getSenderId());
                    if (isAttacker) {
                        shareReport.shareType = BattleReportShareType.AttackOther.id();
                        otherUserId = mail.getLocUser();
                        shareReport.win = mail.isWin();
                    } else {
                        shareReport.shareType = BattleReportShareType.BeingAttacked.id();
                        otherUserId = mail.firstAttackerId();
                        shareReport.win = !mail.isWin();
                    }

                    if (otherUserId == UserInfo.NO_USER) {
                        shareReport.otherUserName = "(" + mail.getLocAllianceShortName() + ")" + mail.getLocAllianceFullName();
                    } else {
                        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(otherUserId);
                        if (worldUser == null)
                            return null;
                        shareReport.otherUserName = worldUser.getName();
                        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(worldUser.getAllianceId());
                        if (worldAlliance != null)
                            shareReport.otherAllianceShortName = worldAlliance.getShortName();
                    }
                } else {
                    PvpUser otherUser = null;
                    boolean isAttacker = mail.getAttackers().containsKey(allianceShare.getSenderId());
                    if (isAttacker) {
                        shareReport.shareType = BattleReportShareType.AttackOther.id();
                        shareReport.win = mail.isWin();
                        otherUser = mail.getLocPvpUserInfo();
                    } else {
                        shareReport.shareType = BattleReportShareType.BeingAttacked.id();
                        shareReport.win = !mail.isWin();
                        otherUser = mail.firstAttacker();
                    }

                    if (otherUser == null) {
                        shareReport.otherUserName = "(" + mail.getLocAllianceShortName() + ")" + mail.getLocAllianceFullName();
                    } else {
                        shareReport.otherUserName = otherUser.getUserName();
                        if (otherUser.getAllianceId() > AllianceInfo.NO_ALLIANCE) {
                            shareReport.otherAllianceShortName = otherUser.getAllianceShortName();
                        }
                    }
                }
                shareReport.otherBuildingGid = mail.getLocGid();
                shareReport.shareMailId = allianceShare.getId();
                if(mail.getValleyWarId() > 0 && mail.getLocX() > 0) {
                	shareReport.valleyNodeId = mail.getLocX();
                }
                if(mail.getTkWarId() > 0 && mail.getLocX() > 0) {
                	shareReport.tkNodeId = mail.getLocX();
                }
                if(mail.getItemGid() > 0) {
                	shareReport.royalItemGid = mail.getItemGid();
                }
                if(mail.getSurvivalWarId() > 0 && mail.getLocX() > 0) {
                	shareReport.swNodeId = mail.getLocX();
                }
            }
            if (shareReport != null) {
                view.extData = shareReport;
            } else {
                if (allianceShare != null && allianceShare.getGiveFlower() != null) {
                    view.topicType = ViewChatType.GiveFlower.id();
                    view.extData = allianceShare.getViewShareGiveFlower();
                }
            }
        }
        if(!StringUtil.isNullOrTrimEmpty(this.ewServers)) {
        	view.extData = getEwservers();
        }
        return view;
    }

    public ViewChat createViewChat() {
        ViewChat view = new ViewChat();
        view.id = id;
        view.sender = this.getChatUser();
        view.allianceId = this.getAllianceId();
        view.message = this.getDefaultText();
        view.sendTime = (int) (this.createTime / Time.Second);
        view.type = ViewChatType.CrossAlliBattle.id();
        if (this.gif > 0) {
            view.gif = this.gif;
        }
        if (this.emojiGid > 0) {
            view.emoji = this.emojiGid;
        }
        return view;
    }
    
    public ViewEWServers getEwservers() {
    	EWServers e = JSON.parseObject(this.ewServers, ewServerType);
    	ViewEWServers view = new ViewEWServers();
    	view.type = 1;
    	view.season = e.season;
    	view.servers = e.servers;
    	return view;
    }
    
    public void setEwServers(long season, String servers) {
    	EWServers e = new EWServers();
    	e.season = season;
    	e.servers = servers;
    	this.ewServers = JSON.toJSONString(e);
    }

}
