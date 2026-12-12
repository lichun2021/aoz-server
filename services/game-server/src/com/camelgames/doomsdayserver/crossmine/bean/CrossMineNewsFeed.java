package com.camelgames.doomsdayserver.crossmine.bean;

import java.io.Serializable;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.annotation.JSONField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "cross_mine_news_feed")
public class CrossMineNewsFeed extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 3676499403961283066L;

    public static final transient String EntryTableName = "cross_mine_news_feed";
    private static TypeReference<NewsUserInfo> newsUserType = new TypeReference<NewsUserInfo>() {
    };

    private long id;
    private int groupId;
    private long nodeId;
    private long createTime;

    private int newsType; //0表示rob， 1表示occupy
    private boolean attackWin;

    private long attackUserId;
    private int attackServerId;
    private long defenceUserId;
    private int defenceServerId;
    private NewsUserInfo attacker = new NewsUserInfo();
    private NewsUserInfo defender = new NewsUserInfo();

    private transient Object[] oldColumnValue;

    public final static int NEWS_TYPE_ROB = 0;
    public final static int NEWS_TYPE_OCCUPY = 1;

    public static class NewsUserInfo implements Serializable {
        private static final long serialVersionUID = -6046335111944522785L;

        @JSONField(name = "uid")
        private long userId;
        @JSONField(name = "aid")
        private Long allianceId = -1L;

        @JSONField(name = "un")
        private String userName = "";

        @JSONField(name = "us")
        private long userSysIcon = 0l;

        @JSONField(name = "uc")
        private long userCusIcon = 0l;

        @JSONField(name = "afn")
        private String allianceFullName = "";

        @JSONField(name = "asn")
        private String allianceShortName = "";

        @JSONField(name = "si")
        private int serverId = -1;

        public long getUserId() {
            return userId;
        }

        public void setUserId(long userId) {
            this.userId = userId;
        }

        public Long getAllianceId() {
            return allianceId;
        }

        public void setAllianceId(Long allianceId) {
            this.allianceId = allianceId;
        }

        public String getUserName() {
            return userName;
        }

        public void setUserName(String userName) {
            this.userName = userName;
        }

        public long getUserSysIcon() {
            return userSysIcon;
        }

        public void setUserSysIcon(long userSysIcon) {
            this.userSysIcon = userSysIcon;
        }

        public long getUserCusIcon() {
            return userCusIcon;
        }

        public void setUserCusIcon(long userCusIcon) {
            this.userCusIcon = userCusIcon;
        }

        public String getAllianceFullName() {
            return allianceFullName;
        }

        public void setAllianceFullName(String allianceFullName) {
            this.allianceFullName = allianceFullName;
        }

        public String getAllianceShortName() {
            return allianceShortName;
        }

        public void setAllianceShortName(String allianceShortName) {
            this.allianceShortName = allianceShortName;
        }

        public int getServerId() {
            return serverId;
        }

        public void setServerId(int serverId) {
            this.serverId = serverId;
        }

    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.groupId = rs.getInt("group_id");
        this.nodeId = rs.getLong("node_id");
        this.createTime = rs.getLong("create_time");
        this.newsType = rs.getInt("news_type");
        this.attackWin = rs.getBoolean("attack_win");
        this.attackUserId = rs.getLong("attack_user_id");
        this.attackServerId = rs.getInt("attack_server_id");
        this.defenceUserId = rs.getLong("defence_user_id");
        this.defenceServerId = rs.getInt("defence_server_id");

        this.attacker = JSON.parseObject(rs.getString("attacker"), newsUserType);
        this.defender = JSON.parseObject(rs.getString("defender"), newsUserType);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "group_id", "node_id", "create_time", "news_type", "attack_win", "attack_user_id", "attack_server_id", "defence_user_id",
                "defence_server_id", "attacker", "defender" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.groupId, this.nodeId, this.createTime, this.newsType, this.attackWin, this.attackUserId, this.attackServerId,
                this.defenceUserId, this.defenceServerId, JSON.toJSONString(attacker), JSON.toJSONString(defender) };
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
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "" };
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.id };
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }


    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getAttackUserId() {
        return attackUserId;
    }

    public void setAttackUserId(long attackUserId) {
        this.attackUserId = attackUserId;
    }

    public int getAttackServerId() {
        return attackServerId;
    }

    public void setAttackServerId(int attackServerId) {
        this.attackServerId = attackServerId;
    }

    public long getDefenceUserId() {
        return defenceUserId;
    }

    public void setDefenceUserId(long defenceUserId) {
        this.defenceUserId = defenceUserId;
    }

    public int getDefenceServerId() {
        return defenceServerId;
    }

    public void setDefenceServerId(int defenceServerId) {
        this.defenceServerId = defenceServerId;
    }

    public long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public boolean isAttackWin() {
        return attackWin;
    }

    public void setAttackWin(boolean attackWin) {
        this.attackWin = attackWin;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public int getNewsType() {
        return newsType;
    }

    public void setNewsType(int newsType) {
        this.newsType = newsType;
    }

    public void fillUserInfo(CrossMineServerUserBase attackUserBase, CrossMineServerUserBase defendUserBase, CrossMineServerAlliance attackAlliance,
            CrossMineServerAlliance defendAlliance) {
        this.attackUserId = attackUserBase.getUserId();
        this.attackServerId = attackUserBase.getServerId();
        this.defenceUserId = defendUserBase.getUserId();
        this.defenceServerId = defendUserBase.getServerId();
        this.attacker = createNewsUserInfo(attackUserBase, attackAlliance);
        this.defender = createNewsUserInfo(defendUserBase, defendAlliance);
    }

    private NewsUserInfo createNewsUserInfo(CrossMineServerUserBase userBase, CrossMineServerAlliance alliance) {
        NewsUserInfo user = new NewsUserInfo();
        user.userId = userBase.getUserId();
        user.serverId = userBase.getServerId();
        user.userSysIcon = userBase.getSysIcon();
        user.userCusIcon = userBase.getCusIcon();
        user.userName = userBase.getName();
        if (alliance != null) {
            user.allianceId = alliance.getAllianceId();
            user.allianceShortName = alliance.getShortName();
            user.allianceFullName = alliance.getName();
        } else {
            user.allianceId = 0L;
        }
        return user;
    }

    public ViewUserSimple getAttackerView() {
        return getUserView(this.attacker);
    }

    public ViewUserSimple getDefenderView() {
        return getUserView(this.defender);
    }

    private ViewUserSimple getUserView(NewsUserInfo user) {
        ViewUserSimple view = new ViewUserSimple();
        view.id = user.userId;
        view.name = user.userName;
        view.icon = user.userSysIcon;
        view.customIcon = user.userCusIcon;
        view.allianceId = user.allianceId;
        view.serverId = user.serverId;
        if (user.allianceId > 0) {
            view.allianceFullName = user.allianceFullName;
            view.allianceShortName = user.allianceShortName;
        }
        return view;
    }
}
