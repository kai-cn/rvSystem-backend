package com.workplat.approval.manage.system;


import com.workplat.approval.entity.Bureau;
import com.workplat.common.Page;
import com.workplat.vo.bureau.PlatBureau;

import java.util.List;
import java.util.Map;

/**
 * ${DESCRIPTION}
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-14 16:20
 **/
public interface BureauService {

    /**
     * 根据bureauCode获取bureauArea
     *
     * @param bureauCode
     * @return
     */
    String getBureauArea(String bureauCode);

    /**
     * 获取委办局列表
     *
     * @return
     */
    List<Bureau> getBureaus();

    /**
     * 部门列表（分页）
     *
     * @param params
     * @param page
     * @return
     */
    List<Bureau> listBureau(Map<String, Object> params, Page<Bureau> page);

    /**
     * 部门列表
     *
     * @param params
     * @return
     */
    List<Bureau> listBureau(Map<String, Object> params);

    /**
     * 根据区域代码获取部门列表
     *
     * @param areaCode 区域代码 320585
     * @return
     */
    List<Bureau> listEnterBureaus(String areaCode);

    List<Bureau> listEnterBureausAll(String areaCode);

    List<Bureau> listEnterBureausAll(String searchTitle,String areaCode);

    /**
     * 获取部门的根节点
     *
     * @return
     */
    List<Bureau> listRootBureau();

    List<Bureau> listRootBureau(String areaCode);

    /**
     * 部门总数
     *
     * @param params
     * @return
     */
    int countBureau(Map<String, Object> params);

    /**
     * 获取太仓市级委办局列表
     *
     * @return
     */
    List<Bureau> getTaiCangBureaus();

    /**
     * 获取沙溪镇下部门
     *
     * @return
     */
    Map<String, String> getShaXiBureaus();

    /**
     * 获取委办局列表（分页方法）
     *
     * @return
     */
    List<Bureau> getBureaus(int curPage, int pageSize);

    /**
     * 获取太仓市级委办局列表(分页方法)
     *
     * @param curPage
     * @param pageSize
     * @return
     */
    List<Bureau> getTaiCangBureaus(int curPage, int pageSize);

    Bureau loadById(String id);

    Bureau findByBureauCode(String code);

    /**
     * 获取委办局名称
     *
     * @param code
     * @param shortName 是否为简称
     * @return
     */
    String loadNameByCode(String code, boolean shortName);

    void addBureau(Bureau bureau);

    void updateBureau(Bureau bureau);

    /**
     * 根据id查询
     *
     * @param id
     * @return
     */
    List<Bureau> listById(String id);

    /**
     * 查询集合
     *
     * @param searchTitle
     * @param areaCode
     * @return
     */
    List<PlatBureau> findByList(String searchTitle, String areaCode);

    /**
     * 查询集合
     *
     * @param searchTitle
     * @param areaCode
     * @return
     */
    List<PlatBureau> findShortByList(String searchTitle, String areaCode);

    List<PlatBureau> findShortByListFromCatalog(String catalogCode);

    /**
     * 通过id查询部门
     *
     * @param id
     * @return
     */
    PlatBureau findById(String id);

    /**
     * 获取封装区域的部门列表信息
     * map - ('区域名称','部门集合')
     *
     * @return
     */
    Map<String, Object> findBureauMap();

    /**
     * 获取城乡镇下部门
     *
     * @return
     */
    Map<String, String> getCXZBureaus();

    /**
     * 获取部门代码下的所有部门
     *
     * @param bureauCode 部门编码
     * @param type       1|包含子部门，2|不包含子部门
     * @return
     */
    List<Bureau> getBureausByCodeAndType(String bureauCode, String type);

    /**
     * 查询整个太仓的办件事项
     *
     * @return
     */
    List<Bureau> getAllTaiCangEvent();


    /**
     * 删除功能
     */

    void  delete(String id);


    /**
     * 根据id获取Bureau
     */
    List<Bureau> getBureauById(String id);

    Bureau getBureauByAgencyId(String agencyId);

}
