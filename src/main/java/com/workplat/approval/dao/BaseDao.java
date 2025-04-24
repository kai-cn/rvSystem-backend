package com.workplat.approval.dao;

import com.workplat.common.Page;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.persistence.*;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;

/**
 * DAO基类
 *
 * @author 张辉     E-mail:zhanghui@workplat.com
 * @version v1.0
 * @package com.workplat.base.dao
 * @className BaseDao
 * @date 2016年5月16日 下午4:46:40
 * @description:
 */

@SuppressWarnings("unchecked")
public class BaseDao<T> {

    protected Logger log = LoggerFactory.getLogger(BaseDao.class);

    protected Class<T> entityClass;

    public BaseDao() {
        this.entityClass = (Class<T>) ((ParameterizedType) getClass()
                .getGenericSuperclass()).getActualTypeArguments()[0];
    }

    public BaseDao(final Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    public Class<T> getEntityClass() {
        return entityClass;
    }

    public void setEntityClass(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    @PersistenceContext(unitName = "plat-persistence")
    protected EntityManager em;

    public void save(T entity) {
        em.persist(entity);
        /*log.info("BaseDao添加实体" + entity);*/
        em.flush();
    }


    @Deprecated
    public <PK> T load(PK guid) {
        if (guid == null) {
            return null;
        }
        T entity = (T) em.getReference(entityClass, guid);
        return entity;
    }

    public <PK> T findLoad(PK guid) {
        if (guid == null) {
            return null;
        }
        T entity = (T) em.find(entityClass, guid);
        return entity;
    }

    public void update(T entity) {
        T result = em.merge(entity);
        em.flush();
        /*log.info("BaseDao批量更新实体:" + result);*/
    }

    /**
     * 批量更新数据
     * @param list 集合
     */
    public void updateList(List<T> list) {
        if(CollectionUtils.isNotEmpty(list))
        {

            for (int i = 0; i < list.size(); i++) {
                T result = em.merge(list.get(i));
                if (i % 1000 == 0) {
                    em.flush();
                }
            }
            em.flush();
            em.clear();
        }
        /*log.info("BaseDao更新实体:" + result);*/
    }

    public T merge(T entity) {
        T result = em.merge(entity);
        em.flush();
        /*log.info("BaseDao更新实体:" + result);*/
        return result;
    }

    public void remove(T entity) {
        em.remove(entity);
        /*log.info("BaseDao删除实体" + entity);*/
    }

    protected Long count(String qlString, Object... values) {
        TypedQuery<Long> countQuery = em.createQuery(qlString, Long.class);
        setParametersToQuery(countQuery, values);
        return countQuery.getSingleResult();
    }

    protected Long count(String qlString, Map<String, Object> paramValues) {
        TypedQuery<Long> countQuery = em.createQuery(qlString, Long.class);
        setParametersToQuery(countQuery, paramValues);
        return countQuery.getSingleResult();
    }

    protected T findOne(String qlString, Object... values) {
        TypedQuery<T> query = em.createQuery(qlString, entityClass);
        setParametersToQuery(query, values);
        try {
            return query.getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    protected T findOne(String qlString, Map<String, Object> paramValues) {
        TypedQuery<T> query = em.createQuery(qlString, entityClass);
        setQueryParams(query, paramValues);
        return query.getSingleResult();
    }

    protected List<T> findList(String qlString, Object... values) {
        TypedQuery<T> query = em.createQuery(qlString, entityClass);
        setParametersToQuery(query, values);
        return query.getResultList();
    }

    protected <X> List<X> findList(String qlString, Class<X> retType,
                                   Object... values) {
        TypedQuery<X> query = em.createQuery(qlString, retType);
        setParametersToQuery(query, values);
        return query.getResultList();
    }

    private void setParametersToQuery(Query query, Object... values) {
        for (int i = 1; i <= values.length; i++) {
            query.setParameter(i, values[i - 1]);
        }
    }

    public Query setQueryParams(Query query, Object queryParams) {
        if (queryParams != null) {
            if (queryParams instanceof Object[]) {
                Object[] params = (Object[]) queryParams;
                if (params.length > 0) {
                    for (int i = 0; i < params.length; i++) {
                        query.setParameter(i + 1, params[i]);
                    }
                }
            } else if (queryParams instanceof Map) {
                Map<String, ?> params = (Map<String, ?>) queryParams;
                Iterator<String> it = params.keySet().iterator();
                while (it.hasNext()) {
                    String key = it.next();
                    query.setParameter(key, params.get(key));
                }
            }
        }
        return query;
    }

    public List<T> queryForPage(String sql, Page<T> page, Map<String, Object> params) {
        StringBuffer hql = new StringBuffer(sql);
        Map<String, Object> paramMap = getParamMap(params);
        Object[] object = getSqlParams(paramMap);
        hql.append(object[0]);
        Map<String, Object> finalParams = (Map<String, Object>) object[1];
        Map<String, Object> sortMap = getSortMap(params);
        boolean first = true;
        for (String key : sortMap.keySet()) {
            if (first) {
                hql.append(" order by");
                hql.append(" " + key + " " + sortMap.get(key));
                first = false;
            } else {
                hql.append("," + key + " " + sortMap.get(key));
            }
        }
        Query query = em.createQuery(hql.toString());
        for (String key : finalParams.keySet()) {
            Object value = finalParams.get(key);
            query.setParameter(key, value);
        }
        if (page == null) {
            return query.getResultList();
        } else {
            return query.setFirstResult((page.getCurPage() - 1) * page.getPer()).setMaxResults(page.getPer()).getResultList();
        }
    }

    public List<T> queryForPage(Page<T> page, Map<String, Object> params) {
        Type genType = getClass().getGenericSuperclass();
        Type[] param = ((ParameterizedType) genType).getActualTypeArguments();
        String className = ((Class<?>) param[0]).getSimpleName();
        StringBuffer hql = new StringBuffer("from " + className + " t1 where 1=1");
        return queryForPage(hql.toString(), page, params);
    }

    public List<T> queryForList(String sql, Map<String, Object> params) {
        return queryForPage(sql, null, params);
    }

    public List<T> queryForList(Map<String, Object> params) {
        Type genType = getClass().getGenericSuperclass();
        Type[] param = ((ParameterizedType) genType).getActualTypeArguments();
        String className = ((Class<?>) param[0]).getSimpleName();
        StringBuffer hql = new StringBuffer("from " + className + " t1 where 1=1");
        return queryForList(hql.toString(), params);
    }

    public int queryForCount(String sql, Map<String, Object> params) {
        StringBuffer hql = new StringBuffer(sql);
        Map<String, Object> paramMap = getParamMap(params);
        Object[] object = getSqlParams(paramMap);
        hql.append(object[0]);
        Map<String, Object> finalParams = (Map<String, Object>) object[1];
        Query query = em.createQuery(hql.toString());
        for (String key : finalParams.keySet()) {
            Object value = finalParams.get(key);
            query.setParameter(key, value);
        }
        Object obj = query.getSingleResult();
        return Integer.valueOf(obj.toString());
    }

    public int queryForCount(Map<String, Object> params) {
        Type genType = getClass().getGenericSuperclass();
        Type[] param = ((ParameterizedType) genType).getActualTypeArguments();
        String className = ((Class<?>) param[0]).getSimpleName();
        StringBuffer hql = new StringBuffer("select count(*) from " + className + " t1 where 1=1");
        return queryForCount(hql.toString(), params);
    }

    private Object[] getSqlParams(Map<String, Object> paramMap) {
        Object[] obj = new Object[2];
        int i = 0;
        StringBuffer hql = new StringBuffer();
        Map<String, Object> finalParams = new HashMap<String, Object>();
        for (String key : paramMap.keySet()) {
            boolean needSet = true;
            String paramString = "param" + (i++);
            if (key.toLowerCase().startsWith("like(")) {//like
                String key_ = key.substring(5, key.length() - 1);
                hql.append(" and " + key_ + " like:" + paramString);
            } else if (key.toLowerCase().startsWith("!like(")) {//!like
                String key_ = key.substring(6, key.length() - 1);
                hql.append(" and " + key_ + " not like:" + paramString);
            } else if (key.toLowerCase().startsWith("in(")) {//in
                String key_ = key.substring(3, key.length() - 1);
                hql.append(" and " + key_ + " in (:" + paramString + ")");
            } else if (key.toLowerCase().startsWith("notin(")) {//in
                String key_ = key.substring(6, key.length() - 1);
                hql.append(" and " + key_ + " not in (:" + paramString + ")");
            } else if (key.toLowerCase().startsWith("orin(")) {//in
                String key_ = key.substring(5, key.length() - 1);
                hql.append(" or " + key_ + " in (:" + paramString + ")");
            } else if (key.toLowerCase().startsWith(">(")) {
                String key_ = key.substring(2, key.length() - 1);
                hql.append(" and " + key_ + " >:" + paramString + "");
            } else if (key.toLowerCase().startsWith(">=(")) {
                String key_ = key.substring(3, key.length() - 1);
                hql.append(" and " + key_ + " >=:" + paramString + "");
            } else if (key.toLowerCase().startsWith("<(")) {
                String key_ = key.substring(2, key.length() - 1);
                hql.append(" and " + key_ + " <:" + paramString + "");
            } else if (key.toLowerCase().startsWith("<=(")) {
                String key_ = key.substring(3, key.length() - 1);
                hql.append(" and " + key_ + " <=:" + paramString + "");
            } else if (key.toLowerCase().startsWith("<>(")) {
                String key_ = key.substring(3, key.length() - 1);
                hql.append(" and " + key_ + " <>:" + paramString + "");
            } else if (key.toLowerCase().startsWith("null(")) {
                String key_ = key.substring(5, key.length() - 1);
                hql.append(" and " + key_ + " IS NULL");
                needSet = false;
            } else if (key.toLowerCase().startsWith("notnull(")) {
                String key_ = key.substring(8, key.length() - 1);
                hql.append(" and " + key_ + " IS NOT NULL");
                needSet = false;
            } else if (key.toLowerCase().equals("sqlstring")) {
                hql.append(" and " + paramMap.get(key));
                needSet = false;
            } else if (key.toLowerCase().equals("sqlorstring")) {
                hql.append(" or " + paramMap.get(key));
                needSet = false;
            } else {//=
                hql.append(" and " + key + " =:" + paramString);
            }
            if (needSet) {
                finalParams.put(paramString, paramMap.get(key));
            }
        }
        obj[0] = hql.toString();
        obj[1] = finalParams;
        return obj;
    }

    private Map<String, Object>  getSortMap(Map<String, Object> params) {
        Map<String, Object> map = new LinkedHashMap<>(16);
        for (Map.Entry<String, Object> entey : params.entrySet()) {
            if (entey.getKey().toLowerCase().startsWith("sort(")) {
                String key_ = entey.getKey().substring(5, entey.getKey().length() - 1);
                map.put(key_, params.get(entey.getKey()));
            }
        }
        return map;
    }

    private Map<String, Object> getParamMap(Map<String, Object> params) {
        Map<String, Object> map = new HashMap<String, Object>();
        for (String key : params.keySet()) {
            if (!key.toLowerCase().startsWith("sort(")) {
                map.put(key, params.get(key));
            }
        }
        return map;
    }

    public List<T> queryForPage(Page<T> page, String sql) {
        Query query = em.createNativeQuery(sql, entityClass);
        if (page == null) {
            return query.getResultList();
        } else {
            return query.setFirstResult((page.getCurPage() - 1) * page.getPer()).setMaxResults(page.getPer()).getResultList();
        }
    }

    public int queryForCount(String sql) {
        Query query = em.createNativeQuery(sql);
        Object obj = query.getSingleResult();
        return Integer.valueOf(obj.toString());
    }

    public Page<T> queryForPage(String sql, Page page){
        page.setResultList(queryForPage(page,sql));
        String countSql = "select count(*) from (" + sql + ") k";
        page.page(queryForCount(countSql));
        return page;
    }

}