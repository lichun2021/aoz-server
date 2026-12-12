package com.camelgames.doomsdayserver.configs;

public class RoyalWarKillConf {
    private int level;
    private int type;//1是士兵，2是怪物
	private float points1; // 第一阶段积分积分
	private float points2; // 第二阶段积分积分
    private float points3; // 第三阶段积分积分
    
    public void init(Row row) {
        this.level = ConfUtil.getDataLevel(row.getCellByName("lv").getInt());
        this.type = row.getCellByName("type").getInt();
        this.points1 = row.getCellByName("points1").getFloat();
        this.points2 = row.getCellByName("points2").getFloat();
        this.points3 = row.getCellByName("points3").getFloat();
    }

    public int getLevel() {
        return level;
    }
    
    public float getPoints1() {
		return points1;
	}

	public float getPoints2() {
		return points2;
	}

	public float getPoints3() {
		return points3;
	}

	public int getType() {
		return type;
	}

}
