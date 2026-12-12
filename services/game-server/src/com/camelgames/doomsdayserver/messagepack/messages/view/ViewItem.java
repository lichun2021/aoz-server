package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewItem extends MessageBase implements ArrayView {

    @MessageField(name = "id")
    public Long id;
    @MessageField(name = "gid")
    public Integer gid;
    @MessageField(name = "level")
    public Integer level;
    @MessageField(name = "count")
    public Integer count;
    @MessageField(name = "type")
    public int type;
    @MessageField(name = "aid")
    public Long activityId;
    @MessageField(name = "et")
    public Integer endTime; // 客户端根据服务器时间和结束时间做判断,不为nil并且大于等于当前服务器时间时就展示倒计时,这样就不用做活动结束后主动的同步这个时间的操作
    @Override
    public Object getUniqueKey() {
        return id;
    }

}
