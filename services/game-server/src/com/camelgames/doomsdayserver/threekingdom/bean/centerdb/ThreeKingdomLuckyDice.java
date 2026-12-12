package com.camelgames.doomsdayserver.threekingdom.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKLuckyDice;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "tk_lucky_dice")
public class ThreeKingdomLuckyDice extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "three_kingdom_lucky_dice";

    private long id;
    private long warId;
	private long warRealmId;
    private int nodeId;
    private long defAlliId; // 防守方alliId
	private long atkAlliId; // 进攻方alliId
    private int diceGid;//骰子gid
    private long dropUserId;//哪个玩家触发掉落的
    private long dropTime;//掉落时间
    private long openUserId;//打开箱子的玩家
    private int selectBuffGid;//玩家选择的buffgid
    private int refreshCount;//刷新buff次数
	private List<Integer> buffGids = Lists.newArrayList();//箱子开出的buff 对应配置gid

	private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.warRealmId = rs.getLong("war_realm_id");
        this.nodeId = rs.getInt("node_id");
        this.defAlliId = rs.getLong("def_alli_id");
        this.atkAlliId = rs.getLong("atk_alli_id");
        this.diceGid = rs.getInt("dice_gid");
        this.dropUserId = rs.getLong("drop_userid");
        this.dropTime = rs.getLong("drop_time");
        this.openUserId = rs.getLong("open_userid");
        this.selectBuffGid = rs.getInt("select_buff_gid");
        this.refreshCount = rs.getInt("refresh_count");
        this.buffGids = GameUtility.convertStringToList(rs.getString("buff_gid"), Integer.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "war_realm_id", "node_id","def_alli_id",
                "atk_alli_id", "dice_gid", "drop_userid", "drop_time", "open_userid","select_buff_gid","refresh_count",
                "buff_gid"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.warRealmId, this.nodeId, this.defAlliId, this.atkAlliId, this.diceGid, this.dropUserId,this.dropTime,this.openUserId,this.selectBuffGid,this.refreshCount,GameUtility.convertListToString(this.buffGids) };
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
        return new String[] { "war_realm_id" };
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
        return new long[] { warRealmId };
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
        return id;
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

	public long getWarId() {
		return warId;
	}

	public void setWarId(long warId) {
		this.warId = warId;
	}

	public long getWarRealmId() {
		return warRealmId;
	}

	public void setWarRealmId(long warRealmId) {
		this.warRealmId = warRealmId;
	}

	public int getNodeId() {
		return nodeId;
	}

	public void setNodeId(int nodeId) {
		this.nodeId = nodeId;
	}

	public int getDiceGid() {
		return diceGid;
	}

	public void setDiceGid(int diceGid) {
		this.diceGid = diceGid;
	}

	public long getDropUserId() {
		return dropUserId;
	}

	public void setDropUserId(long dropUserId) {
		this.dropUserId = dropUserId;
	}

	public long getDropTime() {
		return dropTime;
	}

	public void setDropTime(long dropTime) {
		this.dropTime = dropTime;
	}

	public long getOpenUserId() {
		return openUserId;
	}

	public void setOpenUserId(long openUserId) {
		this.openUserId = openUserId;
	}

	public List<Integer> getBuffGids() {
		return buffGids;
	}

	public void setBuffGids(List<Integer> buffGids) {
		this.buffGids = buffGids;
	}
    
	public long getDefAlliId() {
		return defAlliId;
	}

	public void setDefAlliId(long defAlliId) {
		this.defAlliId = defAlliId;
	}

	public long getAtkAlliId() {
		return atkAlliId;
	}

	public void setAtkAlliId(long atkAlliId) {
		this.atkAlliId = atkAlliId;
	}
	
	public int getSelectBuffGid() {
		return selectBuffGid;
	}

	public void setSelectBuffGid(int selectBuffGid) {
		this.selectBuffGid = selectBuffGid;
	}
	
	public int getRefreshCount() {
		return refreshCount;
	}

	public void setRefreshCount(int refreshCount) {
		this.refreshCount = refreshCount;
	}

	
	public ViewTKLuckyDice toView() {
		ViewTKLuckyDice view = new ViewTKLuckyDice();
		view.nodeId = this.nodeId;
		view.diceGid = this.diceGid;
		view.dropUserId = this.dropUserId;
		view.dropTime = this.dropTime;
		view.openUserId = this.openUserId;
		view.buffGids = this.buffGids;
		view.selectBuffGid = this.selectBuffGid;
		view.refreshCount = this.refreshCount;
		
		return view;
	}
}
