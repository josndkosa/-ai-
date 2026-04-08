package com.wwy.utils.xunfeitest;

import com.alibaba.fastjson.JSON;
import lombok.Builder;
import lombok.Data;
import okhttp3.*;
import okio.Buffer;
import java.nio.charset.Charset;

@Data
@Builder
public class FileCaller {
    private String ulrPrefix;
    private String apiKey;
    private String apiSecret;
    private OkHttpClient client;

    public FileResp<FileResp.UploadData> fileUpload(FileReq.Upload req) {
        try {
            String reqUrl = ulrPrefix + "/upload";
            RequestBody requestBody = new MultipartBody.Builder().
                    setType(MultipartBody.FORM).
                    addFormDataPart("request_id", req.getRequestId()).
                    addFormDataPart("app_id", req.getAppId()).
                    addFormDataPart("data", req.getFileName(), RequestBody.create(MediaType.parse("application/octet-stream"), req.getData())).
                    build();
            Authentication.AUthResult result = Authentication.auth(Authentication.AuthParam.builder()
                    .apiKey(apiKey).apiSecret(apiSecret).method(Authentication.Method.POST).reqUrl(reqUrl).build());
            Request request = new Request.Builder().url(reqUrl).
                    addHeader("Date", result.getDate()).
                    addHeader("Digest",result.getDigest()).
                    addHeader("Authorization", result.getAuthorization()).
                    post(requestBody).build();
            Response resp = client.newCall(request).execute();
            if (resp.code() != 200) {
                System.out.println(JSON.parseObject(resp.body().bytes(), FileResp.class).toString());
            }
            return JSON.parseObject(resp.body().bytes(), FileResp.class);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
    // ... 省略分片上传等方法 ...
} 