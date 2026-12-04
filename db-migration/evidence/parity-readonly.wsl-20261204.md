# 双库接口一致性报告

- Oracle 基线：`http://127.0.0.1:8091`
- openGauss 目标：`http://127.0.0.1:8092`
- 生成时间：2026-12-04 17:04:40

**用例 45 个，通过 45，失败 0**

| 结果 | 用例 | 状态码 A/B | 差异数 |
|---|---|---|---|
| ✅ | getInfo 当前用户信息 | 200/200 | 0 |
| ✅ | getRouters 动态路由 | 200/200 | 0 |
| ✅ | system/user/list 用户列表 | 200/200 | 0 |
| ✅ | system/user/list 按状态过滤 | 200/200 | 0 |
| ✅ | system/user/list 按部门过滤 | 200/200 | 0 |
| ✅ | system/user/1 用户详情 | 200/200 | 0 |
| ✅ | system/role/list 角色列表 | 200/200 | 0 |
| ✅ | system/menu/list 菜单列表 | 200/200 | 0 |
| ✅ | system/dept/list 部门列表 | 200/200 | 0 |
| ✅ | system/post/list 岗位列表 | 200/200 | 0 |
| ✅ | system/dict/type/list 字典类型 | 200/200 | 0 |
| ✅ | system/dict/data/list 字典数据 | 200/200 | 0 |
| ✅ | system/dict/data/type/sys_normal_disable | 200/200 | 0 |
| ✅ | system/config/list 参数列表 | 200/200 | 0 |
| ✅ | system/notice/list 公告列表 | 200/200 | 0 |
| ✅ | system/menu/treeselect 菜单树 | 200/200 | 0 |
| ✅ | system/role/optionselect 角色下拉 | 200/200 | 0 |
| ✅ | system/post/optionselect 岗位下拉 | 200/200 | 0 |
| ✅ | system/user/deptTree 部门树 | 200/200 | 0 |
| ✅ | system/menu/roleMenuTreeselect 角色菜单 | 200/200 | 0 |
| ✅ | system/role/deptTree 角色部门树 | 200/200 | 0 |
| ✅ | monitor/job/list 定时任务 | 200/200 | 0 |
| ✅ | monitor/operlog/list 操作日志 | 200/200 | 0 |
| ✅ | monitor/logininfor/list 登录日志 | 200/200 | 0 |
| ✅ | tool/gen/list 代码生成表 | 200/200 | 0 |
| ✅ | tool/gen/db/list 数据库表 | 200/200 | 0 |
| ✅ | api/imall/notice/type/map 公告类型 | 200/200 | 0 |
| ✅ | api/imall/notice/bureauMap 公告部门 | 200/200 | 0 |
| ✅ | api/agencyItem/list 机构条目列表 | 200/200 | 0 |
| ✅ | api/imall/project/manage/query/criteria 项目查询 | 200/200 | 0 |
| ✅ | api/imall/project/manage/draft/list 草稿列表 | 200/200 | 0 |
| ✅ | api/imall/message/list 站内信列表 | 200/200 | 0 |
| ✅ | api/imall/message/unread/count 未读数 | 200/200 | 0 |
| ✅ | api/imall/notic/business/close 业务关闭 | 200/200 | 0 |
| ✅ | api/imall/noticys/business/complete 业务完成 | 200/200 | 0 |
| ✅ | api/imall/noticys/business/inprocess 业务处理中 | 200/200 | 0 |
| ✅ | api/agency/statistics 机构统计 | 200/200 | 0 |
| ✅ | api/agency/show/pageInfo 机构分页 | 200/200 | 0 |
| ✅ | api/contract/manage/query 合同查询 | 200/200 | 0 |
| ✅ | api/qualifications/tree/data 资质树 | 200/200 | 0 |
| ✅ | api/qualifications/tab 资质标签 | 200/200 | 0 |
| ✅ | api/itemControl/local/service 本地服务目录 | 200/200 | 0 |
| ✅ | api/imall/index/projectOperation 项目操作 | 200/200 | 0 |
| ✅ | api/imall/project/manage/index 项目管理首页 | 200/200 | 0 |
| ✅ | api/imall/project/manage/my/projectPublic 我的项目 | 200/200 | 0 |
