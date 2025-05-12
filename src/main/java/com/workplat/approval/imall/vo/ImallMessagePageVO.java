package com.workplat.approval.imall.vo;

import com.workplat.common.Page;

public class ImallMessagePageVO extends Page {

    /**
     * 接收者
     */
    private String receiverId;

    /**
     * 消息内容
     */
    private String content;


    private int perPage;

    public int getPerPage() {
        return perPage;
    }

    public void setPerPage(int perPage) {
        this.perPage = perPage;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
