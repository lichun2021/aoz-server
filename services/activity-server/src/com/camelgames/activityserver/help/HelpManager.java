package com.camelgames.activityserver.help;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.activityserver.help.HelpText.HelpTextType;

public class HelpManager {
   private final String path_split = ",";
    public List<HelpText> list = new ArrayList<HelpText>();
    public Map<String, HelpText> map = new HashMap<String, HelpText>();

    public void loadAllHelp() {

    }

    public List<HelpText>  getSubHelpList(String path) { 
     HelpText text = map.get(path);
     if(text.getType() == HelpTextType.Text){
         path = path.substring(0,path.lastIndexOf(path_split));
         return map.get(path).getSubHelp();
     }else{
         return text.getSubHelp();
       }
           
    }
}
