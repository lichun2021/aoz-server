package com.camelgames.slg.gmtools.impl;

import java.util.HashMap;
import java.util.Map;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.service.CatGameService;
@RPCAnnotation

public class CatGameHandler {
    @RPCMethodAnnotation(name = "save_user_data", params = "name;email;choice1;choice2;choice3;choice_dead;kill_id", auth = false)
    public void addCatGame(String name, String email, int choice1, int choice2, int choice3, int choice_dead, int kill_id) throws Exception {
        CatGameService.instance.addCatGame(name, email, choice1, choice2, choice3, choice_dead, kill_id);
    }

    @RPCMethodAnnotation(name = "get_unFinished", params = "", auth = false)
    public Map getUnfinishedCatGame() throws Exception {
        Map result = new HashMap();
        result.put("data", CatGameService.instance.getFirstUnfinished());
        return result;
    }
    
    @RPCMethodAnnotation(name = "check_name", params = "name", auth = false)
    public Map checkName(String name) throws Exception {
         Map map =CatGameService.instance.getCatGameByName(name);
         Map result = new HashMap();
         result.put("data", map == null);
         return result;
        
    }
    
    @RPCMethodAnnotation(name = "get_finished", params = "id", auth = false)
    public Map getFinished(int id) throws Exception {
        return CatGameService.instance.getCatGame(id);
    }
    
//    @RPCMethodAnnotation(name = "get_finished_message", params = "id;type", auth = false)
//    public String getFinished(int id,int type) throws Exception {
//        if(type == 0){
//            return CatGameService.instance.getDeadString(id);
//        }else{
//            return CatGameService.instance.getKillString(id);
//        }
//       
//    }
}
