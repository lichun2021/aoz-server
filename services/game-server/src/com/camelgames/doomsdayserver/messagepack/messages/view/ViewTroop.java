package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

import java.util.List;

public class ViewTroop extends MessageBase implements ArrayView {

    @MessageField(name = "id")
    public long id;

    @MessageField(name = "fusr")
    public ViewUserSimple fromUser;

    @MessageField(name = "tusr")
    public ViewUserSimple toUser;

    @MessageField(name = "from_x")
    public int fromX;
    @MessageField(name = "from_y")
    public int fromY;

    @MessageField(name = "to_x")
    public int toX;
    @MessageField(name = "to_y")
    public int toY;
    @MessageField(name = "from")
    public Long from;
    @MessageField(name = "to")
    public Long to;

    @MessageField(name = "mt")
    public Integer marchType;

    @MessageField(name = "sta")
    public Integer status;

    @MessageField(name = "wdr")
    public Boolean withdraw;

    @MessageField(name = "res")
    public List<Integer> resource;

    @MessageField(name = "tleft")
    public Integer timeleft;
    @MessageField(name = "t_t")
    public Integer totalTime;

    @MessageField(name = "slds")
    public List<Integer> soldiers;
    @MessageField(name = "f_id")
    public Long fighterId;
    @MessageField(name = "power")
    public Long power;
    @MessageField(name = "l_id")
    public Long leaderTroopId;

    @MessageField(name = "tn_gid")
    public int targetNodeGid;

    @MessageField(name = "p_n")
    public List<Integer> pathNodes;

    @MessageField(name = "n_s") //nodeSize = 100 * fromNode.width + toNode.width
    public Integer nodeSize;

    @MessageField(name = "c")
    public Integer count; //遗迹行军的次数,只有在表示遗迹行军的时候这个字段才传

    @MessageField(name = "bl")
    public Integer blackLand; //是否忽略副城的黑土，bl=0或者不传表示忽略，bl=1表示需要考虑减速
    
    @MessageField(name = "akmi")
    public Integer automaticKillMonsterIndex; //自动打怪的队列id
    
    @MessageField(name = "scn", comments = "场景 1:蛮荒，2:远征 其他暂无")
    public Integer scene;
    @Override
    public Object getUniqueKey() {
        return id;
    }

}
