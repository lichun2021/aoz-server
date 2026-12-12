package com.camelgames.doomsdayserver.valleywar.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewValleyWarField extends MessageBase {
    
    @MessageField(name = "s_f")
    public ViewValleyWarAlliMsg selfMsg = new ViewValleyWarAlliMsg();
    
    @MessageField(name = "f")
    public ViewValleyWarAlliMsg msg = new ViewValleyWarAlliMsg();
    
    @MessageField(name = "s_t")
    public Long startTime;

    @MessageField(name = "e_t")
    public Long endTime;

    @MessageField(name = "c_a")
    public int canAttack; // 0:未驻防 1:驻防但没兵了 2:可以打
    
    @MessageField(name = "v_w_s")
    public Integer valleyWarStatus;
    
    @MessageField(name = "s_w")
    public Boolean selfWin;

    
}
