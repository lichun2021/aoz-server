package com.camelgames.doomsdayserver.survivalwar.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWAirdrop;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "survival_war_airdrop")
public class SurvivalWarAirdrop extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "survival_war_airdrop";

    private long id;
    private long warId;
    private int battleStatus;
	private long userId;
    private int stage;
	private int gid;
    private int level;
    private int originPrice;
	private int discount;
    private int price;
    private int idx;//一个阶段中的第几次空投
    private int status;//0 未领取 1 已领取
    private List<Integer> effect = new ArrayList<>();
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.battleStatus = rs.getInt("battle_status");
        this.userId = rs.getLong("user_id");
        this.stage = rs.getInt("stage");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.originPrice = rs.getInt("origin_price");
        this.discount = rs.getInt("discount");
        this.price = rs.getInt("price");
        this.idx = rs.getInt("idx");
        this.status = rs.getInt("status");
        this.effect = GameUtility.convertStringToList(rs.getString("effect"), Integer.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "battle_status","user_id", "stage", "gid", "level", "origin_price" ,"discount" ,"price", "idx" , "status","effect"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, warId, battleStatus, userId, stage, gid, level, originPrice, discount, price, idx, status,GameUtility.convertListToString(this.effect)};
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
        return new String[] { "user_id" };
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
        return new long[] { userId };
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
    
    public int getBattleStatus() {
		return battleStatus;
	}

	public void setBattleField(int battleStatus) {
		this.battleStatus = battleStatus;
	}

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }
    
    public int getStage() {
		return stage;
	}

	public void setStage(int stage) {
		this.stage = stage;
	}

	public int getGid() {
		return gid;
	}

	public void setGid(int gid) {
		this.gid = gid;
	}

	public int getLevel() {
		return level;
	}

	public void setLevel(int level) {
		this.level = level;
	}

	public int getDiscount() {
		return discount;
	}

	public void setDiscount(int discount) {
		this.discount = discount;
	}

	public int getIdx() {
		return idx;
	}

	public void setIdx(int idx) {
		this.idx = idx;
	}

	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
	}
	
	public int getOriginPrice() {
		return originPrice;
	}

	public void setOriginPrice(int originPrice) {
		this.originPrice = originPrice;
	}

	public int getPrice() {
		return price;
	}

	public void setPrice(int price) {
		this.price = price;
	}

	public List<Integer> getEffect() {
		return effect;
	}

	public void setEffect(List<Integer> effect) {
		this.effect = effect;
	}

	
	public ViewSWAirdrop toView() {
		ViewSWAirdrop view = new ViewSWAirdrop();
		view.id = this.id;
		view.gid = this.gid;
		view.level = this.level;
		view.idx = this.idx;
		view.originPrice = this.originPrice;
		view.discount = this.discount;
		view.price = this.price;
		view.status = this.status;
		view.effect = this.effect;
		return view;
	}

}
