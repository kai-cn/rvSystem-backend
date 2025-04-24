package com.workplat.imall.dao;

import com.google.common.collect.Lists;
import com.workplat.approval.dao.BaseDao;
import com.workplat.imall.entity.Qualification;
import com.workplat.imall.vo.QualificationVO;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class QualificationCategoryDao extends BaseDao<Qualification> {

    public String maxLevelCode(){
        String sql ="select TO_NUMBER(max(substr(level_code,-4))) " +
                "from imall_qualification_info " +
                "where is_delete = '0'";
        Object object = em.createNativeQuery(sql).getSingleResult();
        return object!=null?String.valueOf(object):null;
    }

    public List<QualificationVO> queryQualificationCategory(){
        String sql = "select\n" +
                "\tq.level_code as levelCode,\n" +
                "\tq.quality_name as qualityName,\n" +
                "\tq.catalog_image as catalogImage,\n" +
                "\tq.select_image as selectImage\n" +
                "from imall_qualification_info q\n" +
                "where q.id in\n" +
                "(SELECT iqi.id \n" +
                "\tFROM imall_qualification_info iqi\t\n" +
                "\tleft join imall_agency_item iai on iai.service_type_id=iqi.id\n" +
                "\tleft join imall_agency_qualify_info iaqi ON iqi.id = iaqi.QUALI_ID \n" +
                "\tleft join imall_agency_base_info iabi ON iabi.id = iaqi.agency_id \n" +
                "\tWHERE iqi.q_level = 0 \n" +
                "\tAND iqi.IS_DELETE = 0 \n" +
                "\tAND iabi.is_deleted = 0\n" +
                "\tand iai.isdelete=0\n" +
                "\tGROUP BY iqi.id \n" +
                "\tHAVING count( iaqi.id ) > 0\n" +
                ")";
        List list = em.createNativeQuery(sql).getResultList();
        List<QualificationVO> qualificationVOS = Lists.newArrayList();
        for(Object o : list){
            Object[] objs = (Object[]) o;
            QualificationVO qualificationVO = new QualificationVO();
            qualificationVO.setLevelCode(objs[0] == null ?"": objs[0].toString());
            qualificationVO.setQualityName(objs[1] == null ?"": objs[1].toString());
            qualificationVO.setCatalogImage(objs[2] == null ?"": objs[2].toString());
            qualificationVO.setSelectImage(objs[3] == null ?"": objs[3].toString());
            qualificationVOS.add(qualificationVO);
        }
        return qualificationVOS;
    }


}
