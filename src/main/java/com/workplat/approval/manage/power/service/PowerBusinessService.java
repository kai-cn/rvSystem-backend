package com.workplat.approval.manage.power.service;

import com.workplat.approval.bean.PowerBusinessBean;
import com.workplat.approval.entity.AnnexCheckPoint;
import com.workplat.approval.entity.PowerBusiness;
import com.workplat.approval.entity.PowerBusinessAnnex;
import com.workplat.common.Page;
import com.workplat.vo.power.PlatPowerBusiness;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * ${DESCRIPTION}
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-16 14:45
 **/
public interface PowerBusinessService {

    /**
     * 获取业务事项信息
     *
     * @param id
     * @return
     */
    PowerBusiness getPowerBusiness(String id);

    PowerBusiness getPowerBusinessByCode(String businessCode);

    /**
     * 修改业务信息
     *
     * @param powerBusiness
     */
    void update(PowerBusiness powerBusiness);

    /**
     * 添加业务事项
     *
     * @param powerBusiness
     */
    void save(PowerBusiness powerBusiness);

    List<PowerBusiness> queryForList(Map<String, Object> params);

    int queryForCount(Map<String, Object> params);

    List<PowerBusiness> queryListByItemId(String itemId);

    PowerBusiness loadById(String id);

    /**
     * 获取业务列表
     *
     * @param params
     * @param page
     * @return
     */
    List<PowerBusinessBean> powerBusinessList(Map<String, Object> params, Page page);


    int getPowerBusinessCount(Map<String, Object> params);

    /**
     * 获取常用业务列表
     *
     * @param params
     * @param page
     * @return
     */
    List<PowerBusinessBean> getCommonBusinessList(Map<String, Object> params, Page page);

    PowerBusiness loadPowerBusinessByCode(String businessCode);

    List<PowerBusiness> listPowerBusinessByPage(Page page, Map<String, Object> params);

    int countPowerBusinessByPage(Map<String, Object> params);

    /**
     * 根据部门id查询事项数
     *
     * @param deptid
     * @param searchTitle
     * @return
     */
    int countPowerBusinessByDeptId(String deptid, String searchTitle);

    /**
     * 获取审查要点集合
     *
     * @param params
     * @return
     */
    List<PowerBusinessAnnex> listPowerBusinessAnnex(Map<String, Object> params);

    /**
     * 查询示例图片
     *
     * @param id
     * @return
     */
    PowerBusinessAnnex loadPowerBusinessAnnex(String id);

    /**
     * 添加示例图片
     *
     * @param sample
     */
    void addPowerBusinessAnnex(PowerBusinessAnnex sample);

    /**
     * 删除示例图片
     *
     * @param id
     */
    void deletePowerBusinessAnnex(String id);

    /**
     * 添加审查要点
     *
     * @param point
     */
    void addAnnexCheckPoint(AnnexCheckPoint point);

    /**
     * 删除审查要点
     *
     * @param id
     */
    void deleteAnnexCheckPoint(String id);

    /**
     * 列表
     *
     * @param itemid
     * @return
     */
    List<PlatPowerBusiness> listPowerBusinessByItemid(String itemid);

    /**
     * 根据部门获取事项列表
     *
     * @param bureauCode
     * @return
     */
    List<PlatPowerBusiness> listPowerBusinessByBureauCode(String bureauCode);

    /**
     * 根据事项名称查询列表
     *
     * @param businessName
     * @return
     */
    List<PlatPowerBusiness> pagePowerBusinessByName(Page page, String businessName, List<String> bureauParams);

    /**
     * 获取业务信息
     *
     * @param id
     * @return
     */
    PlatPowerBusiness findById(String id);

    /**
     * 查询消防的事项名称
     */

    List<PowerBusiness> firePowerBusiness();

    /**
     * 判断权力下是否存在此业务
     *
     * @param businessCode
     * @param powerItemId
     * @return
     */
    boolean hasPowerBusiness(String businessCode, String powerItemId);

    PowerBusiness getPowerItemByName(Map<String, Object> paramMap);

    /**
     * 获取部门下办过件的事项名称（去重）
     *
     * @param bureauCode
     * @return
     */
    List<String> findYwNameByBureauCode(String bureauCode);

    /**
     * 合并所有pdf文件
     *
     * @param blank 空白表格打印的数据，key为文件Id，Value为打印张数
     * @return
     */
    String exportBlankTable(Map<String, Integer> blank, HttpServletResponse response);

    /**
     * 样表预览
     *
     * @param exampleGuid url
     * @return
     */
    Map<String, String> getExampleView(String exampleGuid);

    List<PowerBusiness> findByids(List<String> list);
}
