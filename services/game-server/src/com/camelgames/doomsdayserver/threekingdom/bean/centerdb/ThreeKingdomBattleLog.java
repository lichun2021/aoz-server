package com.camelgames.doomsdayserver.threekingdom.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "three_kingdom_battle_log")
public class ThreeKingdomBattleLog extends EntryObject implements SqlObject {

	private static final TypeReference<PvpMail> PVP_MAIL_TYPE = new TypeReference<PvpMail>() {
    };
    
    private static final long serialVersionUID = -1974645456762962887L;

    public static final String EntryTableName = "three_kingdom_battle_log";

    private long id;
    private long warId;
    private int nodeId;
    private String attAlliShortName;
    private String attUserName;
    private int attServerId;
    private String defAlliShortName;
    private String defUserName;
    private int defServserId;

    private int killCount;
    private int battleTime;
    private Boolean isAttackerWin;
    private long attUserId;
    private long defUserId;
    private int lostCount;
    private int itemId;
    private int itemLevel;
    
    private int attackerLostPower;
    private int defenderLostPower;
    private int attackerOldPower;
    
	private long attackerSystemIcon = -1l;
	private long attackerCustomIcon = -1l;
    private long defenderSystemIcon = -1l;
    private long defenderCustomIcon = -1l;
    private int attkIconBox;
	private int defIconBox;
	private int attackerDie;
	private int winCount;//进攻方连胜次数
	private String mailData;
	private long attackAllianceId;
	private long defendAllianceId;

