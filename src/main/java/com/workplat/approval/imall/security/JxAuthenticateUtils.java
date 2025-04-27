package com.workplat.approval.imall.security;

import com.alibaba.fastjson.JSONObject;
import com.workplat.common.DateUtils;
import com.workplat.common.MD5Util;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.codehaus.jackson.map.DeserializationConfig;
import org.codehaus.jackson.map.ObjectMapper;
import org.codehaus.jackson.map.SerializationConfig;
import org.codehaus.jackson.map.annotate.JsonSerialize;
import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.workplat.approval.imall.security.JxAuthenticateConstant.app;

@Slf4j
public class JxAuthenticateUtils {


    public static void main(String[] args) throws Exception {
        //根据用户获取access_token
//        JSONObject accessTokenInfo = JxAuthenticateUtils.getAccessToken("89925b48da6aa743322170f0b2caf499");
        String accessToken = "";
//        if(JxAuthenticateConstant.API_CODE_SUCCESS.equals(accessTokenInfo.get("retcode").toString())){
        if(true){
//            JSONObject data = accessTokenInfo.getJSONObject("data");
//            accessToken = (String) data.get("token");
//            accessToken = "0428377e10ad408c8836802ecb509a5061ebe6c95a544a298c641f50106069fd";
//            JSONObject userInfo = JxAuthenticateUtils.getUserInfo(accessToken);
//            String dataStr = userInfo.getString("data");
//            String s = AesUtil.decryptCode(dataStr, app.APPWORD);
//            JSONObject userInfo2 = JSONObject.parseObject(s);
//            System.out.println(userInfo2.toJSONString());
            String dateStr = DateUtils.getFormateDateString(new Date(), "yyyyMMddHHmmss");
            String sign = JxAuthenticateUtils.getSign(dateStr);


            String userInfoStr = "55f22980934c5868a8da0a369420a9fcb22cf97c10dc2059b363feb37b3ce19de65a67efa90afe0e6487604970d6fea3986434e7c1c6df61891b15351c6dc72e258df610d1498a992fb09c470d4d86b771666b972f21ef80eafdd675203e40f534d00bf1d2f43dbfa5fb5ed7ce2e339a9d5ea6f797d07fb45569e3694b4edcb524778b5ba2861fb4be16b90581ba7a78072bf80952d47c9f7b6e0423f16f0fb74d662f4ea7a0d6c9d3ec0287267764f053113e5ad72d0591408afef53debdcdde790c3a17af19de655fe387408209357b5deaabf5fb1e2da0c1e9fd1268ef5008960c330c258b8ff77316f835001b89490fa72cf0961a622acba3618cc6266eb79234779a9548d63d8c9e626fdeb520ab93c9d90edee49b729f83a0e6a90c2a0a628a54b9e996eb1dc6a6c83d1212e63f2cdcede58f5bd308868b52860fa9df2210db65c248e2c15e1c08450afac4cc0a561906323c5384a902beba97a6f637e3d580b864128a80b7072ba39414a0158d3143f850caadde755ca34d85f9dd6a7db759236e0a1b0961ad8907d0797cd708ea3446c78831bfed80e181eca751a9f0db0d6b4b33954a4d163840a6e67feae1eff9d2624a77c855f9118a5065af90c5d92c1a4283bb5800a4e293f60c3af3b091afe42504eb6f9a17d9207dfb9456136d95438331af3aefb4fba415fecd0239c57773da490b71dd5bd21a4039c5ca9346c7069505b797333bcb73fe0ff013ee126d5d55099e254979f213a2c421c279c64aa9465d2b7b0ecf7dc9ae98fca97be9b2b6c5b9f3b58478a594f4cb634bc94f5d8d39bb125df9194d5ab95fce72cf7090442a596da2c52b4caf02e444113";
            JSONObject userInfo =
                    JxAuthenticateUtils.string2Obj(AesUtil.decrypt(userInfoStr, app.APPWORD),
                            JSONObject.class);
            System.out.println(userInfo.toJSONString());
        }else{
//            throw new RuntimeException(accessTokenInfo.get("msg").toString());
        }
    }

    /**token加密密码*/
    private static String aesKey = "PzIgtnYjeele3O8Y";
    private static String redisTokenPrefix = "_jxunitlogintoken_prefix_";

    /**
     *5.2.2、通过票据获取令牌
    */
    public static JSONObject getAccessToken(String ticket){
        JSONObject param = new JSONObject();
        param.put("ticket", ticket);
        return doAuthenticateRequest(param, JxAuthenticateConstant.INTERFACE_URL,
                JxAuthenticateConstant.serviceName.TICKET_VALIDATE);
    }

