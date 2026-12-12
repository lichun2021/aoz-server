package commontools;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.NameValuePair;
import org.apache.http.ParseException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;

import com.camelgames.slg.gmtools.MailSender;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.sohu.sendcloud.Message;
import com.sohu.sendcloud.SendCloud;

public class UcloudMailSender {
    private String from;

    private String user;

    private String password;

    static private UcloudMailSender instance = null;

    public UcloudMailSender() {

    }

    public static UcloudMailSender getInstance() {
        return instance;
    }

    public void init() {
        instance = this;

    }

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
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
    /**
     * 不带抄送
     * */
    public void send(String address, String subject, String content) {
        try {
            Message message = new Message(user, from);
            message.setSubject(subject);
            message.setBody(content);
            List<String> addressList = new ArrayList<String>();
            addressList.add(address);
            message.addRecipients(addressList);

            SendCloud sendCloud = new SendCloud(user, password);
            sendCloud.setMessage(message);
            sendCloud.send();
            LoggerService.debug("sent mail . to:" + address + " content:" + content.substring(0,100));
        } catch (Exception e) {
            e.printStackTrace();
            LoggerService.logError("sent mail error. user:" + user + " password:" + password + " to:" + address + " content:" + content.substring(0,100), e);
        }
    }
    /**
     * 带抄送
     * */
    public void send(List<String> recipients,List<String> cc,String subject, String content) {
        try {
            Message message = new Message(user, from);
            message.setSubject(subject);
            message.setBody(content);
            message.addRecipients(recipients);
            if(cc!=null&&cc.size()>0) message.addCcs(cc);
            SendCloud sendCloud = new SendCloud(user, password);
            sendCloud.setMessage(message);
            sendCloud.send();
            LoggerService.debug("sent mail . to:" + StringUtils.join(recipients, "|") + " content:" + content.substring(0,100));
        } catch (Exception e) {
            e.printStackTrace();
            LoggerService.logError("sent mail error. user:" + user + " password:" + password + " to:" + StringUtils.join(recipients, "|") + " content:" + content.substring(0,100), e);
        }
    }
    public void sendMany(List<String> address, List<String> addressCopyTo,String subject, String content) {
        try {
            Message message = new Message(user, from);
            message.setSubject(subject);
            message.setBody(content);
            message.addRecipients(address);//收件人
            message.addCcs(addressCopyTo);//抄送
            SendCloud sendCloud = new SendCloud(user, password);
            sendCloud.setMessage(message);
            sendCloud.send();
            LoggerService.debug("sent mail . to:" + address + " content:" + content.substring(0,100));
        } catch (Exception e) {
            e.printStackTrace();
            LoggerService.logError("sent mail error. user:" + user + " password:" + password + " to:" + address + " content:" + content.substring(0,100), e);
        }
    } 
    /**
     * 发送显示多人,没有抄送
     * @param address
     * @param subject
     * @param content
     */
    public void sendMany(List<String> address, String subject, String content) {
        try {
            Message message = new Message(user, from);
            message.setSubject(subject);
            message.setBody(content);
            message.addRecipients(address);//收件人
            SendCloud sendCloud = new SendCloud(user, password);
            sendCloud.setMessage(message);
            sendCloud.send();
            LoggerService.debug("sent mail . to:" + address + " content:" + content.substring(0,100));
        } catch (Exception e) {
            e.printStackTrace();
            LoggerService.logError("sent mail error. user:" + user + " password:" + password + " to:" + address + " content:" + content.substring(0,100), e);
        }
    } 
    /**
     * http请求发送邮件
     * 如果多个地址,中间用;分割
     * 比如"a@camel4u.com;b@camel4u.com
     */
    public void sentHttpemail(String username,String html,String subject) throws ParseException, IOException{
        final String url = "http://api.sendcloud.net/apiv2/mail/send";
        final String apiUser = "postmaster@littleempire.sendcloud.org";
        final String apiKey = "jQBfXkpSgPhX0oKH";
        final String rcpt_to = username;
        HttpPost httpPost = new HttpPost(url);
        HttpClient httpClient = new DefaultHttpClient();
        List<NameValuePair> params = new ArrayList<NameValuePair>();
        params.add(new BasicNameValuePair("apiUser", apiUser));
        params.add(new BasicNameValuePair("apiKey", apiKey));
        params.add(new BasicNameValuePair("to", rcpt_to));
        params.add(new BasicNameValuePair("from", "postmaster@littleempire.sendcloud.org"));
        params.add(new BasicNameValuePair("fromName", "Camel Game Report"));
        params.add(new BasicNameValuePair("subject", subject));
        params.add(new BasicNameValuePair("html", html));
        httpPost.setEntity(new UrlEncodedFormEntity(params, "UTF-8"));
        HttpResponse response = httpClient.execute(httpPost);
        // 处理响应
        if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
            LoggerService.debug("send mail title={} success",subject);
        } else {
            LoggerService.debug("send mail title={} failed，exception is",subject,EntityUtils.toString(response.getEntity()));
        }
    }
    
    /**
     * http请求发送邮件,带上抄送人
     * 如果多个地址,中间用;分割
     * 比如"a@camel4u.com;b@camel4u.com
     */
    public void sentHttpemailCC(String username,String html,String usernameCC,String subject) throws ParseException, IOException{
        final String url = "http://api.sendcloud.net/apiv2/mail/send";
        final String apiUser = "postmaster@littleempire.sendcloud.org";
        final String apiKey = "jQBfXkpSgPhX0oKH";
        final String rcpt_to = username;
        final String rcpt_cc = usernameCC;
        HttpPost httpPost = new HttpPost(url);
        HttpClient httpClient = new DefaultHttpClient();
        List<NameValuePair> params = new ArrayList<NameValuePair>();
        params.add(new BasicNameValuePair("apiUser", apiUser));
        params.add(new BasicNameValuePair("apiKey", apiKey));
        params.add(new BasicNameValuePair("to", rcpt_to));
        params.add(new BasicNameValuePair("cc", rcpt_cc));
        params.add(new BasicNameValuePair("from", "postmaster@littleempire.sendcloud.org"));
        params.add(new BasicNameValuePair("fromName", "Camel Game Report"));
        params.add(new BasicNameValuePair("subject", subject));
        params.add(new BasicNameValuePair("html", html));
        httpPost.setEntity(new UrlEncodedFormEntity(params, "UTF-8"));
        HttpResponse response = httpClient.execute(httpPost);
        // 处理响应
        if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
            LoggerService.debug("send mail title={} success",subject);
        } else {
            LoggerService.debug("send mail title={} failed，exception is",subject,EntityUtils.toString(response.getEntity()));
        }
    }

    /**
     * 发送邮件
     * @param recipients    接收人
     * @param cc            抄送人
     * @param subject       邮件主题或者标题
     * @param content       邮件内容
     * @param type          发送邮件的方式 ,当值为http时使用http协议发送邮件
     * */
    public void sendMail(String[] recipients,String[]cc,String subject,String content,String type){
        sendMail(new ArrayList<String>(Arrays.asList(recipients)),cc==null?null:new ArrayList<String>(Arrays.asList(cc)),subject,content,type);
    }
    /**
     * 发送邮件
     * @param recipients    接收人
     * @param cc            抄送人
     * @param subject       邮件主题或者标题
     * @param content       邮件内容
     * @param type          发送邮件的方式 ,当值为http时使用http协议发送邮件
     * */
    public void sendMail(List<String> recipients,List<String>cc,String subject,String content,String type){
        if("http".equals(type.trim().toLowerCase())){
            sentMailByHttp(recipients,cc,subject,content);
        }else{
            send(recipients,cc,subject,content);
        }
    }
    
    private void sentMailByHttp(List<String> recipients,List<String>cc,String subject,String content){
        try {
            if(cc==null||cc.size()<1){
                sentHttpemail(StringUtils.join(recipients, ";"),content,subject);
            }else{
                sentHttpemailCC(StringUtils.join(recipients, ";"),content,StringUtils.join(cc, ";"),subject);
            }
        } catch (ParseException e) {
            LoggerService.logError("send mail failed", e);
        } catch (IOException e) {
            LoggerService.logError("send mail failed", e);
        }
    }
    
    public void sentReportOther(String[] to,String[] cc, String text,String title){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日 EEEE", Locale.CHINESE);
        String week = sdf.format(new Date(System.currentTimeMillis() - 3600 * 24 * 1000));
        MailSender mail = new MailSender();
        mail.init();
        mail.setFrom("<report@camel4u.com>");
        mail.setUser("report@camel4u.com");
        mail.setPassword("Zaq1xsw2");
        mail.setTls(true);
        mail.setPort(465);
        mail.setSmtpHost("smtp.exmail.qq.com");
        mail.send(to, cc, title, text);
    }

    
}
