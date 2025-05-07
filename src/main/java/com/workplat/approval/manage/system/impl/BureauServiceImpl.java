package com.workplat.approval.manage.system.impl;

import com.google.common.collect.Maps;
import com.workplat.approval.entity.Bureau;
import com.workplat.approval.manage.system.BureauDao;
import com.workplat.approval.manage.system.BureauService;
import com.workplat.common.Page;
import com.workplat.convert.PlatBureauConvert;
import com.workplat.vo.bureau.PlatBureau;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ${DESCRIPTION}
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-14 16:21
 **/
@Service
@Transactional(rollbackFor = Exception.class)
public class BureauServiceImpl implements BureauService {

    @Resource
    private BureauDao bureauDao;
    @Autowired
    PlatBureauConvert platBureauConvert;

    @Autowired
//    @Qualifier(value = "primary_jdbcTemplate")
    private JdbcTemplate jdbcTemplate;

    @Override
    public String getBureauArea(String bureauCode) {
        Bureau bureau = bureauDao.findLoad(bureauCode);
        if (bureau != null) {
            return bureau.getParentId();
        } else {
            return null;
        }
    }

    @Override
    public List<Bureau> getBureaus() {
        return bureauDao.getBureaus();
    }

    @Override
    public List<Bureau> listBureau(Map<String, Object> params, Page<Bureau> page) {
        return bureauDao.queryForPage(page, params);
    }

    @Override
    public List<Bureau> listBureau(Map<String, Object> params) {
        return bureauDao.queryForList(params);
    }

    @Override
    public List<Bureau> listEnterBureaus(String areaCode) {
        //部门列表
        Map<String, Object> bureauParams = Maps.newHashMap();
        bureauParams.put("<>(updateSign)", "3");
        if (StringUtils.isNotBlank(areaCode)) {
            bureauParams.put("parentId", areaCode);
        }
        bureauParams.put("enterCenter", true);
        bureauParams.put("disabled", false);
        bureauParams.put("sort(sortId)", "asc");
        return bureauDao.queryForList(bureauParams);
    }

    @Override
    public List<Bureau> listEnterBureausAll(String areaCode) {
        //部门列表
        Map<String, Object> bureauParams = Maps.newHashMap();
        bureauParams.put("parentId", areaCode);
        bureauParams.put("disabled", false);
        bureauParams.put("sort(sortId)", "asc");
        return bureauDao.queryForList(bureauParams);
    }

    @Override
    public List<Bureau> listEnterBureausAll(String searchTitle, String areaCode) {
        //部门列表
        Map<String, Object> bureauParams = Maps.newHashMap();
        if(StringUtils.isNotBlank(searchTitle)){
            bureauParams.put("like(bureauShortName)","%"+searchTitle+"%");
        }
        bureauParams.put("sqlstring","id<>parentId");
        bureauParams.put("parentId", areaCode);
        bureauParams.put("disabled", false);
        bureauParams.put("sort(sortId)", "asc");
        return bureauDao.queryForList(bureauParams);
    }

    /**
     * 获取部门的根节点
     *
     * @return
     */
    @Override
    public List<Bureau> listRootBureau() {
        //获取部门信息
        Map<String, Object> params = new HashMap<>(16);
        params.put("sqlstring", "id=parentId");
        params.put("sort(sortId)", "asc");
        params.put("disabled", false);
        return bureauDao.queryForList(params);
    }

    @Override
    public List<Bureau> listRootBureau(String areaCode) {
        Map<String, Object> params = new HashMap<>(16);
        params.put("sqlstring", "id=parentId");
        params.put("sort(sortId)", "asc");
        params.put("id", areaCode);
        params.put("disabled", false);
        return bureauDao.queryForList(params);
    }

    @Override
    public int countBureau(Map<String, Object> params) {
        return bureauDao.queryForCount(params);
    }

    @Override
    public List<Bureau> getTaiCangBureaus() {
        return bureauDao.getTaiCangBureaus();
    }

    @Override
    public Map<String, String> getShaXiBureaus() {
        Map<String, Object> params = new HashMap<>(16);
        Map<String, String> result = new HashMap<>();
        params.put("not(id)", "320585SX");
        params.put("parentId", "320585SX");
        List<Bureau> bureaus = bureauDao.queryForList(params);
        bureaus.forEach(i -> {
            result.put(i.getId(), i.getBureauName());
        });
        return result;
    }

    @Override
    public List<Bureau> getBureaus(int curPage, int pageSize) {
        return bureauDao.getBureaus(curPage, pageSize);
    }

    @Override
    public List<Bureau> getTaiCangBureaus(int curPage, int pageSize) {
        return bureauDao.getTaiCangBureaus(curPage, pageSize);
    }

    @Override
    public Bureau loadById(String id) {
        return bureauDao.load(id);
    }

    @Override
    public Bureau findByBureauCode(String code) {
        return bureauDao.getBureauByBureauCode(code);
    }

    @Override
    public String loadNameByCode(String code, boolean shortName) {
        String name = "";
        Bureau bureau = findByBureauCode(code);
        if (bureau != null) {
            if (shortName) {
                name = bureau.getBureauShortName();
            } else {
                name = bureau.getBureauName();
            }
        }
        return name;
    }

    @Override
    public void addBureau(Bureau bureau) {
        bureauDao.save(bureau);
    }

