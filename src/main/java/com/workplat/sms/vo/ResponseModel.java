package com.workplat.sms.vo;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

/**
 * 调用接口返回参数实体
 */
public class ResponseModel {

    /**
     * 是否请求成功
     */
    private boolean requestSuccess = false;

    /**
     * 是否发送成功
     */
    private boolean success = false;

    /**
     * 调用接口的返回结果(返回的整个jsonString)
     */
    private String resultString;


    /**
     * 调用接口返回的错误结果
     */
    private String errorMsg;

    /**
     * 返回值
     */
    private Map<String, String> resultMap = new HashMap<String, String>();

    public boolean isRequestSuccess() {
        return requestSuccess;
    }

    public void setRequestSuccess(boolean requestSuccess) {
        this.requestSuccess = requestSuccess;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getResultString() {
        return resultString;
    }

    public void setResultString(String resultString) {
        this.resultString = resultString;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    public Map<String, String> getResultMap() {
        return resultMap;
    }

    public void setResultMap(Map<String, String> resultMap) {
        this.resultMap = resultMap;
    }

    @Override
    public String toString() {
        StringBuffer buffer = new StringBuffer();
        buffer.append("requestSuccess:" + requestSuccess + "\n");
        buffer.append("success:" + success + "\n");
        buffer.append("[");
        int i = 0;
        for (Entry<String, String> entry : resultMap.entrySet()) {
            if (i++ > 0) {
                buffer.append(",");
            }
            buffer.append(entry.getKey() + ":\"" + entry.getValue() + "\"");
        }
        buffer.append("]");
        return buffer.toString();
    }

}
