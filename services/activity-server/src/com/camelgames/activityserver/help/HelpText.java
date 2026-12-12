package com.camelgames.activityserver.help;

import java.util.List;

public class HelpText {
    public enum HelpTextType {

        Title(0), subject(1), Text(2);

        private final int id;

        private HelpTextType(int id) {
            this.id = id;
        }

       
        public int id() {
            return this.id;
        }
    }
    
    private int id;
    private String text;
    private HelpTextType type;
    private List<HelpText> subHelp;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
   public HelpTextType getType() {
        return type;
    }

    public void setType(HelpTextType type) {
        this.type = type;
    }

    public List<HelpText> getSubHelp() {
        return subHelp;
    }

    public void setSubHelp(List<HelpText> subHelp) {
        this.subHelp = subHelp;
    }

    
  
}
