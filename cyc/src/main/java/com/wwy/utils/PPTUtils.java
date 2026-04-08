   package com.wwy.utils;

   import com.alibaba.fastjson.JSON;
   import com.wwy.common.CreateResponse;

   import java.io.IOException;

   public class PPTUtils {

       public static String getSignature(String appId, String secret, long timestamp) {
           ApiAuthAlgorithm auth = new ApiAuthAlgorithm();
           return auth.getSignature(appId, secret, timestamp);
       }

       public static String getTemplateList(ApiClient client, String appId, String ts, String signature) throws IOException {
           return client.getTemplateList(appId, ts, signature);
       }

       public static String createPPT(ApiClient client, String appId, String ts, String signature, String query) throws IOException {
           return client.createPPT(appId, ts, signature, query);
       }

       public static String checkProgress(ApiClient client, String appId, String ts, String signature, String sid) throws IOException {
           return client.checkProgress(appId, ts, signature, sid);
       }

       public static String createOutline(ApiClient client, String appId, String ts, String signature, String query) throws IOException {
           return client.createOutline(appId, ts, signature, query);
       }

       public static String createPptBySid(ApiClient client, String appId, String ts, String signature, String sid) throws IOException {
           return client.createPptBySid(appId, ts, signature, sid);
       }

       public static String createPptByOutline(ApiClient client, String appId, String ts, String signature, String query, String outline) throws IOException {
           return client.createPptByOutline(appId, ts, signature, query, outline);
       }

       public static String getPptDownloadUrl(ApiClient client, String appId, String ts, String signature, String sid) throws IOException {
           String url = "https://zwapi.xfyun.cn/v1/private/ppt/download";
           String body = "{\"sid\":\"" + sid + "\"}";
           String response = client.post(url, body, appId, ts, signature);
           CreateResponse createResponse = JSON.parseObject(response, CreateResponse.class);
           if (createResponse.getCode() == 0) {
               return createResponse.getData().getUrl();
           } else {
               throw new IOException("Failed to get PPT download URL: " + createResponse.getDesc());
           }
       }
   }
   