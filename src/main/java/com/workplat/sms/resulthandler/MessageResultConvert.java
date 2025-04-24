package com.workplat.sms.resulthandler;

import com.workplat.sms.vo.ResponseModel;

/**
 * @author NIDAYANG
 * @ClassName MessageResultConvert
 * @Description 消息结果处理接口 应使用条件注入的,由于这个模块获取不到配置文件中的值 暂时找不到解决问题的办法
 *              现在就是注入这个接口中的全部实现类 (ps：写完发现没必要现在这么写，直接在调用接口的方法中处理回调信息即可，现在把他提出来有点多次一举[可能后面会有用])
 * @Date 2021/7/26 9:27
 * @Version 1.0.0
 **/
public interface MessageResultConvert {
    /**
     * 获得消息返回值中精华的部分(错误原因或者成功的返回值)
     * @param responseModel
     * @return
     */
    ResponseModel getMessageResult(ResponseModel responseModel);

}
