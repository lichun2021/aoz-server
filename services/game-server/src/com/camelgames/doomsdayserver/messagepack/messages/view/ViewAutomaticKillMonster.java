package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewAutomaticKillMonster extends MessageBase{

    @MessageField(name = "user_id")
    public Long userId;

    @MessageField(name = "min_l")
    public Integer minLevel;

    @MessageField(name = "max_l")
    public Integer maxlevel;

    @MessageField(name = "max_q")
    public Integer maxQueue;

    @MessageField(name = "s_1")
    public List<Integer> soliders1 = Lists.newArrayList();
    
    @MessageField(name = "s_2")
    public List<Integer> soliders2 = Lists.newArrayList();
    
    @MessageField(name = "s_3")
    public List<Integer> soliders3 = Lists.newArrayList();
    
    @MessageField(name = "s_4")
    public List<Integer> soliders4 = Lists.newArrayList();
    
    @MessageField(name = "s_5")
    public List<Integer> soliders5 = Lists.newArrayList();

    @MessageField(name = "f_ids")
    public List<Long> fighterIds = Lists.newArrayList();
    
    @MessageField(name = "items")
    public List<Integer> items = Lists.newArrayList();
    
    @MessageField(name = "as")
    public Integer autoState ;
    
    @MessageField(name = "t_l", comments = "打怪行程时间限制，单位是分钟，如果0表示没有限制")
    public Integer timeLimit;
}

