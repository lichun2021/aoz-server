package com.camelgames.doomsdayserver.bean.mail;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailSpyPassive;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailSpyPassive;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "spy_p_m")
public class SpyPassiveMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.SpyPassive);
    }

    public static transient String EntryTableName = "mail_spy_passive";

    private long attackerId;
    private long allianceId;
    private int attackerX;
    private int attackerY;
    private int atkSpyLvl;
    private int spyNode; // 被侦察区域的类型，如玩家主城，营地1，营地2等
    private long nodeId;
    private PvpUser attackerInfo;
    
    private long legendReportId;
    private int legendServer;
    private long legendWarId;
    private int legendBattleServer;
    private int nodex = -1;
    private int nodey = -1;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.attackerId = rs.getLong("attk_id");
        this.allianceId = rs.getLong("alliance_id");
        this.attackerX = rs.getInt("attacker_x");
        this.attackerY = rs.getInt("attacker_y");
        this.atkSpyLvl = rs.getInt("atk_spy_lvl");
        this.spyNode = rs.getInt("spy_node");
        this.nodeId = rs.getLong("node_id");
        String str = rs.getString("attacker_info");
        if (StringUtil.isNullOrTrimEmpty(str)) {
            this.attackerInfo = null;
        } else {
            this.attackerInfo = JSON.parseObject(str, new TypeReference<PvpUser>() {
            });
        }
        
        this.legendReportId = rs.getLong("legend_report_id");
        this.legendServer = rs.getInt("legend_server");
        this.legendWarId = rs.getLong("legend_war_id");
        this.legendBattleServer = rs.getInt("legend_battle_server");
        this.nodex = rs.getInt("nodex");
        this.nodey = rs.getInt("nodey");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "attk_id", "alliance_id", "attacker_x", "attacker_y", "atk_spy_lvl",
                "spy_node", "node_id", "attacker_info",  "legend_report_id", "legend_server", "legend_war_id", "legend_battle_server", "nodex", "nodey" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.attackerId, this.allianceId, this.attackerX, this.attackerY, this.atkSpyLvl, this.spyNode, this.nodeId, this.attackerInfo == null ? "" : JSON.toJSONString(this.attackerInfo) ,
                        this.legendReportId, this.legendServer, this.legendWarId, this.legendBattleServer, this.nodex, this.nodey };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getAttackerId() {
        return attackerId;
    }

    public void setAttackerId(long attackerId) {
        this.attackerId = attackerId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getAtkSpyLvl() {
        return atkSpyLvl;
    }

    public void setAtkSpyLvl(int atkSpyLvl) {
        this.atkSpyLvl = atkSpyLvl;
    }

    public int getSpyNode() {
        return spyNode;
    }

    public void setSpyNode(int spyNode) {
        this.spyNode = spyNode;
    }

    public int getAttackerX() {
        return attackerX;
    }

    public void setAttackerX(int attackerX) {
        this.attackerX = attackerX;
    }

    public int getAttackerY() {
        return attackerY;
    }

    public void setAttackerY(int attackerY) {
        this.attackerY = attackerY;
    }

    public long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }
    
    public long getLegendReportId() {
        return legendReportId;
    }

    public void setLegendReportId(long legendReportId) {
        this.legendReportId = legendReportId;
    }

    public int getLegendServer() {
        return legendServer;
    }

    public long getLegendWarId() {
        return legendWarId;
    }

    public void setLegendServer(int legendServer) {
        this.legendServer = legendServer;
    }

    public void setLegendWarId(long legendWarId) {
        this.legendWarId = legendWarId;
    }

    public int getLegendBattleServer() {
        return legendBattleServer;
    }

    public void setLegendBattleServer(int legendBattleServer) {
        this.legendBattleServer = legendBattleServer;
    }

    public int getNodex() {
        return nodex;
    }

    public int getNodey() {
        return nodey;
    }

    public void setNodex(int nodex) {
        this.nodex = nodex;
    }

    public void setNodey(int nodey) {
        this.nodey = nodey;
    }


    @Override
    public MessageBase getExtData() {
        ViewMailSpyPassive ext = new ViewMailSpyPassive();
        ViewUserSimple attacker = null;
        if (this.attackerInfo != null) {
            attacker = new ViewUserSimple();
            attacker.id = this.attackerInfo.getUserId();
            attacker.customIcon = this.attackerInfo.getUserCusIcon();
            attacker.icon = this.attackerInfo.getUserSysIcon();
            attacker.name = this.attackerInfo.getUserName();
            if (this.attackerInfo.getAllianceId() > 0) {
                attacker.allianceFlag = this.attackerInfo.getAllianceFlag();
                attacker.allianceId = this.attackerInfo.getAllianceId();
                attacker.allianceFullName = this.attackerInfo.getAllianceFullName();
                attacker.allianceShortName = this.attackerInfo.getAllianceShortName();
            } else {
                attacker.allianceId = 0l;
            }
        } else {
            attacker = ViewService.instance.createMailUserInfoView(this.attackerId);
        }
        attacker.x = this.attackerX;
        attacker.y = this.attackerY;
        ext.attacker = attacker;
        ext.attackerSpyLvl = this.atkSpyLvl;
        ext.spyNodeGid = this.spyNode;
        
        if (this.nodex != -1 && this.nodey != -1) {
            ext.x = this.nodex;
            ext.y = this.nodey;
        } else if (this.nodeId != 0) {
            ext.x = MapNode.idToX(this.nodeId);
            ext.y = MapNode.idToY(this.nodeId);
        }

//        if (this.nodeId != 0) {
//            ext.x = MapNode.idToX(this.nodeId);
//            ext.y = MapNode.idToY(this.nodeId);
//        }

        return ext;
    }

    @Override
    public boolean isValid() {
        if (this.attackerInfo != null)
            return true;
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(this.attackerId);
        return worldUser != null;
    }

    public PvpUser getAttackerInfo() {
        return attackerInfo;
    }

    public void setAttackerInfo(PvpUser attackerInfo) {
        this.attackerInfo = attackerInfo;
    }
    
    public static ViewLWMailSpyPassive toLW(SpyPassiveMail mail) {
        ViewLWMailSpyPassive view = new ViewLWMailSpyPassive();
        view.id = mail.getId();
        view.userId = mail.getUserId();
        view.sender = mail.getSender();
        view.receiver = mail.getReceiver();
        view.mailType = mail.getMailType().id();
        view.sendTime = (int) mail.getSendTime();
        view.titleId = mail.getTitle();
        view.contentId = mail.getContent();
        view.reward = GameUtility.convertListToString(mail.reward);
        view.attackerId = mail.getAttackerId();
        view.allianceId = mail.getAllianceId();
        view.attackerX = mail.getAttackerX();
        view.attackerY = mail.getAttackerY();
        view.atkSpyLvl = mail.getAtkSpyLvl();
        view.spyNode = mail.getSpyNode();
        view.nodeId = mail.getNodeId();
        view.attackerInfo = JSON.toJSONString(mail.getAttackerInfo());
        view.legendReportId = mail.getLegendReportId();
        view.legendServer = mail.getLegendServer();
        view.legendWarId = mail.getLegendWarId();
        view.legendBattleServer = mail.legendBattleServer;
        view.nodex = mail.nodex;
        view.nodey = mail.nodey;
        return view;
    }

    public static SpyPassiveMail fromLw(ViewLWMailSpyPassive view) {
        SpyPassiveMail mail = new SpyPassiveMail();
        mail.id = view.id;
        mail.userId = view.userId;
        mail.sender = view.sender;
        mail.receiver = view.receiver;
        mail.mailType = IdEnum.get(MailType.class, view.mailType);
        mail.sendTime = view.sendTime;
        mail.titleId = view.titleId;
        mail.contentId = view.contentId;
        mail.reward = GameUtility.convertStringToList(view.reward, Integer.class);
        mail.attackerId = view.attackerId;
        mail.allianceId = view.allianceId;
        mail.attackerX = view.attackerX;
        mail.attackerY = view.attackerY;
        mail.atkSpyLvl = view.atkSpyLvl;
        mail.spyNode = view.spyNode;
        mail.nodeId = view.nodeId;
        mail.attackerInfo = JSON.parseObject(view.attackerInfo, new TypeReference<PvpUser>() {
        });
        mail.legendReportId = view.legendReportId;
        mail.legendServer = view.legendServer;
        mail.legendWarId = view.legendWarId;
        mail.legendBattleServer = view.legendBattleServer;
        mail.nodex = view.nodex;
        mail.nodey = view.nodey;
        return mail;
    }

}
