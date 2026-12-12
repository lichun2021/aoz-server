package com.camelgames.doomsdayserver.grouppurchasing.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewGroupPurchasingServerScoreInfo extends MessageBase {
    @MessageField(name = "id")
    public Integer id;
    @MessageField(name = "crs")
    public Long commnRankScore; // 通用排行榜积分
    @MessageField(name = "cri")
    public Integer commonRankIndex; // 通用排行榜排名
}
