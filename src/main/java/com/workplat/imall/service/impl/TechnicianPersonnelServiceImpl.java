package com.workplat.imall.service.impl;

import com.workplat.imall.dao.TechnicianPersonnelDao;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.TechnicianPersonnel;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.TechnicianPersonnelService;
import com.workplat.imall.utils.Convert;
import com.workplat.imall.vo.TechnicianPersonnelVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

import static com.workplat.imall.utils.Convert.convertToAttachmentStr;

@Service
@Transactional(rollbackFor = Exception.class)
public class TechnicianPersonnelServiceImpl implements TechnicianPersonnelService {


    @Autowired
    private AgencyService agencyService;

    @Autowired
    private TechnicianPersonnelDao techPersonnelDao;


    /**
     * 保存填写的信息
     *
     * @param technicianPersonnelVO
     */
    @Override
    public void save(TechnicianPersonnelVO technicianPersonnelVO) {
        TechnicianPersonnel technicianPersonnel = Convert.convertTechPersonnelDao(technicianPersonnelVO);
        AgencyBase agencyBase = agencyService.findById(technicianPersonnelVO.getAgencyId());
        technicianPersonnel.setAgencyBase(agencyBase);
        String attachmentStr = convertToAttachmentStr(technicianPersonnelVO.getAttachmentVOList());
        technicianPersonnel.setAttachments(attachmentStr);
        technicianPersonnel.setCreateDate(new Date());
        techPersonnelDao.save(technicianPersonnel);
    }


    /**
     * 更新授权人信息
     *
     * @param technicianPersonnelVO
     */
    @Override
    public void update(TechnicianPersonnelVO technicianPersonnelVO) throws Exception {
        try {
            TechnicianPersonnel technicianPersonnel = techPersonnelDao.findLoad(technicianPersonnelVO.getId());
            BeanUtils.copyProperties(technicianPersonnelVO, technicianPersonnel);
            String attachmentStr = convertToAttachmentStr(technicianPersonnelVO.getAttachmentVOList());
            technicianPersonnel.setAttachments(attachmentStr);
            techPersonnelDao.update(technicianPersonnel);
        } catch (Exception e) {
            throw new Exception("更新授权人信息失败！");
        }

    }

    /**
     * 逻辑删除授权人信息
     *
     * @param technicianPersonnelVO
     */
    @Override
    public void delete(TechnicianPersonnelVO technicianPersonnelVO) throws Exception {
        TechnicianPersonnel technicianPersonnel = techPersonnelDao.findLoad(technicianPersonnelVO.getId());
        technicianPersonnel.setDeleted(true);
        try {
            techPersonnelDao.update(technicianPersonnel);
        } catch (Exception e) {
            throw new Exception("删除授权人信息失败！");
        }
    }

    @Override
    public void delete(TechnicianPersonnel technicianPersonnel) {
        technicianPersonnel.setDeleted(true);
        try {
            techPersonnelDao.update(technicianPersonnel);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
