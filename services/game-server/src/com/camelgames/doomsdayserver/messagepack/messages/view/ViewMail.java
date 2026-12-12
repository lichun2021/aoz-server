package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewMail extends MessageBase implements ArrayView {

    /**
     * 邮件ID
     */
    @MessageField(name = "vm_id")
    public long id;

    @MessageField(name = "vm_uid")
    public long userId;

    /**
     * 邮件类型
     */
    @MessageField(name = "vm_ty")
    public int type;

    /**
     * 邮件发送时间
     */
    @MessageField(name = "vm_st")
    public long sendTime;

    /**
     * 保留字段
     */
    @MessageField(name = "vm_at")
    public String attach;

    /**
     * 邮件奖励
     */
    @MessageField(name = "vm_r")
    public List<Reward> reward;

    /**
     * 邮件状态: 1. 未领取， 2. 已领取
     */
    @MessageField(name = "vm_s")
    public boolean canReward;

    /**
     * 邮件标题
     */
    @MessageField(name = "vm_ti")
    public String title;// 原始标题

    /**
     * 邮件内容
     */
    @MessageField(name = "vm_c")
    public String content;// 原始内容

    @MessageField(name = "vm_c2")
    public String content2;// 翻译内容

    /**
     * 发件人详细信息
     */
    @MessageField(name = "vm_su")
    public ViewUserSimple sender;

    /**
     * 邮件的数据，具体格式根据 MailType 指定
     */
    @MessageField(name = "vm_ed")
    public MessageBase extData;

    @Override
    public Object getUniqueKey() {
        return id;
    }

    /**
     * 邮件的数据，具体格式根据 MailType 指定
     */
    @MessageField(name = "vm_lan")
    public int language;

    @MessageField(name = "f")
    public Integer festival;
    
    /**
     * 邮件状态: 0:未收藏 >0 收藏
     */
    @MessageField(name = "collect")
    public int collect;

}
