package com.workplat.common;

import lombok.extern.slf4j.Slf4j;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.util.EntityUtils;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * SendRequestUtil
 * @description 发送request请求
 * @author zhuxiao
 * @date 2020/9/17 14:32
 */
@Slf4j
public class SendRequestUtil {

	public SendRequestUtil(){

	}

	/**
	 * 发送HTTP请求
	 * <p>方法描述：</p>
	 * @param @param postAddress
	 * @param @param requestBody	需求发送的requestbody数据
	 * @param @return
	 * @return String    返回类型
	 */
	public static String sendPostRequest(String postAddress,String requestBody){

		JSONObject json = null;

		DefaultHttpClient httpClient = new DefaultHttpClient();

		HttpPost method = new HttpPost(postAddress);

		try {
			if(StringUtils.isNotBlank(requestBody)){
				String post = "";
				try{
					JSONObject postJson = JSONObject.fromObject(requestBody);
					post = postJson.toString();
				}catch (Exception e){
					JSONArray postJson = JSONArray.fromObject(requestBody);
					post = postJson.toString();
				}

				StringEntity entity = new StringEntity(post,"utf-8");
				entity.setContentEncoding("utf-8");
				entity.setContentType("application/json");
				method.setEntity(entity);
			}
			//发送请求
			HttpResponse invoke = httpClient.execute(method);
			 if (invoke.getStatusLine().getStatusCode() == 200) {
				 String result = "";
				 try {
					 //读取服务器返回的json数据
					 result = EntityUtils.toString(invoke.getEntity());
					 json = JSONObject.fromObject(result);
				} catch (Exception e) {
					log.error("post请求失败" + postAddress,e);
				}
			 }

		} catch (Exception e) {
			log.error("post请求失败" + postAddress,e);
		}
		httpClient.getConnectionManager().shutdown();
		return json.toString();
	}

	/**
	 * 发送HTTP请求
	 * <p>方法描述：</p>
	 * @param @param postAddress
	 * @param @param requestBody	需求发送的requestbody数据
	 * @param @return
	 * @return String    返回类型
	 */
	public static String sendPostRequestArrayType(String postAddress,String requestBody){

		JSONObject json = null;

		JSONArray jsonArray = new JSONArray();

		DefaultHttpClient httpClient = new DefaultHttpClient();

		HttpPost method = new HttpPost(postAddress);

		try {
			if(StringUtils.isNotBlank(requestBody)){
				String post = "";
				try{
					JSONObject postJson = JSONObject.fromObject(requestBody);
					post = postJson.toString();
				}catch (Exception e){
					JSONArray postJson = JSONArray.fromObject(requestBody);
					post = postJson.toString();
				}

				StringEntity entity = new StringEntity(post,"utf-8");
				entity.setContentEncoding("utf-8");
				entity.setContentType("application/json");
				method.setEntity(entity);
			}
			//发送请求
			HttpResponse invoke = httpClient.execute(method);
			if (invoke.getStatusLine().getStatusCode() == 200) {
				String result = "";
				try {
					//读取服务器返回的json数据
					result = EntityUtils.toString(invoke.getEntity());
					jsonArray = JSONArray.fromObject(result);
				} catch (Exception e) {
					log.error("post请求失败" + postAddress,e);
				}
			}

		} catch (Exception e) {
			log.error("post请求失败" + postAddress,e);
		}
		httpClient.getConnectionManager().shutdown();
		return jsonArray.toString();
	}

	/**
	 * post请求(用于key-value格式的参数)
	 * @param curl 接口地址
	 * @param param 参数
	 * @return
	 */
	public static String sendPost(String curl, String param) {
		String result = "";// 返回的结果
		BufferedReader in = null;// 读取响应输入流
		try {
			//创建连接
			URL url = new URL(curl);
			HttpURLConnection connection = (HttpURLConnection) url
					.openConnection();
			connection.setDoOutput(true); //是否打开outputStream 相对于程序，即我们向远程服务器写入数据，默认为false，不打开
			connection.setRequestMethod("POST"); //发送请求的方式
			connection.setUseCaches(false); //不使用缓存
			connection.setRequestProperty("Content-Type",
					"application/x-www-form-urlencoded;charset=utf-8"); //设置服务器解析数据的方式

			connection.connect();

			//POST请求
			BufferedWriter out = new BufferedWriter(new OutputStreamWriter(connection.getOutputStream(),"UTF-8"));
			out.write(param);
			out.flush();
			out.close();

			//读取响应
			// 定义BufferedReader输入流来读取URL的响应,并设置编码方式
			in = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"));
			String line;
			// 读取返回的内容
			while ((line = in.readLine()) != null) {
				result += line;
			}
		} catch (Exception e) {
			log.error(e.toString());
		} finally {
			try {
				if (in != null) {
					in.close();
				}
			} catch (IOException ex) {
				ex.printStackTrace();
			}
		}
		return result;
	}

	/**
	 * 发送HTTP_GET请求
	 * @author chenke
	 * Description:
	 * @return
	 * 2017年2月3日
	 */
	public static String sendGetRequest(String postAddress) {
        DefaultHttpClient httpclient = new DefaultHttpClient();
        String body = null;

        HttpGet get = new HttpGet(postAddress);

        HttpUriRequest httpost = get;

        try {
			HttpResponse response = httpclient.execute(httpost);

			HttpEntity entity = response.getEntity();
			body = EntityUtils.toString(entity);
		} catch (Exception e) {
			log.error("调用接口失败！接口地址："+postAddress);
			JSONObject json = new JSONObject();
			json.put("success", false);
			return json.toString();
		}
		httpclient.getConnectionManager().shutdown();
        return body;
    }


}
