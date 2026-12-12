package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAnno extends MessageBase {

    /**
     * 更新公告
     */
    @MessageField(name = "anno_v")
    public String version;

    @MessageField(name = "anno_u")
    public String url;

    /**
     * 活动公告
     */
    @MessageField(name = "anno_bt")
    public long beginTime;

    @MessageField(name = "anno_et")
    public long endTime;
    
    @MessageField(name = "anno_act_id")
    public String activityId;
    
    /**
     * 系统公告的banner和content的url
     */
    @MessageField(name = "ph_b")
    public String photoBanner;
    
    @MessageField(name = "ph_c")
    public String photoContent;
}
