package commontools;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.green.model.v20180509.ImageSyncScanRequest;
import com.aliyuncs.http.FormatType;
import com.aliyuncs.http.HttpResponse;
import com.aliyuncs.http.MethodType;
import com.aliyuncs.http.ProtocolType;
import com.aliyuncs.profile.DefaultProfile;
import com.aliyuncs.profile.IClientProfile;
import com.camelgames.slg.gmtools.log.LoggerService;

public class PornPhotoMonitor {
    private static final String AccessKeyId = "REDACTED_ALIYUN_ACCESS_KEY_ID";
    private static final String AccessKeySecret="REDACTED_ALIYUN_ACCESS_KEY_SECRET";
    private static final String urlTep = "https://aoz-user-icon.s3-us-west-2.amazonaws.com/";
    public static PornPhotoMonitor instance;
    
    public PornPhotoMonitor() {
        instance = this;
    }
    @SuppressWarnings("deprecation")
    public List<Map> exeCheck(List<String> url) throws ClientException{
        IClientProfile profile = DefaultProfile.getProfile("cn-shanghai", AccessKeyId, AccessKeySecret);
        DefaultProfile.addEndpoint("cn-shanghai", "cn-shanghai", "Green", "green.cn-shanghai.aliyuncs.com");
        IAcsClient client = new DefaultAcsClient(profile);
        ImageSyncScanRequest imageSyncScanRequest = new ImageSyncScanRequest();
        // 指定api返回格式
        imageSyncScanRequest.setAcceptFormat(FormatType.JSON);
        // 指定请求方法
        imageSyncScanRequest.setMethod(MethodType.POST);
        imageSyncScanRequest.setEncoding("utf-8");
        //支持http和https
        imageSyncScanRequest.setProtocol(ProtocolType.HTTP);
        JSONObject httpBody = new JSONObject();
        /**
         * 设置要检测的场景, 计费是按照该处传递的场景进行
         * 一次请求中可以同时检测多张图片，每张图片可以同时检测多个风险场景，计费按照场景计算
         * 例如：检测2张图片，场景传递porn,terrorism，计费会按照2张图片鉴黄，2张图片暴恐检测计算
         * porn: porn表示色情场景检测
         */
        httpBody.put("scenes", Arrays.asList("porn"));
        /**
         * 设置待检测图片， 一张图片一个task，
         * 多张图片同时检测时，处理的时间由最后一个处理完的图片决定。
         * 通常情况下批量检测的平均rt比单张检测的要长, 一次批量提交的图片数越多，rt被拉长的概率越高
         * 这里以单张图片检测作为示例, 如果是批量图片检测，请自行构建多个task
         */
        
      
        List<JSONObject> tasks = new ArrayList<JSONObject>();
        for(int i = 0;i<url.size();i++){
            JSONObject task = new JSONObject();
            task.put("dataId", UUID.randomUUID().toString());
            //设置图片链接
            task.put("url", url.get(i));
            task.put("time", new Date());
            tasks.add(task);
        }
       
        httpBody.put("tasks", tasks);
        imageSyncScanRequest.setHttpContent(org.apache.commons.codec.binary.StringUtils.getBytesUtf8(httpBody.toJSONString()),
            "UTF-8", FormatType.JSON);
        /**
         * 请设置超时时间, 服务端全链路处理超时时间为10秒，请做相应设置
         * 如果您设置的ReadTimeout 小于服务端处理的时间，程序中会获得一个read timeout 异常
         */
        imageSyncScanRequest.setConnectTimeout(3000);
        imageSyncScanRequest.setReadTimeout(10000);
        HttpResponse httpResponse = null;
        try {
            httpResponse = client.doAction(imageSyncScanRequest);
        } catch (Exception e) {
            e.printStackTrace();
        }
        List<Map> map =  result(httpResponse);
        return map;
        
    }
    public static List<Map> result(HttpResponse httpResponse){
        List<Map> result = new LinkedList<Map>();
        if (httpResponse != null && httpResponse.isSuccess()) {
            JSONObject scrResponse = JSON.parseObject(org.apache.commons.codec.binary.StringUtils.newStringUtf8(httpResponse.getHttpContent()));
            //System.out.println(JSON.toJSONString(scrResponse, true));
            int requestCode = scrResponse.getIntValue("code");
          //每一张图片的检测结果
            JSONArray taskResults = scrResponse.getJSONArray("data");
            if (200 == requestCode) {
                for (Object taskResult : taskResults) {
                    Map map = new HashMap();
                    //单张图片的处理结果
                    int taskCode = ((JSONObject) taskResult).getIntValue("code");
                    //图片要检测的场景的处理结果, 如果是多个场景，则会有每个场景的结果
                    JSONArray sceneResults = ((JSONObject) taskResult).getJSONArray("results");
                    String taskId = ((JSONObject) taskResult).getString("taskId");
                    String url = ((JSONObject) taskResult).getString("url");
                    map.put("taskId", taskId);
                    map.put("url", url);
                    if (200 == taskCode) {
                        for (Object sceneResult : sceneResults) {
                            String scene = ((JSONObject) sceneResult).getString("scene");
                            String suggestion = ((JSONObject) sceneResult).getString("suggestion");
                            String rate = ((JSONObject) sceneResult).getString("rate");
                            map.put("result", "success");
                            map.put("scene", scene);
                            map.put("suggestion", suggestion);
                            map.put("rate", rate);
                            result.add(map);
                        }
                } else {
                    //单张图片处理失败, 原因是具体的情况详细分析
                    map.put("result", "onePhotoFail");
                    map.put("reason", JSON.toJSONString(taskResult));
                    result.add(map);
                }
            }
        }else {
            /**
             * 表明请求整体处理失败，原因视具体的情况详细分析
             */
            Map map = new HashMap();
            map.put("result", "allfail");
            map.put("reason", JSON.toJSONString(scrResponse));
            System.out.println("the whole image scan request failed. response:" + JSON.toJSONString(scrResponse));
        }
      }
        return result;
    }
    
    
    