    /**
     * 根据令牌获取法人用户详细信息
     * */
    public static JSONObject getUserInfo(String accessToken){
        JSONObject param = new JSONObject();
        param.put("token", accessToken);
        return doAuthenticateRequest(param, JxAuthenticateConstant.INTERFACE_URL,
                JxAuthenticateConstant.serviceName.FIND_COUSER_BY_TOKEN);
    }

    /**
     * 根据令牌获取个人用户详细信息(测试用)
     * */
    public static JSONObject getUserInfo2(String accessToken){
        JSONObject param = new JSONObject();
        param.put("token", accessToken);
        return doAuthenticateRequest(param, JxAuthenticateConstant.INTERFACE_URL,
                JxAuthenticateConstant.serviceName.FIND_OUTSIDE_USER_BY_TOKEN);
    }

    private static JSONObject doAuthenticateRequest(JSONObject param,String url,String servicename){
        try {
            CloseableHttpClient client = HttpClients.createDefault();
            HttpPost post = new HttpPost(url);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
            String time = sdf.format(new Date());
            String sign = getSign(time);
            List<NameValuePair> params = new ArrayList<NameValuePair>();
            params.add(new BasicNameValuePair("appmark", app.APPMARK));
            params.add(new BasicNameValuePair("time", time));
            params.add(new BasicNameValuePair("sign", sign));
            params.add(new BasicNameValuePair("servicename", servicename));
            params.add(new BasicNameValuePair("params", param.toJSONString()));
            log.info("可信请求参数：{}；请求的url：{}", param.toJSONString(), url);
            UrlEncodedFormEntity entity = new UrlEncodedFormEntity(params, "UTF-8");
            post.setEntity(entity);
            HttpResponse httpResponse = client.execute(post);
            if (httpResponse.getStatusLine().getStatusCode() == 200) {
                HttpEntity httpEntity = httpResponse.getEntity();
                // 取出应答字符串
                String data = EntityUtils.toString(httpEntity);
                return JSONObject.parseObject(data);
            }
        }  catch (Exception e1) {
            log.error("可信获取accessToken失败", e1);
        }
        return null;
    }


    public static String getSign(String time){
        String oriSign = app.APPMARK+app.APPWORD+time;
        return MD5Util.string2MD5(oriSign);
    }

    private static ObjectMapper objectMapper = new ObjectMapper();
    static{
        //对象的所有字段全部列入
        objectMapper.setSerializationInclusion(JsonSerialize.Inclusion.ALWAYS);
        //取消默认转换timestamps形式
        objectMapper.configure(SerializationConfig.Feature.WRITE_DATES_AS_TIMESTAMPS,false);
        //忽略空Bean转json的错误
        objectMapper.configure(SerializationConfig.Feature.FAIL_ON_EMPTY_BEANS,false);
        //所有的日期格式都统一为以下的样式，即yyyy-MM-dd HH:mm:ss
        objectMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        //忽略 在json字符串中存在，但是在java对象中不存在对应属性的情况。防止错误
        objectMapper.configure(DeserializationConfig.Feature.FAIL_ON_UNKNOWN_PROPERTIES,false);
    }

    public static <T> T string2Obj(String str,Class<T> clazz){
        if(StringUtils.isEmpty(str) || clazz == null){
            return null;
        }
        try {
            return clazz.equals(String.class)? (T)str : objectMapper.readValue(str,clazz);
        } catch (Exception e) {
            return null;
        }
    }

    public static <T> String obj2String(T obj){
        if(obj == null){
            return null;
        }
        try {
            return obj instanceof String ? (String)obj :  objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return null;
        }
    }

    public static String getRedisAccessToken(String token){
        return redisTokenPrefix+token;
    }

    // 加密
    public static String Encrypt(String sSrc) throws Exception {
        byte[] raw = aesKey.getBytes("utf-8");
        SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");//"算法/模式/补码方式"
        cipher.init(Cipher.ENCRYPT_MODE, skeySpec);
        byte[] encrypted = cipher.doFinal(sSrc.getBytes("utf-8"));
        return new BASE64Encoder().encode(encrypted);//此处使用BASE64做转码功能，同时能起到2次加密的作用。
    }

    // 解密
    public static String decrypt(String sSrc) throws Exception {
        try {
            byte[] raw = aesKey.getBytes("utf-8");
            SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, skeySpec);
            byte[] encrypted1 = new BASE64Decoder().decodeBuffer(sSrc);//先用base64解密
            try {
                byte[] original = cipher.doFinal(encrypted1);
                String originalString = new String(original,"utf-8");
                return originalString;
            } catch (Exception e) {
                System.out.println(e.toString());
                return null;
            }
        } catch (Exception ex) {
            System.out.println(ex.toString());
            return null;
        }
    }
}
