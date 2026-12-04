-- 普通索引：由 ora2og.py 自动生成（已剔除主键/唯一约束隐含索引与 LOB 索引）

CREATE INDEX "project_public_id" ON "imall_project_invite" ("project_public_id");
CREATE INDEX "idx_qrtz_ft_inst_job_req_rcvry" ON "qrtz_fired_triggers" ("sched_name", "instance_name", "requests_recovery");
CREATE INDEX "idx_qrtz_ft_jg" ON "qrtz_fired_triggers" ("sched_name", "job_group");
CREATE INDEX "idx_qrtz_ft_j_g" ON "qrtz_fired_triggers" ("sched_name", "job_name", "job_group");
CREATE INDEX "idx_qrtz_ft_tg" ON "qrtz_fired_triggers" ("sched_name", "trigger_group");
CREATE INDEX "idx_qrtz_ft_trig_inst_name" ON "qrtz_fired_triggers" ("sched_name", "instance_name");
CREATE INDEX "idx_qrtz_ft_t_g" ON "qrtz_fired_triggers" ("sched_name", "trigger_name", "trigger_group");
CREATE INDEX "idx_qrtz_j_grp" ON "qrtz_job_details" ("sched_name", "job_group");
CREATE INDEX "idx_qrtz_j_req_recovery" ON "qrtz_job_details" ("sched_name", "requests_recovery");
CREATE INDEX "idx_qrtz_t_c" ON "qrtz_triggers" ("sched_name", "calendar_name");
CREATE INDEX "idx_qrtz_t_g" ON "qrtz_triggers" ("sched_name", "trigger_group");
CREATE INDEX "idx_qrtz_t_j" ON "qrtz_triggers" ("sched_name", "job_name", "job_group");
CREATE INDEX "idx_qrtz_t_jg" ON "qrtz_triggers" ("sched_name", "job_group");
CREATE INDEX "idx_qrtz_t_next_fire_time" ON "qrtz_triggers" ("sched_name", "next_fire_time");
CREATE INDEX "idx_qrtz_t_nft_misfire" ON "qrtz_triggers" ("sched_name", "misfire_instr", "next_fire_time");
CREATE INDEX "idx_qrtz_t_nft_st" ON "qrtz_triggers" ("sched_name", "trigger_state", "next_fire_time");
CREATE INDEX "idx_qrtz_t_nft_st_misfire" ON "qrtz_triggers" ("sched_name", "misfire_instr", "next_fire_time", "trigger_state");
CREATE INDEX "idx_qrtz_t_nft_st_misfire_grp" ON "qrtz_triggers" ("sched_name", "misfire_instr", "next_fire_time", "trigger_group", "trigger_state");
CREATE INDEX "idx_qrtz_t_n_g_state" ON "qrtz_triggers" ("sched_name", "trigger_group", "trigger_state");
CREATE INDEX "idx_qrtz_t_n_state" ON "qrtz_triggers" ("sched_name", "trigger_name", "trigger_group", "trigger_state");
CREATE INDEX "idx_qrtz_t_state" ON "qrtz_triggers" ("sched_name", "trigger_state");
CREATE UNIQUE INDEX "sys_dict_type_index1" ON "sys_dict_type" ("dict_type");
CREATE INDEX "idx_sys_logininfor_lt" ON "sys_logininfor" ("login_time");
CREATE INDEX "idx_sys_logininfor_s" ON "sys_logininfor" ("status");
CREATE INDEX "idx_sys_oper_log_bt" ON "sys_oper_log" ("business_type");
CREATE INDEX "idx_sys_oper_log_ot" ON "sys_oper_log" ("oper_time");
CREATE INDEX "idx_sys_oper_log_s" ON "sys_oper_log" ("status");
