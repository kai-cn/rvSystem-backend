package com.workplat.approval.entity;

import javax.persistence.*;
import java.util.Date;

/**
 * @Descrption:
 * @Author: zhanghui
 * @Data: 2018/2/1  15:58
 */
@Entity
@Table(name = "conf_work_calendar")
public class WorkCalendar extends BaseEntity {

    /**
     * 年份
     */
    private String year;

    /**
     * 月份
     */
    private String month;

    /**
     * 日期
     */
    private String date;

    /**
     * 创建日期
     */
    private Date createTime;


    @Column(name = "vacation_year")
    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }

    @Column(name = "vacation_date")
    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "createTime")
    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    @Column(name = "vacation_month")
    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }
}