    public Map resultAnalyze(List<Map> result){
        LoggerService loggerService = new LoggerService();
        List<Map> succResult = new ArrayList<Map>();
        List<Map> failResult = new ArrayList<Map>();
        List<String> reviewUrl = new ArrayList<String>();
        List<String> succUrl = new ArrayList<String>();
        List<String> failUrl = new ArrayList<String>();
        List<String> otherUrl = new ArrayList<String>();
        Map resultAnalyze = new HashMap();
        for(int i = 0;i < result.size(); i++){
            Map map = result.get(i);
            String url = (String) map.get("url");
            if(map.get("reason") == null){
                succResult.add(map);
                succUrl.add(url);
            }else{
                failResult.add(map);
                failUrl.add(url);
            }
        }
        int  pass = 0;
        int review = 0;
        int other = 0;
        for(Map map :succResult){
            String suggestion = (String) map.get("suggestion");
            if(suggestion.contains("pass")){
                pass ++;
            }else if(suggestion.contains("review")){
                review++;
                String url = (String) map.get("url");
                reviewUrl.add(url);
            }else{
                other ++;
                String url = (String) map.get("url");
                otherUrl.add(url);
            }
            
        }
      
        resultAnalyze.put("succNumber", succResult.size());
        resultAnalyze.put("failNumber", failResult.size());
        resultAnalyze.put("pass", pass);
        resultAnalyze.put("review",review);
        resultAnalyze.put("block",other);
        resultAnalyze.put("reviewURl",reviewUrl.toString());
        resultAnalyze.put("failUrl",failUrl.toString());
        resultAnalyze.put("succUrl",succUrl.toString());
        resultAnalyze.put("blockUrl",otherUrl.toString());
        loggerService.debug("审核图片分析结果:\n" 
                + "成功的扫描数量:"+succResult.size()+"\n"
                + "失败的扫描数量:"+failResult.size()+"\n"
                + "照片合格的数量:"+pass+"\n"
                + "需要人工审核:"+review+"\n"
                + "照片不合格的数量:"+review+"\n"
                + "需要审核的URL:"+reviewUrl+"\n"
                + "扫描失败的URL:"+failUrl+"\n"
                + "扫描成功的URL:"+succUrl+"\n"
                + "照片不合格链接:"+otherUrl+"\n"
        );
        return resultAnalyze;
    } 
    
    public static void main(String[] args) throws ClientException {
        List<String> url = new ArrayList<String>();
        PornPhotoMonitor photoMonitor = new PornPhotoMonitor();
        List<Map> result = new LinkedList<Map>();
       
        long start = System.currentTimeMillis() /1000;
        for(int i =100000;i<200100;i++){
            String realUrl = urlTep+i+".jpg";
            url.add(realUrl);
            if(url.size() == 50){
                long start50 = System.currentTimeMillis() /1000;
                List<Map> map = photoMonitor.exeCheck(url);
                url.clear();
                result.addAll(map);
                System.out.println(result.size());
                System.out.println("处理50个时间秒:" + String.valueOf((System.currentTimeMillis() /1000)-start50 ));
            }
        }
        long end = System.currentTimeMillis() /1000;     
        System.out.println("总时间:"+ String.valueOf(end-start));  
    }
}
