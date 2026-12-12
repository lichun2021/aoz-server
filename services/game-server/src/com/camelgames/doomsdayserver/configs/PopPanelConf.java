package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPopPanelActivity;

public class PopPanelConf {

    private long id;
    private String res;
    private int num;
    private long jump;
    private int level;
    private int type;
    private int is;
    private long gid;
    private String title;
    private String desc;

    public PopPanelConf(Row row) {
        id = row.getCellByName("id").getLong();
        res = row.getCellByName("res").getString();
        num = row.getCellByName("num").getInt();
        jump = row.getCellByName("jump").getInt();
        level = row.getCellByName("level").getInt();
        type = row.getCellByName("type").getInt();
        is = row.getCellByName("is").getInt();
        gid = row.getCellByName("gid").getLong();
        title = "";
        desc = "";
    }
    
    @Override
    public String toString() {
        return id + "," + res + "," + num+ "," + jump+ "," + type + "," + level+ "," + is+ "," + gid + "," + title + "," + desc;
    }
    
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getRes() {
        return res;
    }

    public void setRes(String res) {
        this.res = res;
    }

    public int getNum() {
        return num;
    }

    public void setNum(int num) {
        this.num = num;
    }

    public long getJump() {
        return jump;
    }

    public void setJump(long jump) {
        this.jump = jump;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getIs() {
        return is;
    }

    public void setIs(int is) {
        this.is = is;
    }

    public long getGid() {
        return gid;
    }

    public void setGid(long gid) {
        this.gid = gid;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public ViewPopPanelActivity toView(UserInfo user, PopPanelActivityConf actConf) {
        ViewPopPanelActivity view = new ViewPopPanelActivity();
        view.gid = gid;
        view.is  =is;
        view.jump = jump;
        view.res = res;
        view.type = type;
        // 标题   内容
        view.title = actConf.getBase().getContent(user.getLanguage());
        view.desc = actConf.getBase().getExtraText1(user.getLanguage());
        return view;
    }
}