	private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.nodeId = rs.getInt("node_id");
        this.attAlliShortName = rs.getString("att_alli_short_name");
        this.attUserName = rs.getString("att_user_name");
        this.attServerId = rs.getInt("att_server_id");
        this.defAlliShortName = rs.getString("def_alli_short_name");
        this.defUserName = rs.getString("def_user_name");
        this.defServserId = rs.getInt("def_server_id");
        this.killCount = rs.getInt("kill_count");
        this.battleTime = rs.getInt("battle_time");
        this.isAttackerWin = rs.getBoolean("is_attack_win");
        this.attUserId = rs.getLong("att_user_id");
        this.defUserId = rs.getLong("def_user_id");
        this.lostCount = rs.getInt("lost_count");
        this.itemId = rs.getInt("item_id");
        this.itemLevel = rs.getInt("item_level");
        this.attackerLostPower = rs.getInt("attacker_lost_power");
        this.defenderLostPower = rs.getInt("defender_lost_power");
        this.attackerOldPower = rs.getInt("attacker_old_power");
        this.attackerSystemIcon = rs.getLong("attacker_system_icon");
        this.attackerCustomIcon = rs.getLong("attacker_custom_icon");
        this.defenderSystemIcon = rs.getLong("defender_system_icon");
        this.defenderCustomIcon = rs.getLong("defender_custom_icon");
        this.attkIconBox = rs.getInt("attk_iconbox");
        this.defIconBox = rs.getInt("def_iconbox");
        this.attackerDie = rs.getInt("attacker_die");
        this.winCount = rs.getInt("win_count");
        this.mailData = rs.getString("mail_data");
        this.attackAllianceId = rs.getLong("attack_alliance_id");
        this.defendAllianceId = rs.getLong("defend_alliance_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "node_id", "att_alli_short_name", "att_user_name", "att_server_id", "def_alli_short_name", "def_user_name", "def_server_id", "kill_count", "battle_time",
                "is_attack_win", "att_user_id", "def_user_id", "lost_count", "item_id", "item_level","attacker_lost_power", "defender_lost_power","attacker_old_power",
                "attacker_system_icon","attacker_custom_icon","defender_system_icon","defender_custom_icon","attk_iconbox","def_iconbox","attacker_die","win_count","mail_data","attack_alliance_id","defend_alliance_id"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.nodeId, this.attAlliShortName, this.attUserName, this.attServerId, this.defAlliShortName, this.defUserName, this.defServserId, this.killCount,
                this.battleTime, this.isAttackerWin, this.attUserId, this.defUserId, this.lostCount, this.itemId, this.itemLevel,this.attackerLostPower,this.defenderLostPower ,this.attackerOldPower,
                this.attackerSystemIcon,this.attackerCustomIcon,this.defenderSystemIcon,this.defenderCustomIcon,this.attkIconBox, this.defIconBox , this.attackerDie, this.winCount,this.mailData,this.attackAllianceId,this.defendAllianceId};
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
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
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

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public int getNodeId() {
        return nodeId;
    }

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }

    public String getAttUserName() {
        return attUserName;
    }

    public void setAttUserName(String attUserName) {
        this.attUserName = attUserName;
    }

    public int getAttServerId() {
        return attServerId;
    }

    public void setAttServerId(int attServerId) {
        this.attServerId = attServerId;
    }

    public String getDefUserName() {
        return defUserName;
    }

    public void setDefUserName(String defUserName) {
        this.defUserName = defUserName;
    }

    public int getDefServserId() {
        return defServserId;
    }

    public void setDefServserId(int defServserId) {
        this.defServserId = defServserId;
    }

    public int getKillCount() {
        return killCount;
    }

    public void setKillCount(int killCount) {
        this.killCount = killCount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Boolean getIsAttackerWin() {
        return isAttackerWin;
    }

    public void setIsAttackerWin(Boolean isAttackerWin) {
        this.isAttackerWin = isAttackerWin;
    }

    public int getBattleTime() {
        return battleTime;
    }

    public void setBattleTime(int battleTime) {
        this.battleTime = battleTime;
    }

    public String getAttAlliShortName() {
        return attAlliShortName;
    }

    public void setAttAlliShortName(String attAlliShortName) {
        this.attAlliShortName = attAlliShortName;
    }

    public String getDefAlliShortName() {
        return defAlliShortName;
    }

    public void setDefAlliShortName(String defAlliShortName) {
        this.defAlliShortName = defAlliShortName;
    }

    public long getAttUserId() {
        return attUserId;
    }

    public void setAttUserId(long attUserId) {
        this.attUserId = attUserId;
    }

    public long getDefUserId() {
        return defUserId;
    }

    public void setDefUserId(long defUserId) {
        this.defUserId = defUserId;
    }

    public int getLostCount() {
        return lostCount;
    }

    public void setLostCount(int lostCount) {
        this.lostCount = lostCount;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getItemLevel() {
        return itemLevel;
    }

    public void setItemLevel(int itemLevel) {
        this.itemLevel = itemLevel;
    }
    
    public int getAttackerLostPower() {
		return attackerLostPower;
	}

	public void setAttackerLostPower(int attackerLostPower) {
		this.attackerLostPower = attackerLostPower;
	}

	public int getDefenderLostPower() {
		return defenderLostPower;
	}

	public void setDefenderLostPower(int defenderLostPower) {
		this.defenderLostPower = defenderLostPower;
	}
	
	public long getAttackerSystemIcon() {
		return attackerSystemIcon;
	}

	public void setAttackerSystemIcon(long attackerSystemIcon) {
		this.attackerSystemIcon = attackerSystemIcon;
	}

	public long getAttackerCustomIcon() {
		return attackerCustomIcon;
	}

	public void setAttackerCustomIcon(long attackerCustomIcon) {
		this.attackerCustomIcon = attackerCustomIcon;
	}

	public long getDefenderSystemIcon() {
		return defenderSystemIcon;
	}

	public void setDefenderSystemIcon(long defenderSystemIcon) {
		this.defenderSystemIcon = defenderSystemIcon;
	}

	public long getDefenderCustomIcon() {
		return defenderCustomIcon;
	}

	public void setDefenderCustomIcon(long defenderCustomIcon) {
		this.defenderCustomIcon = defenderCustomIcon;
	}

	public int getAttackerOldPower() {
		return attackerOldPower;
	}

	public void setAttackerOldPower(int attackerOldPower) {
		this.attackerOldPower = attackerOldPower;
	}
	
	public int getAttkIconBox() {
		return attkIconBox;
	}

	public void setAttkIconBox(int attkIconBox) {
		this.attkIconBox = attkIconBox;
	}

	public int getDefIconBox() {
		return defIconBox;
	}

	public void setDefIconBox(int defIconBox) {
		this.defIconBox = defIconBox;
	}
	
	public int getAttackerDie() {
		return attackerDie;
	}

	public void setAttackerDie(int attackerDie) {
		this.attackerDie = attackerDie;
	}
	
	public int getWinCount() {
		return winCount;
	}

	public void setWinCount(int winCount) {
		this.winCount = winCount;
	}
	
	public String getMailData() {
        return mailData;
    }

    public void setMailData(String mailData) {
        this.mailData = mailData;
    }

    public void setData(MailBasic mail) {
        this.mailData = JSON.toJSONString(mail);
    }
    
    public long getAttackAllianceId() {
		return attackAllianceId;
	}

	public void setAttackAllianceId(long attackAllianceId) {
		this.attackAllianceId = attackAllianceId;
	}

	public long getDefendAllianceId() {
		return defendAllianceId;
	}

	public void setDefendAllianceId(long defendAllianceId) {
		this.defendAllianceId = defendAllianceId;
	}
    
    public MailBasic fromData() {
        return JSON.parseObject(this.mailData, PVP_MAIL_TYPE);
    }
}
