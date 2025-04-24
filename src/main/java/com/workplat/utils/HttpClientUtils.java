package com.workplat.utils;

import lombok.extern.slf4j.Slf4j;
import net.sf.json.JSONObject;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;

/**
 * @author nijian
 * @Title: httpClientUtils
 * @ProjectName estate
 * @Description: TODO
 * @date 2019/9/314:47
 */
@Component
@Slf4j
public class HttpClientUtils {
    public static final int TIMEOUT = 10000;
    public static final String ISO88591 = "ISO-8859-1";
    public static final String GB2312 = "GB2312";
    public static final String GBK = "GBK";
    public static final String UTF16 = "UTF-16";
    public static final String UTF8 = "UTF-8";

    protected Logger logger = LoggerFactory.getLogger(this.getClass());

    public JSONObject postForForm(String url, Map<String, String> parms) {
        HttpPost httpPost = new HttpPost(url);
        ArrayList<BasicNameValuePair> list = new ArrayList<>();
        parms.forEach((key, value) -> list.add(new BasicNameValuePair(key, value)));
        CloseableHttpClient httpClient = HttpClients.createDefault();
        RequestConfig requestConfig = RequestConfig.custom().setSocketTimeout(5000).setConnectTimeout(5000).build();
        httpPost.setConfig(requestConfig);
        try {
            if (Objects.nonNull(parms) && parms.size() >0) {
                httpPost.setEntity(new UrlEncodedFormEntity(list, "UTF-8"));
            }
            HttpResponse response = httpClient.execute(httpPost);
            HttpEntity entity = response.getEntity();
            String data = EntityUtils.toString(entity, "UTF-8");
            JSONObject jsonObject = JSONObject.fromObject(data);
            return jsonObject;
        }catch (IOException e) {
            log.info(e.getMessage());
        }finally {
            if (Objects.nonNull(httpClient)){
                try {
                    httpClient.close();
                } catch (IOException e) {
                    log.info(e.getMessage());
                }
            }
        }
        return null;
    }


    /**
     * 返回字符串的get请求
     * @param url
     *            请求的url，以http开头，如果带参数请以&连接
     * @return 字符串或者null
     */
    public static String get(String url) {
        if (url == null || !url.toLowerCase().startsWith("http")) {
            return null;
        }
        try {
            CloseableHttpClient httpclient = HttpClients.createDefault();
            HttpGet get = new HttpGet(url);
            CloseableHttpResponse response = httpclient.execute(get);
            String result = null;
            if(response.getStatusLine().getStatusCode()==200){
                result = EntityUtils.toString(response.getEntity());
            }
            httpclient.close();
            return result;
        } catch (ClientProtocolException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }


    /**发送短信**/
    public static String post(String url, String datastr, String charset) {
        if (url == null || !url.toLowerCase().startsWith("http")) {
            return null;
        }
        try {
            CloseableHttpClient httpclient = HttpClients.createDefault();
            RequestConfig requestConfig = RequestConfig.custom().setSocketTimeout(TIMEOUT).setConnectTimeout(TIMEOUT).build();//设置请求和传输超时时�?
            HttpPost post = new HttpPost(url.trim());
            post.setConfig(requestConfig);
            if (datastr != null) {
                if (charset != null) {
                    post.setEntity(new StringEntity(datastr, charset));
                } else {
                    post.setEntity(new StringEntity(datastr));
                }
            }
            CloseableHttpResponse response = httpclient.execute(post);
            String result = null;
            if(response.getStatusLine().getStatusCode()==200){
                result = EntityUtils.toString(response.getEntity());
            }
            httpclient.close();
            return result;
        } catch (ClientProtocolException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
