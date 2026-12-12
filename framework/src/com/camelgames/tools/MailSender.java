package com.camelgames.tools;

import java.util.HashMap;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.activation.DataHandler;
import javax.mail.BodyPart;
import javax.mail.Message;
import javax.mail.Multipart;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.mail.util.ByteArrayDataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * simple email sender
 * 
 * @author elvis.yi
 * 
 * @throws Exception
 */
public class MailSender {

    private String from;

    private String smtpHost;

    private int port;

    private String user;

    private String password;

    private int processorNumber = 1;

    /** Email format */
    private String type = "text/html";

    /** Transport protocol */
    private String protocol = "smtps";

    private boolean tls = true;

    static private MailSender instance = null;

    Logger log = LoggerFactory.getLogger("com.camelgames.tools.MailSender");

    ExecutorService taskService;

    Properties prop;

    public String getFrom() {
        return from;
    }

    public int getProcessorNumber() {
        return processorNumber;
    }

    public void setProcessorNumber(int processorNumber) {
        this.processorNumber = processorNumber;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public static MailSender getInstance() {
        return instance;
    }

    public void init() {
        instance = this;
        taskService = Executors.newFixedThreadPool(processorNumber);
        log.info("Email sender is created.");
    }

    public String getSmtpHost() {
        return smtpHost;
    }

    public void setSmtpHost(String smtpHost) {
        this.smtpHost = smtpHost;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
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

    public void sendMimeMessage(String[] to, String[] cc, MimeMessage message) {
        log.info("add MimeMessage mail, to={}", to);
        MimeMessageMailTask task = new MimeMessageMailTask(to, cc, message);
        taskService.submit(task);
    }

    public void sendMimeMessage(HashMap<String, String> mailParams, String[] to, String[] cc, MimeMessage message) {
        log.info("add MimeMessage mail, to={}", to);
        MimeMessageMailTask task = new MimeMessageMailTask(mailParams, to, cc, message);
        taskService.submit(task);
    }

    public void send(String[] to, String[] cc, String title, String text) {
        log.info("add Simple mail, to={}", to);
        SimpleMailTask task = new SimpleMailTask(null, to, cc, title, text);

        taskService.submit(task);
    }

    public void send(HashMap<String, String> mailParams, String[] to, String[] cc, String title, String text) {
        log.info("add Simple mail, to={}", to);
        SimpleMailTask task = new SimpleMailTask(mailParams, to, cc, title, text);

        taskService.submit(task);
    }

    class MimeMessageMailTask implements Runnable {
        String[] to;

        String[] cc;

        MimeMessage message;

        HashMap<String, String> mailParams;

        public MimeMessageMailTask(HashMap<String, String> mailParams, String[] to, String[] cc, MimeMessage message) {
            this.to = to;
            this.cc = cc;
            this.message = message;
            this.mailParams = mailParams;
        }

        public MimeMessageMailTask(String[] to, String[] cc, MimeMessage message) {
            this.to = to;
            this.cc = cc;
            this.message = message;
            this.mailParams = null;
        }

        @Override
        public void run() {
            try {
                String from = mailParams != null && mailParams.containsKey("mail.from") ? mailParams.get("mail.from") : MailSender.this.from;
                String smtpHost = mailParams != null && mailParams.containsKey("mail.host") ? mailParams.get("mail.host") : MailSender.this.smtpHost;
                String user = mailParams != null && mailParams.containsKey("mail.user") ? mailParams.get("mail.user") : MailSender.this.user;
                String password = mailParams != null && mailParams.containsKey("mail.password") ? mailParams.get("mail.password") : MailSender.this.password;
                String protocol = mailParams != null && mailParams.containsKey("mail.protocol") ? mailParams.get("mail.protocol") : MailSender.this.protocol;
                int port = mailParams != null && mailParams.containsKey("mail.port") ? Integer.parseInt(mailParams.get("mail.port")) : MailSender.this.port;

                message.setFrom(new InternetAddress(from));

                log.info("sending MimeMessage mail, to={}", to);
                Session session = Session.getInstance(getProp(mailParams));
                Transport trans = session.getTransport(protocol);
                trans.connect(smtpHost, port, user, password);
                trans.sendMessage(message, message.getAllRecipients());
                trans.close();
                log.info("sent MimeMessage mail, to={}", to);
            } catch (Exception ex) {
                log.error("sending mail failed, error", ex);
            }
        }

    }

    class SimpleMailTask implements Runnable {

        String[] to;

        String[] cc;

        String title;

        String text;

        HashMap<String, String> mailParams;

        public SimpleMailTask(HashMap<String, String> mailParams, String[] to, String[] cc, String title, String text) {
            this.to = to;
            this.cc = cc;
            this.title = title;
            this.text = text;
            this.mailParams = mailParams;
        }

        public SimpleMailTask(String[] to, String[] cc, String title, String text) {
            this.to = to;
            this.cc = cc;
            this.title = title;
            this.text = text;
            this.mailParams = null;
        }

        @Override
        public void run() {
            try {
                log.info("sending Simple mail, to={}", to);
                Session session = Session.getInstance(getProp(mailParams));
                // Define message
                MimeMessage message = new MimeMessage(session);
                message.addHeaderLine("charset=UTF-8");

                String from = mailParams != null && mailParams.containsKey("mail.from") ? mailParams.get("mail.from") : MailSender.this.from;
                String smtpHost = mailParams != null && mailParams.containsKey("mail.host") ? mailParams.get("mail.host") : MailSender.this.smtpHost;
                String user = mailParams != null && mailParams.containsKey("mail.user") ? mailParams.get("mail.user") : MailSender.this.user;
                String password = mailParams != null && mailParams.containsKey("mail.password") ? mailParams.get("mail.password") : MailSender.this.password;
                String protocol = mailParams != null && mailParams.containsKey("mail.protocol") ? mailParams.get("mail.protocol") : MailSender.this.protocol;
                int port = mailParams != null && mailParams.containsKey("mail.port") ? Integer.parseInt(mailParams.get("mail.port")) : MailSender.this.port;

                int index = (int) (Math.random() * user.split(",").length);
                message.setFrom(new InternetAddress(from.split(",")[index]));

                for (String t : to) {
                    if (t.trim().length() > 0) {
                        message.addRecipient(Message.RecipientType.TO, new InternetAddress(t));
                    }
                }

                if (cc != null) {
                    for (String t : cc) {
                        message.addRecipient(Message.RecipientType.CC, new InternetAddress(t));
                    }
                }
                message.setSubject(title);
                BodyPart contentBodyPart = new MimeBodyPart();
                contentBodyPart.setDataHandler(new DataHandler(new ByteArrayDataSource(text, getType())));

                Multipart multipart = new MimeMultipart();
                multipart.addBodyPart(contentBodyPart);
                message.setContent(multipart);

                Transport trans = session.getTransport(protocol);
                trans.connect(smtpHost, port, user.split(",")[index], password);
                trans.sendMessage(message, message.getAllRecipients());
                trans.close();
                log.info("sent Simple mail, to={}", to);

            } catch (Exception ex) {
                ex.printStackTrace();
                log.error("sending mail failed, error", ex);
            }
        }
    }

    static public void main(String[] argv) {
        MailSender mail = new MailSender();
        mail.init();
        mail.setFrom("\"Little Empire Support\" <noreply5@camel4u.info>");
        mail.setUser("noreply5@camel4u.info");
        mail.setPassword("19820317");
        mail.setTls(true);
        mail.setPort(465);
        mail.setSmtpHost("smtp.bizmail.yahoo.com");
        mail.send(new String[] { "1767567055@qq.com" }, null, "Little Empire Password", " 密码为：123456 请妥善保管，如有问题请联系：support@camel4u.com");

    }

    public boolean isTls() {
        return tls;
    }

    public void setTls(boolean tls) {
        this.tls = tls;
    }

    /**
     * @return the type
     */
    public String getType() {
        return type;
    }

    /**
     * @param type
     *            the type to set
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * @return the protocol
     */
    public String getProtocol() {
        return protocol;
    }

    /**
     * @param protocol
     *            the protocol to set
     */
    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    /**
     * @return the prop
     */
    public Properties getProp() {
        if (prop == null) {
            prop = new Properties();
            prop.put("mail.smtps.auth", "true");
            prop.put("mail.smtps.starttls.enable", tls ? "true" : "false");
            prop.put("mail.smtps.ssl.enable", "true");
            prop.put("mail.smtps.ssl.trust", "*");
            prop.put("mail.smtps.connectiontimeout", 3000);
            prop.put("mail.smtps.timeout", 3000);
        }
        return prop;
    }

    public Properties getProp(HashMap<String, String> params) {
        if (params == null) {
            MailSender.this.getProp();
        } else {
            boolean tls = params.containsKey("mail.tls") ? Boolean.parseBoolean(params.get("mail.tls")) : false;
            prop = new Properties();
            prop.put("mail.smtps.auth", "true");
            prop.put("mail.smtps.starttls.enable", tls ? "true" : "false");
            prop.put("mail.smtps.ssl.enable", "true");
            prop.put("mail.smtps.ssl.trust", "*");
            prop.put("mail.smtps.connectiontimeout", 3000);
            prop.put("mail.smtps.timeout", 3000);
        }
        return prop;
    }

    /**
     * @param prop
     *            the prop to set
     */
    public void setProp(Properties prop) {
        this.prop = prop;
    }

}
