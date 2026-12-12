package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewBattlePassTask extends MessageBase {
    /**
     * 任务ID
     */
    @MessageField(name = "id")
    public int id;

    /**
     * 任务类型gid
     */
    @MessageField(name = "gid")
    public int gid;

    /**
     * 图标
     */
    @MessageField(name = "i")
    public String icon;

    /**
     * 任务完成进度
     */
    @MessageField(name = "pr")
    public int progress;

    /**
     * 任务的目标
     */
    @MessageField(name = "target")
    public int target;

    /**
     * 任务类型 0标识每日任务，1表示赛季任务
     */
    @MessageField(name = "type")
    public int type;

    /**
     * 任务是否完成
     */
    @MessageField(name = "f")
    public boolean finish;
    /**
     * 积分
     */
    @MessageField(name = "s")
    public int score;
}
