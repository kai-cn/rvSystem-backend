package com.workplat.project.entity.provinceApiEntity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Attachment {

    private String projectCode;

    private String attachmentType;

    private byte[] file;

}