    @Override
    public void updateBureau(Bureau bureau) {
        bureauDao.update(bureau);
    }

    @Override
    public List<Bureau> listById(String id) {
        Map<String, Object> params = new HashMap<>(16);

        //必要参数
        params.put("disabled", false);
        params.put("sort(sortId)", "asc");

        if (StringUtils.isNotBlank(id)) {
            params.put("sqlstring", "id<>parentId");
            params.put("parentId", id);
            params.put("enterCenter", true);
        } else {
            params.put("sqlstring", "id=parentId");
        }
        List<Bureau> bureaus = bureauDao.queryForList(params);
        return bureaus;
    }

    @Override
    public List<PlatBureau> findByList(String searchTitle, String areaCode) {
        Map<String, Object> params = Maps.newHashMap();
        params.put("parentId", areaCode);
        params.put("enterCenter", true);
        if (StringUtils.isNotBlank(searchTitle)) {
            params.put("like(bureauName)", "%" + searchTitle + "%");
        }
        baseSearchMap(params);
        List<Bureau> list = bureauDao.queryForList(params);
        return platBureauConvert.convert(list, PlatBureau.class);
    }

    @Override
    public List<PlatBureau> findShortByList(String searchTitle, String areaCode) {
        Map<String, Object> params = Maps.newHashMap();
        params.put("parentId", areaCode);
        params.put("enterCenter", true);
        params.put("sort(sortId)", "asc");
        if (StringUtils.isNotBlank(searchTitle)) {
            params.put("sqlstring", " ( bureauName like '%" + searchTitle + "%' or bureauShortName like '%" + searchTitle + "%')");
        }
        baseSearchMap(params);
        List<Bureau> list = bureauDao.queryForList(params);
        return platBureauConvert.convert(list, PlatBureau.class);
    }

    @Override
    public List<PlatBureau> findShortByListFromCatalog(String catalogCode) {
        List<Bureau> list = bureauDao.getBureausFromCatalog(catalogCode);
        return platBureauConvert.convert(list, PlatBureau.class);
    }

    @Override
    public PlatBureau findById(String id) {
        Bureau bureau = bureauDao.findLoad(id);
        return platBureauConvert.convert(bureau, PlatBureau.class);
    }

    @Override
    public Map<String, Object> findBureauMap() {
        //获取委办局信息
        Map<String, Object> params = new HashMap<>(16);
        params.put("enterCenter", true);
        List<Bureau> rootBureau = listRootBureau();
        List<Bureau> bureaus = listEnterBureaus("");
        Map<String, Object> bureauMaps = Maps.newLinkedHashMap();
        for (Bureau bureau : rootBureau) {
            if (bureau.getId().equals(bureau.getParentId())) {
                List<Bureau> b = new ArrayList<>();
                for (Bureau bur : bureaus) {
                    if (bureau.getId().equals(bur.getParentId())) {
                        b.add(bur);
                    }
                }
                bureauMaps.put(bureau.getBureauName(), b);
            }
        }
        return bureauMaps;
    }

    /**
     * 获取城乡镇下部门
     *
     * @return
     */
    @Override
    public Map<String, String> getCXZBureaus() {
        Map<String, Object> params = new HashMap<>(16);
        Map<String, String> result = new HashMap<>();
        params.put("not(id)", "320585CXZ");
        params.put("parentId", "320585CXZ");
        List<Bureau> bureaus = bureauDao.queryForList(params);
        bureaus.forEach(i -> {
            result.put(i.getId(), i.getBureauName());
        });
        return result;
    }

    private Map<String, Object> baseSearchMap(Map<String, Object> params) {
        params.put("disabled", false);
        params.put("sort(sortId)", "asc");
        return params;
    }

    @Override
    public List<Bureau> getBureausByCodeAndType(String bureauCode, String type) {
        if (StringUtils.isBlank(bureauCode)) {
            bureauCode = "320585";
        }
        Map<String, Object> params = new HashMap<>(16);
        // 包含子节点
        if ("1".equals(type)) {
            params.put("parentId", bureauCode);
        }
        // 不包含子节点
        else if ("2".equals(type)) {
            params.put("id", bureauCode);
        }
        // 默认不包含子节点
        else {
            params.put("id", bureauCode);
        }
        return bureauDao.queryForList(params);
    }

    @Override
    public List<Bureau> getAllTaiCangEvent() {
        Map<String, Object> params = new HashMap<>(16);
        return bureauDao.queryForList(params);
    }

    @Override
    public void delete(String id) {
        Bureau bureau = loadById(id);
        bureauDao.remove(bureau);
    }

    @Override
    public List<Bureau> getBureauById(String id) {
//        jdbcTemplate
        String sql = new String("select * from conf_bureau where IDORG='")+id+("'");
        List<Bureau> bureauList = jdbcTemplate.query(sql,new BeanPropertyRowMapper<>(Bureau.class));
        return bureauList;
    }

    @Override
    public Bureau getBureauByAgencyId(String agencyId) {
        //部门列表
        Map<String, Object> bureauParams = Maps.newHashMap();
        bureauParams.put("agencyId", agencyId);
        List<Bureau> bureauList = bureauDao.queryForList(bureauParams);
        if (!bureauList.isEmpty()) {
            return bureauList.get(0);
        }
        return null;
    }

}
