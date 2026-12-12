package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewExpeditionWarPrepareRank extends MessageBase {

    @MessageField(name="id")
    public Long userId;

    @MessageField(name = "n")
    public String name;

    @MessageField(name = "cri")
    public Integer commonRankIndex;

    @MessageField(name = "crs")
    public Long commnRankScore;

    @MessageField(name = "th")
    public Long thumbs;

    @MessageField(name = "st")
    public Boolean thumbStatus;
}
