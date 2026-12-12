package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCPowerAssess {
    
    @MessageAction(action = RPCAction.powerAssess)
    public static class Request extends RequestMessage {
        
        @MessageField(name = "ap")
        public int assessedPower;
        
        @MessageField(name = "p")
        public List<String> partPower; //part,power,part,power...
        
        @MessageField(name = "b") 
        public List<Integer> buildingPower; // gid,level,power,gid,level,power...
        
        @MessageField(name = "e")
        public List<Integer> equipPower; // type,level,power,type,level,power...
        
        @MessageField(name = "t")
        public List<Integer> titanPower; // type,level,power,type,level,power...
        
        @MessageField(name = "z")
        public List<Integer> zombiePower; // type,level,power,type,level,power...
        
        @MessageField(name = "h")
        public List<Integer> heroPower;  // type,level,power,type,level,power...

        @MessageField(name = "f")
        public List<Integer> fighterPower; // type,level,power,type,level,power...
    }
}
