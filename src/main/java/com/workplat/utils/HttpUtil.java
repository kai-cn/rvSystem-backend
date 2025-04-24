package com.workplat.utils;

import lombok.extern.slf4j.Slf4j;
import sun.misc.BASE64Encoder;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * HttpUtil
 *
 * @author zhuxiao
 * @description http 工具类
 * @date 2020/9/25
 */
@Slf4j
public class HttpUtil {

    /**
     * 向指定URL发送GET方法的请求
     *
     * @param url   发送请求的URL
     * @param param 请求参数，请求参数应该是 name1=value1&name2=value2 的形式。
     * @return URL 所代表远程资源的响应结果
     */
    public static String sendGet(String url, String param) throws Exception {
        StringBuilder result = new StringBuilder();
        BufferedReader in = null;
        String urlNameString = url + "?" + param;
        URL realUrl = new URL(urlNameString);
        // 打开和URL之间的连接
        URLConnection connection = realUrl.openConnection();
        // 设置通用的请求属性
        connection.setRequestProperty("accept", "*/*");
        connection.setRequestProperty("connection", "Keep-Alive");
        connection.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)");
        // 建立实际的连接
        connection.connect();
        // 获取所有响应头字段
        Map<String, List<String>> map = connection.getHeaderFields();
        // 遍历所有的响应头字段
        for (String key : map.keySet()) {
            System.out.println(key + "--->" + map.get(key));
        }
        // 定义 BufferedReader输入流来读取URL的响应
        in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
        String line;
        while ((line = in.readLine()) != null) {
            result.append(line);
        }
        // 关闭输入流
        in.close();
        return result.toString();
    }

    /**
     * 向指定URL发送GET方法的请求
     *
     * @param url   发送请求的URL
     * @param param 请求参数，请求参数应该是 name1=value1&name2=value2 的形式。
     * @return URL 所代表远程资源的响应结果
     */
    public static String sendGetXml(String url, String param) {
        String result = "";
        BufferedReader in = null;
        try {
            String urlNameString = url + "?" + param;

            URL realUrl = new URL(urlNameString);
            // 打开和URL之间的连接
            URLConnection connection = realUrl.openConnection();
            // 设置通用的请求属性
            connection.setRequestProperty("Content-Type", "text/xml; charset=utf-8");
            connection.setRequestProperty("X-Powered-By", "ASP.NET");
            // 建立实际的连接
            connection.connect();
            // 获取所有响应头字段
            Map<String, List<String>> map = connection.getHeaderFields();
            // 遍历所有的响应头字段
            for (String key : map.keySet()) {
                System.out.println(key + "--->" + map.get(key));
            }
            // 定义 BufferedReader输入流来读取URL的响应
            in = new BufferedReader(new InputStreamReader(
                    connection.getInputStream(), StandardCharsets.UTF_8));
            String line;
            while ((line = in.readLine()) != null) {
                result += line;
            }
        } catch (Exception e) {
            log.info(e.getMessage());
        }
        // 使用finally块来关闭输入流
        finally {
            try {
                if (in != null) {
                    in.close();
                }
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        }
        return result;
    }

    public static String sendInfo(String generalUrl, String contentType, Map<String, Object> params)
            throws Exception {

        String model = params.get("model").toString();
        String paramsXML = "";
        if ("ProjectInfo".equals(model)) {
            paramsXML = appendXML(params);
        } else if ("SendFaBaoInfo".equals(model)) {
            paramsXML = appendFaBaoXML(params);
        } else if ("GetDanWeiFuzzy".equals(model)){
            // 模糊查询单位信息
            paramsXML = appendDanWeiFuzzyXML(params);
        } else if ("GetDanWeiInfo".equals(model)){
            // 获取单位信息
            paramsXML = appendDanWeiInfoXML(params);
        } else if ("GetZJFaoBaoInfoByZhuJianBH".equals(model)){
            // 根据编号获取项目信息
            paramsXML = appendZJFaBaoInfoByBHXML(params);
        } else {
            paramsXML = appendResult(params);
        }
        URL url = new URL(generalUrl);
        // 打开和URL之间的连接
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        // 设置通用的请求属性
        connection.setRequestProperty("Content-Type", contentType);
        connection.setRequestProperty("SOAPAction", params.get("SOAPAction").toString());
        connection.setUseCaches(false);
        connection.setDoOutput(true);
        connection.setDoInput(true);

        // 得到请求的输出流对象
        DataOutputStream out = new DataOutputStream(connection.getOutputStream());
        out.write(paramsXML.getBytes("utf-8"));
        out.flush();
        out.close();

        // 建立实际的连接
        connection.connect();
        BufferedReader in = null;
        int code = connection.getResponseCode();
        in = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), "utf-8"));
        StringBuffer strBuf = new StringBuffer();
        String getLine;
        while ((getLine = in.readLine()) != null) {
            strBuf.append(getLine);
        }
        in.close();
        return strBuf.toString();
    }


    public static String post(String requestUrl, String accessToken, String params)
            throws Exception {
        String contentType = "application/x-www-form-urlencoded";
        return HttpUtil.post(requestUrl, accessToken, contentType, params);
    }

    public static String post(String requestUrl, String accessToken, String contentType, String params)
            throws Exception {
        String encoding = "UTF-8";
        if (requestUrl.contains("nlp")) {
            encoding = "GBK";
        }
        return HttpUtil.post(requestUrl, accessToken, contentType, params, encoding);
    }

    public static String post(String requestUrl, String accessToken, String contentType, String params, String encoding)
            throws Exception {
        String url = requestUrl + "?access_token=" + accessToken;
        return HttpUtil.postGeneralUrl(url, contentType, params, encoding);
    }

    public static String postGeneralUrl(String generalUrl, String contentType, String params, String encoding)
            throws Exception {
        URL url = new URL(generalUrl);
        // 打开和URL之间的连接
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        // 设置通用的请求属性
        connection.setRequestProperty("Content-Type", contentType);
        connection.setRequestProperty("Connection", "Keep-Alive");
        connection.setUseCaches(false);
        connection.setDoOutput(true);
        connection.setDoInput(true);

        // 得到请求的输出流对象
        DataOutputStream out = new DataOutputStream(connection.getOutputStream());
        out.write(params.getBytes(encoding));
        out.flush();
        out.close();

        // 建立实际的连接
        connection.connect();
        // 获取所有响应头字段
        Map<String, List<String>> headers = connection.getHeaderFields();
        // 定义 BufferedReader输入流来读取URL的响应
        BufferedReader in = null;
        in = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), encoding));
        String result = "";
        String getLine;
        while ((getLine = in.readLine()) != null) {
            result += getLine;
        }
        in.close();
        return result;
    }


    public static String sendPost(String url, String param, String contentType) {
        OutputStreamWriter out = null;
        BufferedReader in = null;
        String result = "";
        try {
            URL realUrl = new URL(url);
            // 打开和URL之间的连接
            HttpURLConnection conn = (HttpURLConnection) realUrl.openConnection();
            // 设置通用的请求属性
            conn.setRequestProperty("accept", "*/*");
            conn.setRequestProperty("connection", "Keep-Alive");
            conn.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)");
            conn.setRequestProperty("Content-Type", contentType);

            // 发送POST请求必须设置如下两行
            conn.setDoOutput(true);
            conn.setDoInput(true);

            // 获取URLConnection对象对应的输出流
            // out = new PrintWriter(conn.getOutputStream());
            out = new OutputStreamWriter(conn.getOutputStream(), "UTF-8"); // 8859_1
            out.write(param); // post的关键所在
            // 发送请求参数
            // out.print(param);
            // flush输出流的缓冲
            out.flush();
            // 定义BufferedReader输入流来读取URL的响应
            int code = conn.getResponseCode();
            if (code == 200) {
                in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            } else {
                in = new BufferedReader(new InputStreamReader(conn.getErrorStream(), "UTF-8"));
            }
            String line;
            while ((line = in.readLine()) != null) {
                result += line;
            }
        } catch (Exception e) {
            log.info(e.getMessage());
        }
        // 使用finally块来关闭输出流、输入流
        finally {
            try {
                if (out != null) {
                    out.close();
                }
                if (in != null) {
                    in.close();
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
        return result;
    }

    /****************报文拼接*****************/
    private static String appendXML(Map<String,Object> params){
        String md5 = params.get("md5").toString();
        String json = params.get("json").toString();
//        String str =
//                "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:epo=\"http://epoint.com.cn\">\n" +
//                "   <soapenv:Header/>\n" +
//                "   <soapenv:Body>\n" +
//                "      <epo:SendProjectReg>\n" +
//                "         <!--Optional:-->\n" +
//                "         <epo:md5>"+md5+"</epo:md5>\n" +
//                "         <!--Optional:-->\n" +
//                "         <epo:strXml><![CDATA[<?xml version='1.0' encoding='UTF8'?><root><ProjectInfo><Json>"+json+"</Json></ProjectInfo></root>]]></epo:strXml>\n" +
//                "      </epo:SendProjectReg>\n" +
//                "   </soapenv:Body>\n" +
//                "</soapenv:Envelope>";
        String str = "<?xml version='1.0' encoding='UTF8'?><root><ProjectInfo><Json>"+json+"</Json></ProjectInfo></root>";
        return str;
    }

    private static String appendFaBaoXML(Map<String,Object> params){
        BASE64Encoder encode = new BASE64Encoder();
        String md5 = params.get("md5").toString();
        String json = params.get("json").toString();
        String xml = "<?xml version='1.0' encoding='UTF8'?><root><FaBaoInfo><Json>"+json+"</Json></FaBaoInfo></root>";
        xml = encode.encode(xml.getBytes()).replaceAll("\r\n","");
        String str = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:epo=\"http://epoint.com.cn\">\n" +
                "   <soapenv:Header/>\n" +
                "   <soapenv:Body>\n" +
                "      <epo:SendFaBaoInfo>\n" +
                "         <!--Optional:-->\n" +
                "         <epo:md5>"+md5+"</epo:md5>\n" +
                "         <!--Optional:-->\n" +
                "           <epo:strXml>"+xml+"</epo:strXml>\n" +
                "      </epo:SendFaBaoInfo>\n" +
                "   </soapenv:Body>\n" +
                "</soapenv:Envelope>";
        return str;
    }

    private static String appendResult(Map<String,Object> params){
        BASE64Encoder encode = new BASE64Encoder();
        String md5 = params.get("md5").toString();
        String json = params.get("json").toString();
        String xml = "<?xml version='1.0' encoding='UTF8'?><root><ZhongBiaoGongShiInfo><Json>"+json+"</Json></ZhongBiaoGongShiInfo></root>";
        xml = encode.encode(xml.getBytes()).replaceAll("\r\n","");
        String str = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:epo=\"http://epoint.com.cn\">\n" +
                "   <soapenv:Header/>\n" +
                "   <soapenv:Body>\n" +
                "      <epo:SendZJZhongBiaoGongShiInfo>\n" +
                "         <!--Optional:-->\n" +
                "         <epo:md5>"+md5+"</epo:md5>\n" +
                "         <!--Optional:-->\n" +
                "           <epo:strXml>"+xml+"</epo:strXml>\n" +
                "      </epo:SendZJZhongBiaoGongShiInfo>\n" +
                "   </soapenv:Body>\n" +
                "</soapenv:Envelope>";
        return str;
    }

    /**
     * 模糊查询单位名称
     * @param params
     * @return
     */
    private static String appendDanWeiFuzzyXML(Map<String,Object> params){
        String md5 = params.get("md5").toString();
        String danweiName = params.get("danweiName").toString();
        String str = "<?xml version=\"1.0\" encoding=\"utf-8\"?>" +
                "<soap:Envelope xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\">" +
                "<soap:Body>" +
                "<GetDanWeiFuzzy xmlns=\"http://epoint.com.cn\">" +
                "<md5>"+md5+"</md5>" +
                "<DanWeiName>"+danweiName+"</DanWeiName>" +
                "</GetDanWeiFuzzy>" +
                "</soap:Body>" +
                "</soap:Envelope>";
        return str;
    }

    /**
     * 查询单位信息
     * @param params
     * @return
     */
    private static String appendDanWeiInfoXML(Map<String,Object> params){
        String md5 = params.get("md5").toString();
        String danweiName = params.get("danweiName").toString();
        String str = "<?xml version=\"1.0\" encoding=\"utf-8\"?>" +
                "<soap:Envelope xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\">" +
                "<soap:Body>" +
                "<GetDanWeiInfo xmlns=\"http://epoint.com.cn\">" +
                "<md5>"+md5+"</md5>" +
                "<DanWeiName>"+danweiName+"</DanWeiName>" +
                "</GetDanWeiInfo>" +
                "</soap:Body>" +
                "</soap:Envelope>";
        return str;
    }

    /**
     * 根据编号获取项目信息
     * @param params
     * @return
     */
    private static String appendZJFaBaoInfoByBHXML(Map<String,Object> params){
        String md5 = params.get("md5").toString();
        String projectBH = params.get("projectBH").toString();
        String prjpassword = params.get("prjpassword").toString();
        String str = "<?xml version=\"1.0\" encoding=\"utf-8\"?>" +
                "<soap:Envelope xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\">" +
                "<soap:Body>" +
                "<GetZJFaoBaoInfoByZhuJianBH xmlns=\"http://epoint.com.cn\">" +
                "<md5>"+md5+"</md5>" +
                "<ProjectBH>"+projectBH+"</ProjectBH>" +
                "<Prjpassword>"+prjpassword+"</Prjpassword>" +
                "</GetZJFaoBaoInfoByZhuJianBH>" +
                "</soap:Body>" +
                "</soap:Envelope>";
        return str;
    }


}
