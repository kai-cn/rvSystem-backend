package com.workplat.imall.utils.convert.projectmanage;

import com.workplat.imall.vo.projectmanage.FileVO;
import com.workplat.nosql.entity.FileEntity;
import org.springframework.beans.BeanUtils;

import java.util.Base64;

public class FileConvert {


    public static FileVO convertFileVO(FileEntity fileEntity) {
        FileVO fileVO = new FileVO();
        BeanUtils.copyProperties(fileEntity,fileVO);
        String base64Str = Base64.getEncoder().encodeToString(fileEntity.getContent());
        base64Str ="data:"+fileEntity.getFileType()+";base64,"+ base64Str;
        fileVO.setBase64Content(base64Str);
        return fileVO;
    }

    public static String convertBase64Str(FileEntity fileEntity) {
        String base64Str = Base64.getEncoder().encodeToString(fileEntity.getContent());
        base64Str ="data:"+fileEntity.getFileType()+";base64,"+ base64Str;
        return base64Str;
    }
}
