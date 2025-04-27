package com.workplat.approval.imall.security;

public interface JxAuthenticateConstant {

    String BASE_URL =  "https://gftjis.jxzwfww.gov.cn/jisgft";
    Object TYPE_JIGOU = "0";
    String API_CODE_SUCCESS = "000000";

    interface app{
        String APPMARK = "srsyszjcsfw";
        String APPUUID = "o6DFovxeIzKo";
        String APPWORD = "PzIgtnYjeele3O8Y";
    }

    String INTERFACE_URL = BASE_URL + "/sso/interface.do";

    interface serviceName {
        String TICKET_VALIDATE = "ticketValidate";
        String FIND_USER_BY_TOKEN = "findUserByToken";
        String FIND_OUTSIDE_USER_BY_TOKEN = "findOutsideUserByToken";
        String FIND_CORPORATION_BY_TOKEN = "findCorporationByToken";
        String GENERATE_TICKET = "generateTicket";
        String GET_TOKENBY_REFRESHTOKEN = "getTokenbyRefreshtoken";
        String FIND_COUSER_BY_TOKEN = "findCorUserByToken";
    }
}
