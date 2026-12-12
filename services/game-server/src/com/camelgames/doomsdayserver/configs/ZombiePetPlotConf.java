package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ZombiePetPlotConf extends MessageBase {
	 	int gid;
	    String intimacyStory;
	    String level;
	    int type;
		String question;

	    public void init(Row row) {
	        gid = row.getInt("gid");
	        intimacyStory = row.getString("intimacyStory");
	        level = row.getString("level");
	        type = row.getInt("type");
	        question = row.getString("question");
	    }
	    
	    @MessageField(name = "gid")
	    public int getGid() {
	        return gid;
	    }
	    
	    @MessageField(name = "i_s")
	    public String getIntimacyStory() {
	        return intimacyStory;
	    }
	    
	    @MessageField(name = "level")
	    public String getLevel() {
	        return level;
	    }
	    
	    @MessageField(name = "type")
	    public int getType() {
			return type;
		}

	    @MessageField(name = "que")
		public String getQuestion() {
			return question;
		}
}
