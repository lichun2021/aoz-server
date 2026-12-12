package com.camelgames.slg.gmtools.alert;

import java.io.UnsupportedEncodingException;
import java.util.Hashtable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.todaynic.client.mobile.SMS;

public class SmsAlert {
    String channelType;
    String gateway;
    String port;
    String user;
    String password;

    Logger logger;

    ExecutorService taskService = Executors.newSingleThreadScheduledExecutor();

    class SendTask implements Runnable {
        String phoneNumber;
        String message;

        public SendTask(String phoneNumber, String message) {
            this.phoneNumber = phoneNumber;
            this.message = message;
        }

        @Override
        public void run() {
            if (message == null) {
                return;
            }
            if (message.length() > 70) {
                message = message.substring(0, 70);
            }
            if (!StringUtils.isEmpty(phoneNumber)) {
                Hashtable configTable = new Hashtable();
                configTable.put("VCPSERVER", gateway);
                configTable.put("VCPSVPORT", port);
                configTable.put("VCPUSERID", user);
                configTable.put("VCPPASSWD", password);
                SMS smssender = new SMS(configTable);
                try {
                    for (String number : phoneNumber.split(",")) {
                        smssender.sendSMS(number, message, "0", channelType);
                        System.out.println(smssender.getSendXml());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    getLogger().error("alert error", e);
                }
                getLogger().info("sms alert done, receive {}, code{}", smssender.getRecieveXml(), smssender.getCode());
            }
        }
    }

    private Logger getLogger() {
        return LoggerFactory.getLogger("com.camelgame.alarm");
    }

    public void alert(String phoneNumber, String message) {
        taskService.submit(new SendTask(phoneNumber, message));
    }

    public String getChannelType() {
        return channelType;
    }

    public void setChannelType(String channelType) {
        this.channelType = channelType;
    }

    public String getGateway() {
        return gateway;
    }

    public void setGateway(String gateway) {
        this.gateway = gateway;
    }

    public String getPort() {
        return port;
    }

    public void setPort(String port) {
        this.port = port;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public static void main(String[] argv) {
        try {
            System.out.println(new String("测试".getBytes("GBK"), "GBK"));
        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        /*
         * SmsAlert alert = new SmsAlert(); alert.channelType = "2";
         * alert.gateway = "sms.todaynic.com"; alert.password = "nty2mz";
         * alert.port = "20002"; alert.phoneNumbers = "13681313285"; alert.user
         * = "ms33611"; try { alert.alert(new
         * String("测试".getBytes("GBK"),"utf-8")); } catch
         * (UnsupportedEncodingException e) { // TODO Auto-generated catch block
         * e.printStackTrace(); }
         */
    }
}
