package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class MailExtConf extends MessageBase {

    @MessageField(name = "icon")
    public MailPicture icon;
    @MessageField(name = "banner")
    public MailPicture banner;

    public static class MailPicture extends MessageBase {
        private String name;
        private int size;
        private int x;
        private int y;

        @MessageField(name = "n")
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        @MessageField(name = "size")
        public int getSize() {
            return size;
        }

        public void setSize(int size) {
            this.size = size;
        }

        @MessageField(name = "x")
        public int getX() {
            return x;
        }

        public void setX(int x) {
            this.x = x;
        }

        @MessageField(name = "y")
        public int getY() {
            return y;
        }

        public void setY(int y) {
            this.y = y;
        }

        public void setPosition(String position) {
            String[] pos = position.split(",");
            this.x = Integer.parseInt(pos[0]);
            this.y = Integer.parseInt(pos[1]);
        }
    }
}
