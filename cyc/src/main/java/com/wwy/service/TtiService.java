package com.wwy.service;

import com.google.gson.Gson;
import com.wwy.utils.MyUtil;
import okhttp3.HttpUrl;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

import org.springframework.stereotype.Service;

@Service
public class TtiService {

    private static final String hostUrl = "https://spark-api.cn-huabei-1.xf-yun.com/v2.1/tti";
    private static final String appid = "3579998e";
    private static final String apiSecret = "ZDk0YmNiZGMzODBjMDA5ZTE3ODNlNWVk";
    private static final String apiKey = "a7c77c0c8b73241a3faed6a4381433ab";
    private static final Gson gson = new Gson();

    public String processRequest(String userQuery) throws Exception {
        String authUrl = getAuthUrl(hostUrl, apiKey, apiSecret);
        String json = "{\n" +
                "  \"header\": {\n" +
                "    \"app_id\": \"" + appid + "\",\n" +
                "    \"uid\": \"" + UUID.randomUUID().toString().substring(0, 15) + "\"\n" +
                "  },\n" +
                "  \"parameter\": {\n" +
                "    \"chat\": {\n" +
                "      \"domain\": \"s291394db\",\n" +
                "      \"temperature\": 0.5,\n" +
                "      \"max_tokens\": 4096,\n" +
                "      \"width\": 512,\n" +
                "      \"height\": 512\n" +
                "    }\n" +
                "  },\n" +
                "  \"payload\": {\n" +
                "    \"message\": {\n" +
                "      \"text\": [\n" +
                "        {\n" +
                "          \"role\": \"user\",\n" +
                "          \"content\": \"" + userQuery + "\"\n" +
                "        }\n" +
                "      ]\n" +
                "    }\n" +
                "  }\n" +
                "}";
        String res = MyUtil.doPostJson(authUrl, null, json);
//        System.out.println(res); // 打印返回的 JSON 数据

        JsonParse jsonParse = gson.fromJson(res, JsonParse.class);
        String fileName = "";
        // 检查 payload 是否为 null
        if (jsonParse.payload != null && jsonParse.payload.choices != null) {
            byte[] imageBytes = Base64.getDecoder().decode(jsonParse.payload.choices.text.get(0).content);
            String filename = generateUniqueFileName();
            String outputPath = "/Users/wangweiye/Desktop/ai/ai-educational/project-code/wwy/src/main/resources/imgs/"+filename;
            try (FileOutputStream imageOutFile = new FileOutputStream(outputPath)){
                imageOutFile.write(imageBytes);
                System.out.println("图片已成功保存到: " + outputPath);
                fileName = filename;

            } catch (IOException e) {
                System.err.println("保存图片时出错: " + e.getMessage());
            }
        } else {
            System.err.println("payload 或 choices 为空");
        }
        return fileName;
    }

    public String getAuthUrl(String hostUrl, String apiKey, String apiSecret) throws Exception {
        URL url = new URL(hostUrl);
        SimpleDateFormat format = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("GMT"));
        String date = format.format(new Date());
        String preStr = "host: " + url.getHost() + "\n" + "date: " + date + "\n" + "POST " + url.getPath() + " HTTP/1.1";
        Mac mac = Mac.getInstance("hmacsha256");
        SecretKeySpec spec = new SecretKeySpec(apiSecret.getBytes(StandardCharsets.UTF_8), "hmacsha256");
        mac.init(spec);
        byte[] hexDigits = mac.doFinal(preStr.getBytes(StandardCharsets.UTF_8));
        String sha = Base64.getEncoder().encodeToString(hexDigits);
        String authorization = String.format("api_key=\"%s\", algorithm=\"%s\", headers=\"%s\", signature=\"%s\"", apiKey, "hmac-sha256", "host date request-line", sha);
        HttpUrl httpUrl = Objects.requireNonNull(HttpUrl.parse("https://" + url.getHost() + url.getPath())).newBuilder()
                .addQueryParameter("authorization", Base64.getEncoder().encodeToString(authorization.getBytes(StandardCharsets.UTF_8)))
                .addQueryParameter("date", date)
                .addQueryParameter("host", url.getHost())
                .build();
        return httpUrl.toString();
    }
    private String generateUniqueFileName() {
        // 使用UUID生成唯一文件名
        return "img" + UUID.randomUUID().toString().substring(0, 4) + ".jpg";
    }

}

class JsonParse {
    Payload payload;
}

class Payload {
    Choices choices;
}

class Choices {
    List<Text> text;
}

class Text {
    String content;
}
