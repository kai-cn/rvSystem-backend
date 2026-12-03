-- 序列对齐：数据装载后执行，避免主键冲突

SELECT setval('seq_gen_table', GREATEST((SELECT COALESCE(MAX("table_id"),0)+1 FROM "gen_table"), (SELECT last_value FROM "seq_gen_table")));
SELECT setval('seq_gen_table_column', GREATEST((SELECT COALESCE(MAX("column_id"),0)+1 FROM "gen_table_column"), (SELECT last_value FROM "seq_gen_table_column")));
SELECT setval('seq_sys_config', GREATEST((SELECT COALESCE(MAX("config_id"),0)+1 FROM "sys_config"), (SELECT last_value FROM "seq_sys_config")));
SELECT setval('seq_sys_dept', GREATEST((SELECT COALESCE(MAX("dept_id"),0)+1 FROM "sys_dept"), (SELECT last_value FROM "seq_sys_dept")));
SELECT setval('seq_sys_dict_data', GREATEST((SELECT COALESCE(MAX("dict_code"),0)+1 FROM "sys_dict_data"), (SELECT last_value FROM "seq_sys_dict_data")));
SELECT setval('seq_sys_dict_type', GREATEST((SELECT COALESCE(MAX("dict_id"),0)+1 FROM "sys_dict_type"), (SELECT last_value FROM "seq_sys_dict_type")));
SELECT setval('seq_sys_job', GREATEST((SELECT COALESCE(MAX("job_id"),0)+1 FROM "sys_job"), (SELECT last_value FROM "seq_sys_job")));
SELECT setval('seq_sys_job_log', GREATEST((SELECT COALESCE(MAX("job_log_id"),0)+1 FROM "sys_job_log"), (SELECT last_value FROM "seq_sys_job_log")));
SELECT setval('seq_sys_logininfor', GREATEST((SELECT COALESCE(MAX("info_id"),0)+1 FROM "sys_logininfor"), (SELECT last_value FROM "seq_sys_logininfor")));
SELECT setval('seq_sys_menu', GREATEST((SELECT COALESCE(MAX("menu_id"),0)+1 FROM "sys_menu"), (SELECT last_value FROM "seq_sys_menu")));
SELECT setval('seq_sys_notice', GREATEST((SELECT COALESCE(MAX("notice_id"),0)+1 FROM "sys_notice"), (SELECT last_value FROM "seq_sys_notice")));
SELECT setval('seq_sys_oper_log', GREATEST((SELECT COALESCE(MAX("oper_id"),0)+1 FROM "sys_oper_log"), (SELECT last_value FROM "seq_sys_oper_log")));
SELECT setval('seq_sys_post', GREATEST((SELECT COALESCE(MAX("post_id"),0)+1 FROM "sys_post"), (SELECT last_value FROM "seq_sys_post")));
SELECT setval('seq_sys_role', GREATEST((SELECT COALESCE(MAX("role_id"),0)+1 FROM "sys_role"), (SELECT last_value FROM "seq_sys_role")));
SELECT setval('seq_sys_user', GREATEST((SELECT COALESCE(MAX("user_id"),0)+1 FROM "sys_user"), (SELECT last_value FROM "seq_sys_user")));
