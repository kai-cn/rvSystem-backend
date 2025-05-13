package com.workplat.imall.vo.notice;

import com.workplat.imall.entity.ImallNotice;
import lombok.Data;

/**
 * @Author: zhukai
 * @Date: 2025/05/13/16:11
 * @Description:
 */
@Data
public class ImallNoticeVo {
   private String bureauId;
   private String noticeType;
   private String noticeTypeName;
   private String title;
   private String content;

   private String noticeId;
   private String fileId;
   private String fileIds;
}
