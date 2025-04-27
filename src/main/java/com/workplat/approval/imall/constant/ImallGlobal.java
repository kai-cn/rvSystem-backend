package com.workplat.approval.imall.constant;

public class ImallGlobal {

    //api地址
    public static final String API_ADDRESS = "http://10.161.145.152/zjcs-app/";

    //新增一个项目业主
    public static final String CREATE_PUR_DEPT_ARCHIVES = "purDept/createPurDeptArchives";

    //为项目业主添加一个采购授权人
    public static final String CREATE_PUR_AUTHORIZER_ARCHIVES = "purDept/createPurAuthorizerArchives/{account}";

    //更新采购授权人信息
    public static final String UPDATE_PUR_AUTHORIZER_ARCHIVES = "purDept/updatePurAuthorizerArchives/{pubDeptAccount}/{account}";

    //删除采购授权人
    public static final String DELETE_PUR_AUTHORIZER_ARCHIVES = "purDept/deletePurAuthorizerArchives/{pubDeptAccount}/{account}";



    //查询全省中介服务事项
    public static final String AGENT_SUBJECT_LIST = "agentSubject/list";

    //中介服务事项详情
    public static final String AGENT_SUBJECT_VIEW = "agentSubject/view/{code}";

    //发布一个中介服务事项数据
    public static final String AGENT_SUBJECT_PUBLISH = "agentSubject/publish";

    //修订一个中介服务事项数据
    public static final String AGENT_SUBJECT_MODIFY = "agentSubject/modify";

    //撤销中介服务事项数据
    public static final String AGENT_SUBJECT_UNDO = "agentSubject/undo/<code>";



    //采购项目发布
    public static final String PUR_PROJECT_PUBLISH = "purProject/publish";

    //采购项目修改
    public static final String PUR_PROJECT_UPDATEPROJECT = "purProject/updateProject/{projectCode}";

    //采购项目报名
    public static final String PUR_PROJECT_SIGNUP = "purProject/signUp/{projectCode}";

    //采购项目登记中选
    public static final String PUR_PROJECT_BID_RESULT = "purProject/bidResult/{projectCode}";



    //获取中介机构基本信息
    public static final String AGENT_ARCHIVES_LIST = "agentArchives/list";

    //获取中介机构基本信息
    public static final String AGENT_ARCHIVES_CHANGELOGLIST = "agentArchives/changeLogList";

    //获取中介机构资格信息
    public static final String AGENT_ARCHIVES_QUALIFICATION_LIST = "agentArchives/qualificationList";

    //获取中介机构业务受托人信息
    public static final String AGENT_ARCHIVES_BIZ_AUTHORIZED_LIST = "agentArchives/bizAuthorizedList";

    //获取中介机构从业人员信息
    public static final String AGENT_ARCHIVES_PRACTITIONER_LIST = "agentArchives/practitionerList";

    //获取中介机构服务信息
    public static final String AGENT_ACHIVES_SERVICE_LIST = "agentArchives/serviceList";

}
