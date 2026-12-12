package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.annotation.JSONField;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailBattleUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailCrossMinePvp;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailSolider;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "cross_mine_pvp_m")
public class CrossMineBattleMail extends MailBasic {

    private static final long serialVersionUID = 4747090424430595720L;

    private static TypeReference<PvpUser> pvpUserType = new TypeReference<PvpUser>() {
    };

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.CrossMineOccupyBattle);
        ValidateTypes.add(MailType.CrossMineRobBattle);
    }

    public static transient String EntryTableName = "mail_cross_mine_battle";

    private long playBackId; // 战斗录像ID,唯一的
    private boolean win; // 进攻方是否胜利
    private int robResource; //抢夺的铀矿资源
    private long attackerNodeId = 0; //进攻玩家进攻之前所占领
    private PvpUser attacker = new PvpUser();
    
    private long defenderNodeId = 0;
    private PvpUser defender = new PvpUser();
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.playBackId = rs.getLong("play_back_id");
        this.win = rs.getBoolean("win");
        this.robResource = rs.getInt("rob_resource");
        this.attackerNodeId = rs.getLong("attacker_node_id");
        this.attacker = JSON.parseObject(rs.getString("attacker"), pvpUserType);
        this.defenderNodeId = rs.getLong("defender_node_id");
        this.defender = JSON.parseObject(rs.getString("defender"), pvpUserType);
    }

    @JSONField(serialize = false, deserialize = false)
    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "play_back_id", "win",
                "rob_resource", "attacker_node_id", "attacker", "defender_node_id", "defender" };
    }

    @JSONField(serialize = false, deserialize = false)
    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.playBackId, win, robResource, attackerNodeId, JSON.toJSONString(attacker), defenderNodeId, JSON.toJSONString(defender) };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getPlayBackId() {
        return playBackId;
    }

    public void setPlayBackId(long playBackId) {
        this.playBackId = playBackId;
    }


    public boolean isWin() {
        return win;
    }

    public void setWin(boolean win) {
        this.win = win;
    }

    @JSONField(serialize = false, deserialize = false)
    @Override
    public MessageBase getExtData() {
        ViewMailCrossMinePvp ext = new ViewMailCrossMinePvp();
        ext.atkVictory = this.win;
        ext.playBackId = this.playBackId;
        ext.robResource = this.robResource;

        ext.attackerNodeId = this.attackerNodeId;
        ext.defenderNodeId = this.defenderNodeId;
        ext.attackers = createBattleUserList(this.attacker);
        ext.defenders = createBattleUserList(this.defender);
        return ext;
    }

    private List<ViewMailBattleUser> createBattleUserList(PvpUser pvpUser) {
        List<ViewMailBattleUser> battleUsers = new ArrayList<ViewMailBattleUser>();
        battleUsers.add(pvpUserToViewMail(pvpUser));
        return battleUsers;
    }

    public static ViewMailBattleUser pvpUserToViewMail(PvpUser pvpUser) {
        ViewMailBattleUser vmbu = new ViewMailBattleUser();
        vmbu.user = new ViewUserSimple();
        vmbu.user.id = pvpUser.getUserId();
        vmbu.user.name = pvpUser.getUserName();
        vmbu.user.icon = pvpUser.getUserSysIcon();
        vmbu.user.customIcon = pvpUser.getUserCusIcon();
        vmbu.user.serverId = pvpUser.getServerId();
        if (pvpUser.getAllianceId() != null && pvpUser.getAllianceId() > 0) {
            vmbu.user.allianceId = pvpUser.getAllianceId();
            vmbu.user.allianceFullName = pvpUser.getAllianceFullName();
            vmbu.user.allianceShortName = pvpUser.getAllianceShortName();
        } else {
            vmbu.user.allianceId = 0L;
        }

        vmbu.effs = pvpUser.getTechs();
        
        Map<Integer, ViewMailSolider> soliderMaps = Maps.newHashMap();
        for (Entry<Integer, Integer> ent : pvpUser.getSurvivals().entrySet()) {
            int id = ent.getKey();
            getSolider(soliderMaps, id).survival += ent.getValue();
        }

        for (Entry<Integer, Integer> ent : pvpUser.getDeaths().entrySet()) {
            int id = ent.getKey();
            getSolider(soliderMaps, id).death += ent.getValue();
        }

        for (Entry<Integer, Integer> ent : pvpUser.getWounded().entrySet()) {
            int id = ent.getKey();
            getSolider(soliderMaps, id).injury += ent.getValue();
        }

        for (Entry<Integer, Integer> ent : pvpUser.getKills().entrySet()) {
            int id = ent.getKey();
            getSolider(soliderMaps, id).kill += ent.getValue();
        }

        if (pvpUser.getKillsPop() != null) {
            for (Entry<Integer, Integer> ent : pvpUser.getKillsPop().entrySet()) {
                int id = ent.getKey();
                getSolider(soliderMaps, id).killPop += ent.getValue();
            }
        }

        if (soliderMaps.size() != 0) {
            vmbu.soliders = Lists.newArrayList(soliderMaps.values());
        }
        return vmbu;
    }

    private static ViewMailSolider getSolider(Map<Integer, ViewMailSolider> soliderMaps, int id) {
        ViewMailSolider view = soliderMaps.get(id);
        if (view == null) {
            view = new ViewMailSolider(id);
            soliderMaps.put(id, view);
        }

        return view;
    }

    public void setRobResource(int robResource) {
        this.robResource = robResource;
    }

    public void setAttackerNodeId(long attackerNodeId) {
        this.attackerNodeId = attackerNodeId;
    }

    public void setAttacker(PvpUser attacker) {
        this.attacker = attacker;
    }

    public void setDefenderNodeId(long defenderNodeId) {
        this.defenderNodeId = defenderNodeId;
    }

    public void setDefender(PvpUser defender) {
        this.defender = defender;
    }

    public boolean isAttacker(long userId) {
        return this.attacker.getUserId() == userId;
    }

    public PvpUser getAttacker() {
        return attacker;
    }

    public PvpUser getDefender() {
        return defender;
    }

    public int getRobResource() {
        return robResource;
    }

    public long getAttackerNodeId() {
        return attackerNodeId;
    }

    public long getDefenderNodeId() {
        return defenderNodeId;
    }

}
