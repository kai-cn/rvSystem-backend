-- 表结构：由 ora2og.py 自动生成

CREATE TABLE "agency_evalaute_metadata" (
  "id" varchar2(128) NOT NULL,
  "create_by" varchar2(1020),
  "create_time" timestamp(6),
  "is_deleted" numeric(1),
  "describe" varchar2(1020),
  "evaluate_type" varchar2(1020),
  "quota_name" varchar2(1020),
  "score" numeric(10),
  "update_time" timestamp(6),
  "sort" numeric NOT NULL DEFAULT 9999
);

CREATE TABLE "agency_theme_catalog" (
  "id" varchar2(128) NOT NULL,
  "catalog_name" varchar2(1020),
  "create_by" varchar2(1020),
  "create_time" timestamp(6),
  "is_deleted" numeric(1),
  "describe" varchar2(1020),
  "update_time" timestamp(6)
);

CREATE TABLE "agency_theme_catalog_item" (
  "id" varchar2(128) NOT NULL,
  "create_by" varchar2(1020),
  "create_time" timestamp(6),
  "is_deleted" numeric(1),
  "update_time" timestamp(6),
  "agency_id" varchar2(128),
  "catalog_id" varchar2(128)
);

CREATE TABLE "api_log" (
  "id" varchar2(128) NOT NULL,
  "api_type" varchar2(4),
  "create_datetime" timestamp(6),
  "data_string" clob,
  "key_value" varchar2(1020),
  "params" varchar2(1020),
  "resend_result_type" varchar2(4),
  "result_type" varchar2(4),
  "return_string" clob,
  "api_send_id" varchar2(128),
  "resend_log" varchar2(128)
);

CREATE TABLE "api_reset_logger" (
  "id" varchar2(128) NOT NULL,
  "api_address" varchar2(1020),
  "api_method" varchar2(1020),
  "create_dtm" timestamp(6),
  "exception_msg" varchar2(1020),
  "instance_id" varchar2(1020),
  "request_data" varchar2(8000)
);

CREATE TABLE "api_send" (
  "id" varchar2(128) NOT NULL,
  "api_desc" varchar2(1020),
  "api_id" varchar2(128),
  "api_name" varchar2(1020),
  "api_type" numeric(10),
  "create_datetime" timestamp(6),
  "method" varchar2(1020),
  "need_log" numeric(1),
  "request_type" numeric(10),
  "url" varchar2(2000),
  "is_valid" numeric(1),
  "version" numeric(10)
);

CREATE TABLE "appoint_person" (
  "id" varchar2(128) NOT NULL,
  "address" varchar2(1020),
  "create_dtm" timestamp(6),
  "id_card" varchar2(1020),
  "name" varchar2(1020),
  "area_code" varchar2(1020),
  "exception_code_reason" varchar2(1020),
  "level_data" varchar2(1020),
  "phone" varchar2(1020)
);

CREATE TABLE "approval_supply_file" (
  "id" varchar2(128) NOT NULL,
  "createtime" timestamp(6),
  "fileid" varchar2(1020),
  "filename" varchar2(1020),
  "filetype" varchar2(1020),
  "material_id" varchar2(128)
);

CREATE TABLE "approval_supply_material" (
  "id" varchar2(128) NOT NULL,
  "createtime" timestamp(6),
  "is_deleted" numeric(1),
  "feedback" varchar2(1020),
  "instanceid" varchar2(1020),
  "personid" varchar2(1020),
  "personname" varchar2(1020)
);

CREATE TABLE "app_client_version" (
  "id" varchar2(128) NOT NULL,
  "app_type" varchar2(1020),
  "app_key" varchar2(1020),
  "client_url" varchar2(1020),
  "client_version" varchar2(1020),
  "create_date" timestamp(6),
  "version_des" varchar2(1020)
);

CREATE TABLE "app_evaluation" (
  "id" varchar2(128) NOT NULL,
  "createtime" timestamp(6),
  "remark" varchar2(1020),
  "userid" varchar2(1020),
  "userlevel" varchar2(1020)
);

CREATE TABLE "app_motto" (
  "id" varchar2(128) NOT NULL,
  "content" varchar2(1020),
  "createtime" timestamp(6),
  "iseffective" varchar2(1020),
  "title" varchar2(1020),
  "type" varchar2(1020),
  "userid" varchar2(1020)
);

CREATE TABLE "archives_record_info" (
  "id" varchar2(128) NOT NULL,
  "createtime" timestamp(6),
  "declareid" varchar2(1020),
  "deleted" numeric(1),
  "message" varchar2(1020),
  "projectcode" varchar2(1020),
  "status" varchar2(1020),
  "type" varchar2(1020)
);

CREATE TABLE "bank_staff_info" (
  "id" varchar2(128) NOT NULL,
  "bank_id" varchar2(1020),
  "content_info" clob,
  "created_time" timestamp(6),
  "is_deleted" numeric(1),
  "infotype" varchar2(1020),
  "name" varchar2(1020),
  "telephone" varchar2(1020)
);

CREATE TABLE "baseinfo_directory" (
  "id" varchar2(128) NOT NULL,
  "baseinfo_id" varchar2(1020),
  "material_id" varchar2(128)
);

CREATE TABLE "bn_dict_matter_class" (
  "iddict_matter_class" varchar2(1020) NOT NULL,
  "class_name" varchar2(1020),
  "class_short_name" varchar2(1020),
  "icon" blob,
  "no" varchar2(1020),
  "idparentdict_matter_class" varchar2(1020),
  "ord" numeric(10),
  "state" varchar2(1020)
);

CREATE TABLE "cabinet_person" (
  "id" varchar2(128) NOT NULL,
  "person_card_no" varchar2(1020),
  "person_name" varchar2(1020),
  "person_phone" varchar2(1020),
  "user_id" varchar2(1020),
  "wx_user_id" varchar2(1020)
);

CREATE TABLE "cg_waste_license" (
  "id" varchar2(128) NOT NULL,
  "carplate" varchar2(1020),
  "declareinfoid" varchar2(1020),
  "fileid" varchar2(1020),
  "filename" varchar2(1020)
);

CREATE TABLE "common_evaluate_deduction" (
  "id" varchar2(128) NOT NULL,
  "agency_id" varchar2(128),
  "deduct_id" varchar2(128),
  "meta_data_id" varchar2(128)
);

CREATE TABLE "conforeigndata" (
  "id" varchar2(128) NOT NULL,
  "declare_info_id" varchar2(1020),
  "flow_sn" varchar2(1020),
  "foreign_data" numeric(10),
  "create_time" timestamp(6)
);

CREATE TABLE "conf_bureau" (
  "idorg" varchar2(1020) NOT NULL,
  "idarea_code" varchar2(1020),
  "orgname" varchar2(1020),
  "orgshortname" varchar2(1020),
  "if_cg" numeric(1),
  "isdisabled" numeric(1),
  "is_enter_center" numeric(1),
  "idparentorg" varchar2(1020),
  "ord" numeric(10),
  "sync_date" timestamp(6),
  "sync_error_desc" varchar2(1020),
  "sync_sign" varchar2(1020),
  "update_error_desc" varchar2(1020),
  "update_sign" varchar2(1020),
  "update_date" timestamp(6),
  "update_type" varchar2(1020),
  "org_code" varchar2(1020),
  "agency_id" nvarchar2(32)
);

CREATE TABLE "conf_declare_att" (
  "id" varchar2(128) NOT NULL,
  "attachmentid" varchar2(1020),
  "createdate" date,
  "declareid" varchar2(1020),
  "declaresn" varchar2(1020),
  "fileid" varchar2(1020),
  "filetype" varchar2(1020)
);

CREATE TABLE "conf_dept_ql_inf" (
  "iddept_ql_inf" varchar2(128) NOT NULL,
  "end_reason" varchar2(4),
  "end_reason_remark" varchar2(4000),
  "end_time" timestamp(6),
  "if_audit_transfer" varchar2(4),
  "audit_transfer_type" varchar2(4),
  "ql_by_law" clob NOT NULL,
  "idnew_ql_inf" varchar2(128),
  "create_date" timestamp(6),
  "dept_areano" varchar2(48),
  "dept_organization" varchar2(200),
  "start_time" timestamp(6),
  "entrust_name" varchar2(800),
  "if_enter_gov_hall" varchar2(4),
  "dept_id" varchar2(128),
  "ql_depstate" varchar2(4),
  "dept_ql_reg_no" varchar2(140),
  "ql_name" varchar2(16000),
  "ql_short_name" varchar2(16000),
  "ql_state" varchar2(4),
  "is_local_data" numeric(1),
  "dept_ql_parent_id" varchar2(128),
  "ql_reg_no" varchar2(160),
  "ql_kind" varchar2(128),
  "if_n_p_public" varchar2(4),
  "ql_sub_count" varchar2(16),
  "remaer" varchar2(16000),
  "is_sys_handle" numeric(1) NOT NULL,
  "update_type" varchar2(4),
  "use_level" varchar2(128),
  "use_level_c" varchar2(16000),
  "ql_version" varchar2(200),
  "sync_date" timestamp(6),
  "sync_error_desc" varchar2(1020),
  "sync_sign" varchar2(1020),
  "update_date" timestamp(6),
  "update_error_desc" varchar2(1020),
  "update_sign" varchar2(1020),
  "add_basis" varchar2(16000),
  "business_codes" varchar2(1020),
  "cancel_plan" timestamp(6),
  "catalog_id" varchar2(1020),
  "effect_plan" timestamp(6),
  "g_fw_content" clob,
  "g_fw_mode" varchar2(1020),
  "g_fw_range" varchar2(1020),
  "order_number" numeric(10),
  "public_type" varchar2(1020),
  "ql_class_name" varchar2(1020),
  "sw_sync_sign" varchar2(1020),
  "sw_task_state" varchar2(1020),
  "sw_task_type" varchar2(1020),
  "sw_task_version" numeric(10),
  "sw_use_level" varchar2(1020),
  "sync_area_code" varchar2(1020),
  "sync_ou_guid" varchar2(1020),
  "task_code" varchar2(1020),
  "use_level_city_c" varchar2(16000),
  "use_level_county_c" clob,
  "user_level_nat_c" varchar2(16000),
  "user_level_pro_c" varchar2(16000),
  "xw_task_code" varchar2(1020),
  "data_type" varchar2(5) DEFAULT '0',
  "catalog_code" varchar2(1020),
  "dept_code" varchar2(1020)
);

CREATE TABLE "conf_dept_yw_inf" (
  "iddept_yw_inf" varchar2(128) NOT NULL,
  "yw_end_reason" varchar2(4),
  "end_reason_remark" varchar2(4000),
  "yw_end_time" timestamp(6),
  "ql_dept" varchar2(1600),
  "other_togetdept" varchar2(1600),
  "other_togetoffice" varchar2(1600),
  "dept_yw_reg_no" varchar2(148),
  "yw_name" varchar2(4000),
  "dept_yw_num" varchar2(8),
  "yw_state" varchar2(4),
  "yw_type" varchar2(128),
  "yw_by_law" clob,
  "charge_flag" varchar2(4),
  "condition" clob,
  "link_tel" varchar2(1600),
  "create_date" timestamp(6),
  "decision_dep" varchar2(1600),
  "yw_start_time" timestamp(6),
  "if_entrust" varchar2(20),
  "entrust_file_url" varchar2(4000),
  "entrust_name" varchar2(800),
  "if_express" varchar2(4),
  "express_content" varchar2(20),
  "express_fee_object" varchar2(20),
  "express_fee" varchar2(2000),
  "express_send_type" varchar2(20),
  "act_file_url" varchar2(16000),
  "transact_url" varchar2(16000),
  "transact_addr" varchar2(1600),
  "transact_time" varchar2(1600),
  "limit_num" varchar2(4),
  "limit_num_c" varchar2(16000),
  "is_localdata" varchar2(4),
  "anticipate_day" varchar2(32),
  "anticipate_type" varchar2(128),
  "service_dept" clob,
  "need_login" varchar2(4),
  "yw_ql_object" varchar2(40),
  "yw_ql_object_remark" varchar2(16000),
  "xz_procedure" clob,
  "prohibit_law" clob,
  "promise_day" varchar2(32),
  "promise_type" varchar2(128),
  "push_flag" varchar2(1020),
  "result_file_url" varchar2(16000),
  "result_send_mode" varchar2(4000),
  "query_method" varchar2(16000),
  "service_file_url" varchar2(16000),
  "supervise_tel" varchar2(1600),
  "uni_or_own" varchar2(4),
  "update_type" varchar2(4),
  "use_level_c" varchar2(16000),
  "yw_version" varchar2(200),
  "dept_ql_id" varchar2(1020),
  "sync_date" timestamp(6),
  "sync_error_desc" varchar2(1020),
  "sync_sign" varchar2(1020),
  "update_date" timestamp(6),
  "update_error_desc" varchar2(1020),
  "update_sign" varchar2(1020),
  "accept_condition" clob,
  "anticipate_day_explain" clob,
  "area_code" varchar2(1020),
  "audit_transfer_type" varchar2(1020),
  "by_law_extend" clob,
  "cancel_plan" timestamp(6),
  "catalog_code" varchar2(1020),
  "catalog_id" varchar2(1020),
  "charge_by_law" clob,
  "dept_code" varchar2(1020),
  "dept_name" varchar2(1020),
  "dept_ql_reg_no" varchar2(1020),
  "dept_type" varchar2(1020),
  "effect_plan" timestamp(6),
  "flow_desc" clob,
  "handle_type" varchar2(1020),
  "if_aduit_transfer" varchar2(1020),
  "item_id" varchar2(1020),
  "item_source" varchar2(1020),
  "limit_scene_num" numeric(10),
  "login_url" clob,
  "mobile_entry" varchar2(1020),
  "need_entry" varchar2(1020),
  "project_type" varchar2(1020),
  "promise_day_explain" clob,
  "publish_date" timestamp(6),
  "publish_status" varchar2(1020),
  "ql_reg_no" varchar2(1020),
  "ql_short_name" varchar2(1020),
  "serve_type" varchar2(1020),
  "special_program" varchar2(2000),
  "sw_dept_yw_reg_no" varchar2(1020),
  "sw_flow_chart" varchar2(2000),
  "sw_flow_chart_fileids" varchar2(2000),
  "sw_if_entrust" varchar2(1020),
  "sw_ou_guid" varchar2(1020),
  "sw_sync_sign" varchar2(1020),
  "sw_task_state" varchar2(1020),
  "sync_area_code" varchar2(1020),
  "sync_ou_guid" varchar2(1020),
  "task_code" varchar2(1020),
  "task_name" varchar2(4000),
  "task_type" varchar2(1020),
  "task_version" numeric(10),
  "transact_app_url" varchar2(2000),
  "transact_dep" varchar2(1600),
  "transact_web_url" varchar2(2000),
  "use_level" varchar2(1020),
  "version_date" timestamp(6),
  "xw_item_id" varchar2(1020),
  "yw_ql_object_remark1" varchar2(2400),
  "data_type" varchar2(5) DEFAULT '0'
);

CREATE TABLE "conf_dictionary" (
  "id" varchar2(128) NOT NULL,
  "createtime" timestamp(6),
  "dictcode" varchar2(1020),
  "dictname" varchar2(1020),
  "dict_type" varchar2(1020),
  "sort" numeric(10),
  "sorts" numeric(10)
);

CREATE TABLE "conf_dictionary_sub" (
  "id" varchar2(128) NOT NULL,
  "createtime" timestamp(6),
  "dictcode" varchar2(1020),
  "dictname" varchar2(1020),
  "isabled" numeric(1),
  "sortid" numeric(10),
  "dict_id" varchar2(128)
);

CREATE TABLE "conf_work_calendar" (
  "id" varchar2(128) NOT NULL,
  "createtime" timestamp(6),
  "vacation_date" varchar2(1020),
  "vacation_month" varchar2(1020),
  "vacation_year" varchar2(1020)
);

CREATE TABLE "conf_work_place" (
  "id" varchar2(128) NOT NULL,
  "is_available" numeric(1),
  "create_time" timestamp(6),
  "place_name" varchar2(1020),
  "update_time" timestamp(6)
);

CREATE TABLE "conf_yw_file" (
  "idyw_file" varchar2(128) NOT NULL,
  "catalog" varchar2(1020),
  "create_date" timestamp(6),
  "if_ec_page" varchar2(20),
  "file_explian" varchar2(16000),
  "file_law" varchar2(16000),
  "file_name" varchar2(16000),
  "file_remark" varchar2(16000),
  "file_source" varchar2(4),
  "file_source_explain" varchar2(1600),
  "file_type" varchar2(4),
  "if_need" varchar2(20),
  "page_num" varchar2(200),
  "ord" varchar2(128),
  "source_file_name" varchar2(1600),
  "source_file_url" varchar2(1600),
  "update_type" varchar2(4),
  "use_dept" varchar2(1020),
  "dept_yw_id" varchar2(1020),
  "sync_date" timestamp(6),
  "sync_error_desc" varchar2(1020),
  "sync_sign" varchar2(1020),
  "update_date" timestamp(6),
  "update_error_desc" varchar2(1020),
  "update_sign" varchar2(1020),
  "ask_code" varchar2(1020),
  "by_law" varchar2(16000),
  "data_share" numeric DEFAULT 0,
  "example_guid" varchar2(2000),
  "form_guid" varchar2(2000),
  "material_code" varchar2(1020),
  "material_id" varchar2(1020),
  "material_type" varchar2(1020),
  "needed" varchar2(1020),
  "page_format" varchar2(1020),
  "source_type" varchar2(1020),
  "sync_area_code" varchar2(1020),
  "sync_datetime" timestamp(6),
  "sync_ou_guid" varchar2(1020),
  "yw_code" varchar2(1020),
  "e_file" numeric DEFAULT 0,
  "supplement_upload" numeric DEFAULT 0,
  "parallelingcode" varchar2(1020),
  "e_license" numeric DEFAULT 0
);

CREATE TABLE "conf_yw_file_check_point" (
  "id" varchar2(128) NOT NULL,
  "content" varchar2(8000),
  "createtime" timestamp(6),
  "creator" varchar2(1020),
  "creatorid" varchar2(1020),
  "sortid" numeric(10),
  "material_id" varchar2(1020)
);

CREATE TABLE "conf_yw_inf_sample" (
  "id" varchar2(128) NOT NULL,
  "createtime" timestamp(6),
  "file_id" varchar2(1020),
  "file_name" varchar2(1020),
  "file_size" numeric(19),
  "file_type" varchar2(1020),
  "sortid" numeric(10),
  "annex_id" varchar2(1020)
);

CREATE TABLE "cxz_instance_log" (
  "id" varchar2(128) NOT NULL,
  "instanceid" varchar2(1020),
  "syncapp" varchar2(1020),
  "syncdate" timestamp(6),
  "syncflag" numeric(1)
);

CREATE TABLE "daily_contract_sub_amount" (
  "id" varchar2(128) NOT NULL,
  "afternoon_amount" numeric(10),
  "all_day_amount" numeric(10),
  "createtime" timestamp(6),
  "morning_amount" numeric(10),
  "subscribe_date" varchar2(1020),
  "update_time" timestamp(6),
  "conf_work_place_id" varchar2(128)
);

CREATE TABLE "data_evaluation" (
  "id" varchar2(128) NOT NULL,
  "createtime" timestamp(6),
  "receivenumer" varchar2(1020),
  "satisfaction" varchar2(1020),
  "windowid" varchar2(1020)
);

CREATE TABLE "data_platform_extend" (
  "id" varchar2(128) NOT NULL,
  "code" varchar2(1020),
  "content" varchar2(1020),
  "is_deleted" numeric(1),
  "extendtype" varchar2(1020),
  "name" varchar2(1020),
  "platform_id" varchar2(1020),
  "sort_num" numeric(10),
  "updatedate" timestamp(6)
);

CREATE TABLE "data_platform_info" (
  "id" varchar2(128) NOT NULL,
  "asbjl" varchar2(1020),
  "bndljbl" varchar2(1020),
  "clsj" varchar2(1020),
  "csbjl" varchar2(1020),
  "csyj" varchar2(1020),
  "dtmj" varchar2(1020),
  "dtry" varchar2(1020),
  "fwck" varchar2(1020),
  "ljbl" varchar2(1020),
  "projectarea" varchar2(1020),
  "syljbl" varchar2(1020),
  "tqbjl" varchar2(1020),
  "updatedate" timestamp(6),
  "area_name" varchar2(1020),
  "csqfwwd" varchar2(1020),
  "rzbm" varchar2(1020),
  "short_name" varchar2(1020),
  "zjfwwd" varchar2(1020)
);

CREATE TABLE "declare_supervison_log" (
  "id" varchar2(1020) NOT NULL,
  "ql_reg_no" varchar2(1020),
  "declaresn" varchar2(1020),
  "returnvalue" varchar2(1020),
  "pushtime" timestamp(6),
  "shxydm" varchar2(1020),
  "status" varchar2(1020),
  "superviseno" varchar2(1020)
);

CREATE TABLE "demo_face_recogintion" (
  "id" varchar2(128) NOT NULL,
  "address" varchar2(1020),
  "applicant_cardno" varchar2(1020),
  "applicant_name" varchar2(1020),
  "createtime" timestamp(6),
  "face_byte" clob,
  "face_file_id" varchar2(1020),
  "id_card_file_id" varchar2(1020)
);

CREATE TABLE "demo_info" (
  "id" varchar2(128) NOT NULL,
  "createtime" timestamp(6),
  "medication" clob,
  "meetdate" date,
  "remark" varchar2(1020),
  "symptoms" varchar2(1020),
  "patient_id" varchar2(128)
);

CREATE TABLE "demo_patient" (
  "id" varchar2(128) NOT NULL,
  "birthday" date,
  "createtime" timestamp(6),
  "name" varchar2(1020),
  "sex" varchar2(1020)
);

CREATE TABLE "digital_file" (
  "id" varchar2(128) NOT NULL,
  "createtime" timestamp(6),
  "fileid" varchar2(1020),
  "filename" varchar2(1020),
  "file_size" numeric(19),
  "file_type" varchar2(1020),
  "digital_id" varchar2(128)
);

CREATE TABLE "digital_info" (
  "id" varchar2(128) NOT NULL,
  "captcha" varchar2(1020),
  "content" varchar2(1020),
  "create_dtm" timestamp(6),
  "digital_type" varchar2(1020),
  "examination_type" varchar2(1020),
  "title" varchar2(1020)
);

CREATE TABLE "ems_addressee_info" (
  "id" varchar2(128) NOT NULL,
  "org_code" varchar2(1020),
  "create_dtm" timestamp(6),
  "declare_id" varchar2(1020),
  "need_send" varchar2(1020),
  "rcv_call" varchar2(80),
  "rcv_city" varchar2(400),
  "rcv_country" varchar2(400),
  "rcv_name" varchar2(80),
  "rcv_phone" varchar2(44),
  "rcv_postcode" varchar2(24),
  "rcv_prov" varchar2(400),
  "rcv_strect" varchar2(1600),
  "issend" varchar2(1020),
  "declare_info_id" varchar2(1020),
  "createtime" timestamp(6)
);

CREATE TABLE "ems_info" (
  "id" varchar2(128) NOT NULL,
  "gov_tb_name" varchar2(120),
  "buss_type" varchar2(4),
  "chk_code" varchar2(24),
  "createtime" timestamp(6),
  "ems_ord_no" varchar2(120),
  "item" varchar2(800),
  "mailnum" varchar2(1020),
  "net_type" varchar2(4),
  "orgname" varchar2(1020),
  "orgnameid" varchar2(1020),
  "post_type" varchar2(4),
  "rcv_call" varchar2(80),
  "rcv_city" varchar2(400),
  "rcv_country" varchar2(400),
  "rcv_name" varchar2(80),
  "rcv_phone" varchar2(44),
  "rcv_postcode" varchar2(24),
  "rcv_prov" varchar2(400),
  "rcv_strect" varchar2(1600),
  "issend" varchar2(1020),
  "send_call" varchar2(80),
  "send_city" varchar2(400),
  "send_country" varchar2(400),
  "send_name" varchar2(80),
  "send_phone" varchar2(44),
  "send_prov" varchar2(400),
  "send_strect" varchar2(1600),
  "sendtime" varchar2(1020),
  "sync_sign" varchar2(4),
  "deliveryinfo" varchar2(1020)
);

CREATE TABLE "ems_instance" (
  "id" varchar2(128) NOT NULL,
  "internal_no" varchar2(120),
  "zwfwzx_code" varchar2(200),
  "type" varchar2(40),
  "ems_id" varchar2(128)
);

CREATE TABLE "ems_personal_addr" (
  "id" varchar2(128) NOT NULL,
  "address" varchar2(1020),
  "city" varchar2(1020),
  "country" varchar2(1020),
  "createtime" timestamp(6),
  "is_default" numeric(1),
  "idcard" varchar2(1020),
  "mobile" varchar2(1020),
  "province" varchar2(1020),
  "reveiver_name" varchar2(1020),
  "telphone" varchar2(1020),
  "topic" varchar2(1020),
  "zipcode" varchar2(1020),
  "city_code" varchar2(1020),
  "country_code" varchar2(1020),
  "province_code" varchar2(1020)
);

CREATE TABLE "entry_declareinfo" (
  "id" varchar2(128) NOT NULL,
  "chinese_name" varchar2(1020),
  "country" varchar2(1020),
  "createtime" timestamp(6),
  "declare_sn" varchar2(1020),
  "declare_type" varchar2(1020),
  "is_deleted" numeric(1),
  "english_name" varchar2(1020),
  "english_surname" varchar2(1020),
  "entry_type" varchar2(1020),
  "police_station" varchar2(1020),
  "real_deleted" numeric(1),
  "register_code" varchar2(1020),
  "register_name" varchar2(1020),
  "register_phone" varchar2(1020),
  "remark" varchar2(1020),
  "status" varchar2(1020),
  "updatetime" timestamp(6),
  "is_valid" numeric(1),
  "check_status" varchar2(1020),
  "paper_code" varchar2(1020)
);

CREATE TABLE "entry_file" (
  "id" varchar2(128) NOT NULL,
  "file_id" varchar2(1020),
  "file_name" varchar2(1020),
  "file_size" numeric(19),
  "file_type" varchar2(1020),
  "isabled" numeric(1),
  "sortid" numeric(10),
  "entry_info_id" varchar2(128)
);

CREATE TABLE "entry_info" (
  "id" varchar2(128) NOT NULL,
  "birthday" timestamp(6),
  "chinese_name" varchar2(1020),
  "company_name" varchar2(1020),
  "country" varchar2(1020),
  "is_deleted" numeric(1),
  "ems_flag" varchar2(1020),
  "english_name" varchar2(1020),
  "english_surname" varchar2(1020),
  "entry_location" varchar2(1020),
  "entry_time" timestamp(6),
  "entry_type" varchar2(1020),
  "homeowner_code" varchar2(1020),
  "idcard" varchar2(1020),
  "job" varchar2(1020),
  "leave_time" timestamp(6),
  "live_address" varchar2(1020),
  "live_time" timestamp(6),
  "live_unit" varchar2(1020),
  "live_unit_phone" varchar2(1020),
  "myself_phone" varchar2(1020),
  "paper_code" varchar2(1020),
  "paper_endtime" timestamp(6),
  "paper_type" varchar2(1020),
  "police_station" varchar2(1020),
  "receive_unit" varchar2(1020),
  "register_area" varchar2(1020),
  "register_person" varchar2(1020),
  "relationship" varchar2(1020),
  "remark" varchar2(1020),
  "sex" varchar2(1020),
  "social_credit_code" varchar2(1020),
  "stay_reason" varchar2(1020),
  "unit_address" varchar2(1020),
  "urgent_contact_person" varchar2(1020),
  "urgent_contact_phone" varchar2(1020),
  "visa_code" varchar2(1020),
  "visa_endtime" timestamp(6),
  "visa_type" varchar2(1020),
  "visa_unit" varchar2(1020),
  "where_to_come" varchar2(1020),
  "where_to_go" varchar2(1020),
  "declare_id" varchar2(128),
  "come_country" varchar2(1020),
  "ems_address" varchar2(1020),
  "ems_city" varchar2(1020),
  "ems_county" varchar2(1020),
  "ems_prov" varchar2(1020),
  "live_city" varchar2(1020),
  "live_county" varchar2(1020),
  "live_option" varchar2(1020),
  "live_prov" varchar2(1020),
  "su_registered" varchar2(1020)
);

CREATE TABLE "evalaute_deduction_metadata" (
  "id" varchar2(128) NOT NULL,
  "create_by" varchar2(1020),
  "create_time" timestamp(6),
  "is_deleted" numeric(1),
  "describe" varchar2(1020),
  "score" numeric(10),
  "sort" numeric NOT NULL DEFAULT 9999,
  "update_time" timestamp(6),
  "meta_data_id" varchar2(128)
);

CREATE TABLE "evaluate_badcomment" (
  "id" varchar2(128) NOT NULL,
  "areacode" varchar2(1020),
  "declaresn" varchar2(1020),
  "is_deleted" numeric(1),
  "user_id" varchar2(1020),
  "user_name" varchar2(1020),
  "user_phone" varchar2(1020)
);

CREATE TABLE "evaluate_conf" (
  "id" varchar2(128) NOT NULL,
  "agency_area" clob,
  "create_by" varchar2(1020),
  "create_time" timestamp(6),
  "is_deleted" numeric(1),
  "evaluator" varchar2(1020),
  "evaluator_mobile" varchar2(1020),
  "update_time" timestamp(6),
  "account" varchar2(1020),
  "password" varchar2(1020),
  "projectname" varchar2(1020),
  "unit" varchar2(1020)
);

CREATE TABLE "fa_ren_instance_log" (
  "id" varchar2(128) NOT NULL,
  "instanceid" varchar2(1020),
  "syncapp" varchar2(1020),
  "syncdate" timestamp(6),
  "syncflag" numeric(1)
);

CREATE TABLE "flow_chart_conf" (
  "id" varchar2(128) NOT NULL,
  "bureau_id" varchar2(1020),
  "is_deleted" numeric(1),
  "img_src" varchar2(1020),
  "name" varchar2(1020),
  "sort_num" numeric(10),
  "stuff" varchar2(1020),
  "update_date" timestamp(6)
);

CREATE TABLE "gen_table" (
  "table_id" numeric(20) NOT NULL,
  "table_name" varchar2(200),
  "table_comment" varchar2(500),
  "sub_table_name" varchar2(64),
  "sub_table_fk_name" varchar2(64),
  "class_name" varchar2(100),
  "tpl_category" varchar2(200) DEFAULT 'crud',
  "tpl_web_type" varchar2(30),
  "package_name" varchar2(100),
  "module_name" varchar2(30),
  "business_name" varchar2(30),
  "function_name" varchar2(50),
  "function_author" varchar2(50),
  "gen_type" char(1) DEFAULT '0',
  "gen_path" varchar2(200) DEFAULT '/',
  "options" varchar2(1000),
  "create_by" varchar2(64),
  "create_time" date,
  "update_by" varchar2(64),
  "update_time" date,
  "remark" varchar2(500)
);

CREATE TABLE "gen_table_column" (
  "column_id" numeric(20) NOT NULL,
  "table_id" numeric(20),
  "column_name" varchar2(200),
  "column_comment" varchar2(500),
  "column_type" varchar2(100),
  "java_type" varchar2(500),
  "java_field" varchar2(200),
  "is_pk" char(1),
  "is_increment" char(1),
  "is_required" char(1),
  "is_insert" char(1),
  "is_edit" char(1),
  "is_list" char(1),
  "is_query" char(1),
  "query_type" varchar2(200) DEFAULT 'EQ',
  "html_type" varchar2(200),
  "dict_type" varchar2(200),
  "sort" numeric(4),
  "create_by" varchar2(64),
  "create_time" date,
  "update_by" varchar2(64),
  "update_time" date
);

CREATE TABLE "gqdata_platform_extend" (
  "id" varchar2(128) NOT NULL,
  "code" varchar2(1020),
  "content" varchar2(1020),
  "is_deleted" numeric(1),
  "extendtype" varchar2(1020),
  "name" varchar2(1020),
  "platform_id" varchar2(1020),
  "sort_num" numeric(10),
  "updatedate" timestamp(6)
);

CREATE TABLE "gq_data_platform_info" (
  "id" varchar2(128) NOT NULL,
  "asbjl" varchar2(1020),
  "csbjl" varchar2(1020),
  "csyj" varchar2(1020),
  "dqddl" varchar2(1020),
  "jnqhl" varchar2(1020),
  "ljbjl" varchar2(1020),
  "nbjl" varchar2(1020),
  "pjys" varchar2(1020),
  "projectarea" varchar2(1020),
  "rbjl" varchar2(1020),
  "tqbjl" varchar2(1020),
  "updatedate" timestamp(6),
  "ybjl" varchar2(1020),
  "zbjl" varchar2(1020),
  "zqhl" varchar2(1020),
  "zzbll" varchar2(1020)
);

CREATE TABLE "gq_message_conf" (
  "id" varchar2(128) NOT NULL,
  "describe" varchar2(1020),
  "msg_id" varchar2(1020),
  "seq_id" varchar2(1020),
  "status" numeric(10)
);

CREATE TABLE "gq_return_message_conf" (
  "id" varchar2(128) NOT NULL,
  "msgerrstatus" numeric(10),
  "msgid" varchar2(1020),
  "msgstatus" varchar2(1020),
  "receivenum" varchar2(1020),
  "sendnum" varchar2(1020),
  "sendtime" varchar2(1020),
  "sequenceid" varchar2(1020),
  "submittime" varchar2(1020)
);

CREATE TABLE "home_deal_conf" (
  "id" varchar2(128) NOT NULL,
  "area_name" varchar2(1020),
  "area_size" varchar2(1020),
  "bureau_id" varchar2(1020),
  "deal_amount" varchar2(1020),
  "is_deleted" numeric(1),
  "floor_number" varchar2(1020),
  "home_number" varchar2(1020),
  "room_name" varchar2(1020),
  "sort_num" numeric(10),
  "update_date" timestamp(6),
  "situation" varchar2(1020)
);

CREATE TABLE "home_info_conf" (
  "id" varchar2(128) NOT NULL,
  "address" varchar2(1020),
  "alias" varchar2(1020),
  "area_name" varchar2(1020),
  "belong" varchar2(1020),
  "bureau_id" varchar2(1020),
  "is_deleted" numeric(1),
  "img_src" varchar2(1020),
  "main_type" varchar2(1020),
  "max_floor_number" varchar2(1020),
  "max_home_number" varchar2(1020),
  "max_room_number" varchar2(1020),
  "sort_num" numeric(10),
  "tags" varchar2(1020),
  "tel" varchar2(1020),
  "update_date" timestamp(6)
);

CREATE TABLE "honorary_commendation" (
  "id" varchar2(128) NOT NULL,
  "createtime" timestamp(6),
  "is_deleted" numeric(1),
  "honor_region" varchar2(1020),
  "honor_year" varchar2(1020),
  "image_path" varchar2(1020),
  "star_of_integrity" varchar2(1020),
  "updatetime" timestamp(6)
);

CREATE TABLE "honor_user" (
  "id" varchar2(128) NOT NULL,
  "user_id" varchar2(1020),
  "honor_id" varchar2(128)
);

CREATE TABLE "imall_agency_annex" (
  "id" varchar2(128) NOT NULL,
  "is_deleted" numeric(1),
  "file_id" varchar2(1020),
  "file_name" varchar2(1020),
  "file_size" numeric(19),
  "file_type" varchar2(1020),
  "sort" varchar2(1020),
  "baseinfo_directory_id" varchar2(128)
);

CREATE TABLE "imall_agency_audit" (
  "id" varchar2(128) NOT NULL,
  "is_adopt" varchar2(1020),
  "audit_time" timestamp(6),
  "create_date" timestamp(6),
  "person_id" varchar2(1020),
  "person_name" varchar2(1020),
  "reason" varchar2(1020)
);

CREATE TABLE "imall_agency_authorized_info" (
  "id" varchar2(128) NOT NULL,
  "agency_id" varchar2(1020),
  "department" varchar2(1020),
  "hob" varchar2(1020),
  "mail" varchar2(1020),
  "mobile_phone" varchar2(1020),
  "name" varchar2(1020),
  "unit" varchar2(1020),
  "is_deleted" numeric(1)
);

CREATE TABLE "imall_agency_base_info" (
  "id" varchar2(128) NOT NULL,
  "bg_addr" varchar2(1020),
  "business_scope" varchar2(16000),
  "company_profile" varchar2(2048),
  "create_date" timestamp(6),
  "currency" varchar2(1020),
  "is_deleted" numeric(1),
  "is_effect" numeric(1),
  "faren" varchar2(1020),
  "fax" varchar2(1020),
  "fixed_telephone" varchar2(1020),
  "id_card_no" varchar2(1020),
  "id_card_type" varchar2(1020),
  "linkman_email" varchar2(1020),
  "linkman_name" varchar2(1020),
  "linkman_phone" varchar2(1020),
  "name" varchar2(1020),
  "office_email" varchar2(1020),
  "office_region_area" varchar2(1020),
  "organization_code" varchar2(1020),
  "reg_capital" varchar2(1020),
  "register_addr" varchar2(1020),
  "register_dept" varchar2(1020),
  "register_dept_area" varchar2(1020),
  "register_email" varchar2(1020),
  "register_region" varchar2(1020),
  "shxydm" varchar2(1020),
  "agency_state" varchar2(1020),
  "unit_type" varchar2(1020),
  "validity_date" varchar2(1020),
  "validity_end_date" varchar2(1020),
  "web_site" varchar2(1020),
  "review_info_id" varchar2(128),
  "completion" varchar2(1020),
  "star_rating" varchar2(1020) DEFAULT 3,
  "is_local_company" numeric(1),
  "update_date" timestamp(6),
  "sync_from_province" numeric(1),
  "agencytype" varchar2(1020),
  "is_recorded_company" numeric(1),
  "dept_in_charge" varchar2(128),
  "dept_in_charge_name" varchar2(1020)
);

CREATE TABLE "imall_agency_item" (
  "id" varchar2(128) NOT NULL,
  "create_date" timestamp(6),
  "isdelete" numeric(1),
  "dept_id" varchar2(1020),
  "dept_name" varchar2(1020),
  "item_id" varchar2(1020),
  "item_name" varchar2(1020),
  "money_source" varchar2(1020),
  "isneedcondition" numeric(1),
  "policybasis_remark" varchar2(8000),
  "service_name" varchar2(1020),
  "sort" varchar2(1020),
  "policybasis_id" varchar2(128),
  "service_type_id" varchar2(128),
  "entry_close" varchar2(1020),
  "isuploadresult" numeric(1)
);

CREATE TABLE "imall_agency_qualify_info" (
  "id" varchar2(128) NOT NULL,
  "area_divide" varchar2(1020),
  "business_scope" varchar2(16000),
  "certificate_number" varchar2(1020),
  "charges" varchar2(1020),
  "child_qualification" clob,
  "create_date" timestamp(6),
  "is_deleted" numeric(1),
  "department" varchar2(1020),
  "grade" varchar2(1020),
  "pzzj" timestamp(6),
  "pzwh" varchar2(1020),
  "service_promise" varchar2(1020),
  "state" numeric(10),
  "validity_endtime" varchar2(1020),
  "validity_starttime" varchar2(1020),
  "yxrq" timestamp(6),
  "zzshjg" varchar2(1020),
  "agency_id" varchar2(128),
  "quality_audit_id" varchar2(128),
  "quali_id" varchar2(128),
  "qualification_level" varchar2(1020),
  "completion" varchar2(1020),
  "update_date" timestamp(6),
  "star_rating" varchar2(1020) DEFAULT 0
);

CREATE TABLE "imall_agency_qualify_test" (
  "id" varchar2(128) NOT NULL,
  "area_divide" varchar2(1020),
  "business_scope" varchar2(16000),
  "certificate_number" varchar2(1020),
  "charges" varchar2(1020),
  "child_qualification" clob,
  "completion" varchar2(1020),
  "create_date" timestamp(6),
  "is_deleted" numeric(1),
  "department" varchar2(1020),
  "grade" varchar2(1020),
  "pzzj" timestamp(6),
  "pzwh" varchar2(1020),
  "qualification_level" varchar2(1020),
  "service_promise" varchar2(1020),
  "state" numeric(10),
  "validity_endtime" varchar2(1020),
  "validity_starttime" varchar2(1020),
  "yxrq" timestamp(6),
  "zzshjg" varchar2(1020),
  "agency_id" varchar2(128),
  "quality_audit_id" varchar2(128),
  "quali_id" varchar2(128)
);

CREATE TABLE "imall_agency_register_info" (
  "id" varchar2(128) NOT NULL,
  "business_range" varchar2(1020),
  "contact_cardno" varchar2(1020),
  "contact_card_type" varchar2(1020),
  "contact_name" varchar2(1020),
  "is_deleted" numeric(1),
  "economics_type" varchar2(1020),
  "email" varchar2(1020),
  "engaged_count" varchar2(1020),
  "establish_date" varchar2(1020),
  "fax" varchar2(1020),
  "industry_type" varchar2(1020),
  "investment_area" varchar2(1020),
  "legal_representative" varchar2(1020),
  "legal_representative_cardno" varchar2(1020),
  "legal_representative_card_type" varchar2(1020),
  "mobilephone" varchar2(1020),
  "office_address" varchar2(1020),
  "office_division" varchar2(1020),
  "organization_code_type" varchar2(1020),
  "organization_type" varchar2(1020),
  "regist_address" varchar2(1020),
  "regist_capital" varchar2(1020),
  "regist_currency" varchar2(1020),
  "regist_place_district" varchar2(1020),
  "remark" varchar2(1020),
  "social_credit_code" varchar2(1020),
  "telephone" varchar2(1020),
  "unit_name" varchar2(1020),
  "workdate_end" varchar2(1020),
  "workdate_start" varchar2(1020),
  "project_audit_id" varchar2(128),
  "state" varchar2(1020)
);

CREATE TABLE "imall_agency_review_info" (
  "id" varchar2(128) NOT NULL,
  "clause_no" varchar2(1020),
  "context" varchar2(1020),
  "create_date" timestamp(6),
  "is_deleted" numeric(1),
  "dept_name" varchar2(1020),
  "name" varchar2(1020),
  "sort" numeric(10),
  "wenhao" varchar2(1020)
);

CREATE TABLE "imall_agency_yw_file" (
  "id" varchar2(128) NOT NULL,
  "create_date" timestamp(6),
  "is_deleted" numeric(1),
  "file_id" varchar2(1020),
  "file_name" varchar2(1020),
  "is_important" numeric(1),
  "page_type" varchar2(1020),
  "sort" varchar2(1020)
);

CREATE TABLE "imall_api_call_condition" (
  "id" varchar2(128) NOT NULL,
  "api_address" varchar2(1020),
  "api_name" varchar2(1020),
  "entry_date" varchar2(64),
  "project_public_id" varchar2(1020),
  "purchase_number" varchar2(1020),
  "update_date" varchar2(64),
  "message" varchar2(1020),
  "type" varchar2(1020),
  "parameter" varchar2(4000)
);

CREATE TABLE "imall_auth_personnel" (
  "id" varchar2(128) NOT NULL,
  "certificate_number" varchar2(1020),
  "certificate_type" varchar2(1020),
  "create_date" timestamp(6),
  "is_deleted" numeric(1),
  "personnel_name" varchar2(1020),
  "phone_number" varchar2(1020),
  "service_type" varchar2(1020),
  "agency_id" varchar2(128)
);

CREATE TABLE "imall_common_evaluate_detail" (
  "id" varchar2(128) NOT NULL,
  "create_by" varchar2(1020),
  "create_time" timestamp(6),
  "is_deleted" numeric(1),
  "score" numeric(10),
  "update_time" timestamp(6),
  "evaluate_info_id" varchar2(128),
  "meta_data_id" varchar2(128)
);

CREATE TABLE "imall_common_evaluate_info" (
  "id" varchar2(128) NOT NULL,
  "create_by" varchar2(1020),
  "create_time" timestamp(6),
  "is_deleted" numeric(1),
  "evaluate_comment" varchar2(1020),
  "evaluator" varchar2(1020),
  "score" numeric(10),
  "update_time" timestamp(6),
  "agency_id" varchar2(128),
  "meta_data_id" varchar2(128),
  "project_id" varchar2(128),
  "evaluator_mobile" varchar2(1020),
  "account" varchar2(1020),
  "evaluatetype" varchar2(1020),
  "projectname" varchar2(1020),
  "unit" varchar2(1020)
);

CREATE TABLE "imall_complaint" (
  "id" varchar2(128) NOT NULL,
  "agency_id" varchar2(1020),
  "agency_name" varchar2(1020),
  "complaint_content" varchar2(1020),
  "create_date" timestamp(6),
  "is_deleted" numeric(1),
  "entrust_id" varchar2(1020),
  "entrust_name" varchar2(1020),
  "project_id" varchar2(1020),
  "project_name" varchar2(1020)
);

CREATE TABLE "imall_evalute_info" (
  "id" varchar2(128) NOT NULL,
  "attitude_evaluation" varchar2(1020),
  "comprehensive_evaluation" varchar2(1020),
  "create_date" timestamp(6),
  "is_deleted" numeric(1),
  "project_invite_id" varchar2(1020),
  "quality_evaluation" varchar2(1020),
  "time_limit_evaluation" varchar2(1020),
  "toll_evaluation" varchar2(1020),
  "agency_qualification_id" varchar2(128)
);

CREATE TABLE "imall_forbidden_record" (
  "id" varchar2(128) NOT NULL,
  "create_date" timestamp(6),
  "is_deleted" numeric(1),
  "forbidden_person" varchar2(1020),
  "release_date" timestamp(6),
  "login_info_id" varchar2(128),
  "forbidden_duration" varchar2(1020),
  "forbidden_reason" varchar2(1020)
);

CREATE TABLE "imall_item_relation" (
  "id" varchar2(128) NOT NULL,
  "agency_item_id" varchar2(1020),
  "power_business_id" varchar2(1020)
);

CREATE TABLE "imall_law_relation" (
  "id" varchar2(128) NOT NULL,
  "agency_item_id" varchar2(1020),
  "policy_basis_id" varchar2(1020)
);

CREATE TABLE "imall_login" (
  "id" varchar2(128) NOT NULL,
  "create_date" timestamp(6),
  "is_deleted" numeric(1),
  "linkmanphone" varchar2(1020),
  "password" varchar2(1020),
  "relation_id" varchar2(1020),
  "relation_type" varchar2(1020),
  "username" varchar2(1020),
  "state" varchar2(1020),
  "dishonesty_level" varchar2(1020),
  "last_update_pwd_date" timestamp(6)
);

CREATE TABLE "imall_login_beifen" (
  "id" varchar2(128) NOT NULL,
  "create_date" timestamp(6),
  "is_deleted" numeric(1),
  "linkmanphone" varchar2(1020),
  "password" varchar2(1020),
  "relation_id" varchar2(1020),
  "relation_type" varchar2(1020),
  "username" varchar2(1020),
  "state" varchar2(1020),
  "dishonesty_level" varchar2(1020),
  "last_update_pwd_date" timestamp(6)
);

CREATE TABLE "imall_login_record" (
  "id" varchar2(128) NOT NULL,
  "ip_addr" varchar2(1020),
  "account" varchar2(1020),
  "create_date" timestamp(6),
  "login_info_id" varchar2(128),
  "jx_unite_login_info" varchar2(1000)
);

CREATE TABLE "imall_log_info" (
  "id" varchar2(128) NOT NULL,
  "agencyid" varchar2(1020),
  "agencyname" varchar2(1020),
  "operationtime" timestamp(6),
  "operationuserid" varchar2(1020),
  "operationusername" varchar2(1020),
  "projectid" varchar2(1020),
  "projectname" varchar2(1020),
  "selectionmode" varchar2(1020),
  "selectionmodename" varchar2(1020)
);

CREATE TABLE "imall_message_file" (
  "id" varchar2(128) NOT NULL,
  "file_name" varchar2(1020),
  "file_id" varchar2(1020),
  "message_id" varchar2(128)
);

CREATE TABLE "imall_message_info" (
  "id" varchar2(128) NOT NULL,
  "content" varchar2(16000),
  "create_date" timestamp(6),
  "receiver_id" varchar2(1020),
  "sender_name" varchar2(1020),
  "status" varchar2(1020) DEFAULT 0,
  "state" varchar2(255),
  "sender_id" varchar2(255)
);

CREATE TABLE "imall_notice_file" (
  "id" varchar2(128) NOT NULL,
  "fileid" varchar2(1020),
  "filename" varchar2(1020),
  "notice_id" varchar2(128)
);

CREATE TABLE "imall_notice_info" (
  "id" varchar2(128) NOT NULL,
  "content" clob,
  "createdate" timestamp(6),
  "deleted" numeric(1),
  "enddate" timestamp(6),
  "title" varchar2(1020),
  "type" varchar2(1020),
  "bureau_id" varchar2(1020)
);

CREATE TABLE "imall_principal_qualification" (
  "id" varchar2(128) NOT NULL,
  "create_date" timestamp(6),
  "isdelete" numeric(1),
  "service_name" varchar2(1020),
  "service_type_id" varchar2(128),
  "principal_id" varchar2(128)
);

CREATE TABLE "imall_project_annex" (
  "id" varchar2(128) NOT NULL,
  "is_deleted" numeric(1),
  "file_id" varchar2(1020),
  "file_name" varchar2(1020),
  "file_size" numeric(19),
  "file_type" varchar2(1020),
  "relation_id" varchar2(1020),
  "sort" varchar2(1020),
  "identification" varchar2(1020),
  "material_type" varchar2(1020)
);

CREATE TABLE "imall_project_audit" (
  "id" varchar2(128) NOT NULL,
  "is_adopt" varchar2(1020),
  "audit_time" timestamp(6),
  "create_date" timestamp(6),
  "person_id" varchar2(1020),
  "person_name" varchar2(1020),
  "reason" varchar2(1020),
  "remark" varchar2(1020)
);

CREATE TABLE "imall_project_invite" (
  "id" varchar2(128) NOT NULL,
  "agency_id" varchar2(1020),
  "project_public_id" varchar2(1020),
  "enrollment_status" varchar2(1020),
  "quoted_price" varchar2(1020),
  "win_bid" varchar2(1020),
  "create_date" timestamp(6),
  "is_deleted" numeric(1),
  "registration_time" timestamp(6),
  "apply_time" timestamp(6)
);

CREATE TABLE "imall_project_public" (
  "id" varchar2(128) NOT NULL,
  "agencyids" varchar2(1600),
  "complete_explain" varchar2(16000),
  "complete_time_limit" varchar2(1020),
  "edit_complete" numeric(1),
  "pay_type" varchar2(1020),
  "purchase_number" varchar2(1020),
  "qualification_level" varchar2(1020),
  "qualification_require" varchar2(1020),
  "remark" varchar2(16000),
  "selection_mode" varchar2(1020),
  "service_amount" varchar2(1020),
  "service_amount_explain" varchar2(1020),
  "service_content" varchar2(16000),
  "state" varchar2(1020),
  "time_unit" varchar2(1020),
  "register_base_id" varchar2(128),
  "public_audit_id" varchar2(128),
  "qualification_id" varchar2(128),
  "area" varchar2(1020),
  "budget_amount" varchar2(1020),
  "construction_content" varchar2(16000),
  "create_date" timestamp(6),
  "is_deleted" numeric(1),
  "edit_completed" numeric(1),
  "estimated_amount" varchar2(1020),
  "project_address" varchar2(1020),
  "project_name" varchar2(1020),
  "project_number" varchar2(1020),
  "project_unit" varchar2(1020),
  "settlement_amount" varchar2(1020),
  "total_investment" varchar2(1020),
  "unit_link_man" varchar2(1020),
  "unit_link_man_phone" varchar2(1020),
  "is_effect" numeric(1),
  "agency_item_id" varchar2(128),
  "select_time" timestamp(6),
  "direct_agency_id" varchar2(1020),
  "effect_time" timestamp(6),
  "finish_time" timestamp(6),
  "is_local_company" numeric(1),
  "delay_day" varchar2(1020),
  "terminate_date" timestamp(6),
  "terminate_reason" varchar2(1020),
  "expire_times" numeric DEFAULT 0,
  "push_state" varchar2(1020),
  "show_select_info" numeric(1),
  "preferential" numeric(1),
  "star_rating" varchar2(1020),
  "is_recorded_company" numeric(1)
);

CREATE TABLE "imall_public_audit" (
  "id" varchar2(128) NOT NULL,
  "is_adopt" varchar2(1020),
  "audit_time" timestamp(6),
  "create_date" timestamp(6),
  "person_id" varchar2(1020),
  "person_name" varchar2(1020),
  "reason" varchar2(1020)
);

CREATE TABLE "imall_pull_agency_err_record" (
  "id" varchar2(128) NOT NULL,
  "agencyname" varchar2(1020),
  "creditcode" varchar2(1020),
  "itemcode" varchar2(1020),
  "reason" varchar2(1020),
  "createdate" timestamp(6)
);

CREATE TABLE "imall_qualification_info" (
  "id" varchar2(128) NOT NULL,
  "catalog_image" varchar2(1020),
  "is_delete" numeric(1),
  "dept_id" varchar2(1020),
  "dept_name" varchar2(1020),
  "q_level" numeric(10),
  "level_code" varchar2(1020),
  "is_level_one" numeric(1),
  "quality_name" varchar2(1020),
  "require_explain" varchar2(1020),
  "select_image" varchar2(1020),
  "sort" varchar2(1020),
  "agencyitem_id" varchar2(128),
  "quality_code" varchar2(1020)
);

CREATE TABLE "imall_qualification_test" (
  "id" varchar2(128) NOT NULL,
  "catalog_image" varchar2(1020),
  "is_delete" numeric(1),
  "dept_id" varchar2(1020),
  "dept_name" varchar2(1020),
  "q_level" numeric(10),
  "level_code" varchar2(1020),
  "is_level_one" numeric(1),
  "quality_name" varchar2(1020),
  "require_explain" varchar2(1020),
  "select_image" varchar2(1020),
  "sort" varchar2(1020),
  "agencyitem_id" varchar2(32)
);

CREATE TABLE "imall_quality_audit" (
  "id" varchar2(128) NOT NULL,
  "is_adopt" varchar2(1020),
  "audit_time" timestamp(6),
  "create_date" timestamp(6),
  "person_id" varchar2(1020),
  "person_name" varchar2(1020),
  "reason" varchar2(1020)
);

CREATE TABLE "imall_quality_level_define" (
  "id" varchar2(128) NOT NULL,
  "quality_level_code" varchar2(1020),
  "quality_level_name" varchar2(1020),
  "quality_id" varchar2(128)
);

CREATE TABLE "imall_technician_personnel" (
  "id" varchar2(128) NOT NULL,
  "create_date" timestamp(6),
  "is_deleted" numeric(1),
  "personnel_name" varchar2(1020),
  "phone_number" varchar2(1020),
  "attachments" varchar2(16000),
  "agency_id" varchar2(128)
);

CREATE TABLE "info_file_annex" (
  "id" varchar2(128) NOT NULL,
  "createdate" timestamp(6),
  "filename" varchar2(1020),
  "filepath" varchar2(1020),
  "filesize" varchar2(1020),
  "filetype" varchar2(1020),
  "infoid" varchar2(1020),
  "infotype" varchar2(1020),
  "objecttype" varchar2(1020)
);

CREATE TABLE "info_news" (
  "id" varchar2(128) NOT NULL,
  "author" varchar2(1020),
  "info_content" clob,
  "create_date" timestamp(6),
  "data_source" varchar2(1020),
  "has_img" varchar2(1020),
  "read_times" numeric(10),
  "title" varchar2(1020)
);

CREATE TABLE "info_notice" (
  "id" varchar2(128) NOT NULL,
  "author" varchar2(1020),
  "info_content" clob,
  "create_date" timestamp(6),
  "data_source" varchar2(1020),
  "has_img" varchar2(1020),
  "read_times" numeric(10),
  "title" varchar2(1020)
);

CREATE TABLE "info_policy" (
  "id" varchar2(128) NOT NULL,
  "author" varchar2(1020),
  "info_content" clob,
  "create_date" timestamp(6),
  "data_source" varchar2(1020),
  "has_img" varchar2(1020),
  "read_times" numeric(10),
  "title" varchar2(1020)
);

CREATE TABLE "key_project_conf" (
  "id" varchar2(128) NOT NULL,
  "bureau_id" varchar2(1020),
  "complete_rate" varchar2(1020),
  "construction_scale" varchar2(1020),
  "is_deleted" numeric(1),
  "start_year" varchar2(1020),
  "end_year" varchar2(1020),
  "now_investment" varchar2(1020),
  "progress" varchar2(1020),
  "project_name" varchar2(1020),
  "situation" numeric(10),
  "sort_num" numeric(10),
  "total_investment" varchar2(1020),
  "update_date" timestamp(6),
  "year_investment" varchar2(1020)
);

CREATE TABLE "land_approval_conf" (
  "id" varchar2(128) NOT NULL,
  "area_size" varchar2(1020),
  "bid_man" varchar2(1020),
  "bureau_id" varchar2(1020),
  "is_deleted" numeric(1),
  "land_code" varchar2(1020),
  "position" varchar2(1020),
  "situation" numeric(10),
  "sort_num" numeric(10),
  "update_date" timestamp(6)
);

CREATE TABLE "land_grant_sms" (
  "id" varchar2(128) NOT NULL,
  "create_time" timestamp(6),
  "is_deleted" numeric DEFAULT 0,
  "is_remind" numeric(1),
  "is_send" numeric(1),
  "land_grant_id" varchar2(1020),
  "mobile" varchar2(1020),
  "send_date" timestamp(6),
  "template_code" varchar2(1020)
);

CREATE TABLE "lc_comment" (
  "id" varchar2(128) NOT NULL,
  "certkeygov" varchar2(1020),
  "createdate" timestamp(6),
  "evaluatecode" varchar2(1020),
  "hallid" varchar2(1020),
  "receivenumer" varchar2(1020),
  "receivedparams" varchar2(16000),
  "regioncode" varchar2(1020),
  "regionname" varchar2(1020),
  "taskcode" varchar2(1020),
  "taskname" varchar2(1020),
  "username" varchar2(1020),
  "userprop" varchar2(1020),
  "winid" varchar2(1020),
  "windowcode" varchar2(1020)
);

CREATE TABLE "leave_apply_form" (
  "id" varchar2(128) NOT NULL,
  "apply_person" varchar2(1020),
  "apply_person_bureau" varchar2(1020),
  "apply_status" varchar2(1020),
  "apply_time" varchar2(1020),
  "approval_options" varchar2(1020),
  "approval_result" varchar2(1020),
  "approval_time" varchar2(1020),
  "create_time" varchar2(1020),
  "end_time" varchar2(1020),
  "is_self" varchar2(1020),
  "reason" varchar2(1020),
  "start_time" varchar2(1020),
  "true_apply_person" varchar2(1020),
  "true_apply_person_bureau" varchar2(1020),
  "type" varchar2(1020)
);

CREATE TABLE "lh_instance_log" (
  "id" varchar2(128) NOT NULL,
  "instanceid" varchar2(1020),
  "syncapp" varchar2(1020),
  "syncdate" timestamp(6),
  "syncflag" numeric(1)
);

CREATE TABLE "log_sync_ygfg" (
  "id" varchar2(128) NOT NULL,
  "createtime" timestamp(6),
  "spm_instance_id" varchar2(1020),
  "is_succeed" numeric(1)
);

CREATE TABLE "manage_work_time" (
  "id" varchar2(128) NOT NULL,
  "afternoon_end_time" varchar2(1020),
  "afternoon_start_time" varchar2(1020),
  "morning_end_time" varchar2(1020),
  "morning_start_time" varchar2(1020)
);

CREATE TABLE "material_signature_record" (
  "id" varchar2(128) NOT NULL,
  "annex_id" varchar2(1020),
  "createtime" timestamp(6),
  "declare_id" varchar2(1020),
  "operator" varchar2(1020),
  "operator_id" varchar2(1020),
  "signature_file_id" varchar2(1020),
  "source_file_id" varchar2(1020)
);

CREATE TABLE "new_add_company_conf" (
  "id" varchar2(128) NOT NULL,
  "bureau_id" varchar2(1020),
  "company_name" varchar2(1020),
  "is_deleted" numeric(1),
  "shxy_code" varchar2(1020),
  "sort_num" numeric(10),
  "update_date" timestamp(6)
);

CREATE TABLE "org_person_extend" (
  "id" varchar2(128) NOT NULL,
  "createtime" timestamp(6),
  "email" varchar2(1020),
  "last_login_time" timestamp(6),
  "mobile" varchar2(1020),
  "ssoid" varchar2(1020),
  "wechat_header_icon" varchar2(1020),
  "wechat_name" varchar2(1020),
  "wechat_openid" varchar2(1020)
);

CREATE TABLE "person_house_info" (
  "id" varchar2(128) NOT NULL,
  "contractid" varchar2(1020),
  "czh" varchar2(1020),
  "family" varchar2(1020),
  "fcyt" varchar2(1020),
  "idcard" varchar2(1020),
  "mj" varchar2(1020),
  "zl" varchar2(1020),
  "name" varchar2(1020),
  "tc" varchar2(1020),
  "taicangtc" varchar2(1020)
);

CREATE TABLE "project_analyze_declare" (
  "id" varchar2(128) NOT NULL,
  "declaresn" varchar2(1020),
  "finishtime" timestamp(6),
  "stateflag" varchar2(1020),
  "excel_project_id" varchar2(128),
  "businessid" varchar2(1020)
);

CREATE TABLE "project_analyze_excel" (
  "id" varchar2(128) NOT NULL,
  "bureau_id" varchar2(1020),
  "bureau_name" varchar2(1020),
  "createdate" timestamp(6),
  "fileid" varchar2(1020),
  "filename" varchar2(1020),
  "filetype" varchar2(1020),
  "person_id" varchar2(1020),
  "person_name" varchar2(1020)
);

CREATE TABLE "project_analyze_project" (
  "id" varchar2(128) NOT NULL,
  "corporatetype" varchar2(1020),
  "endtime" varchar2(1020),
  "enpregistercapital" varchar2(1020),
  "enpregisterdate" varchar2(1020),
  "faren" varchar2(1020),
  "investmentamount" varchar2(1020),
  "majorprojectlevel" varchar2(1020),
  "majorprojectname" varchar2(1020),
  "product" varchar2(1020),
  "projectarea" varchar2(1020),
  "projectcontact" varchar2(1020),
  "projectcurrency" varchar2(1020),
  "projectinfo" varchar2(1020),
  "projectinvestor" varchar2(1020),
  "projectname" varchar2(1020),
  "projectphone" varchar2(1020),
  "projectproperty" varchar2(1020),
  "projectsize" varchar2(1020),
  "projecttype" varchar2(1020),
  "registeramount" varchar2(1020),
  "sourcetype" varchar2(1020),
  "spmunifiedid" varchar2(1020),
  "starttime" varchar2(1020),
  "track" varchar2(1020),
  "trade" varchar2(1020),
  "creditcode" varchar2(1020),
  "upload_log_id" varchar2(128)
);

CREATE TABLE "project_base_info" (
  "deal_code" varchar2(1020) NOT NULL,
  "abroad_chinese_investment" varchar2(1020),
  "abroad_project_address" varchar2(1024),
  "apply_project_name" varchar2(1020),
  "area_code" varchar2(1020),
  "area_detail_code" varchar2(1020),
  "area_detial" varchar2(4096),
  "area_name" varchar2(1024),
  "audit_type" varchar2(1020),
  "contact" varchar2(1020),
  "contact_email" varchar2(1020),
  "contact_tel" varchar2(1020),
  "czzjly" varchar2(1020),
  "exchange_time" varchar2(1020),
  "foreign_address" varchar2(2000),
  "foreign_approve_num" varchar2(1020),
  "foreign_building_area" varchar2(1020),
  "foreign_capital" varchar2(1020),
  "foreign_capital_dollar" varchar2(1020),
  "foreign_capital_rate" varchar2(1020),
  "foreign_change_reason" varchar2(16000),
  "foreign_china_percent" varchar2(1020),
  "foreign_dept_address" varchar2(1020),
  "foreign_dept_nature" varchar2(2000),
  "foreign_equipment_num" varchar2(4000),
  "foreign_fax" varchar2(1020),
  "foreign_foreign_percent" varchar2(1020),
  "foreign_investment_way" varchar2(1020),
  "foreign_involve_security" varchar2(1020),
  "foreign_is_add_equipment" varchar2(1020),
  "foreign_is_add_investment" varchar2(1020),
  "foreign_is_have_dept" varchar2(1020),
  "foreign_is_same" varchar2(1020),
  "foreign_land_area" varchar2(1020),
  "foreign_land_way" varchar2(1020),
  "foreign_management" varchar2(8000),
  "foreign_policy_item" varchar2(1020),
  "foreign_policy_type" varchar2(1020),
  "foreign_project_type" varchar2(1020),
  "foreign_remark" varchar2(4096),
  "foreign_security_num" varchar2(1020),
  "foreign_tel" varchar2(1020),
  "foreign_total_dollar" varchar2(1020),
  "foreign_total_rate" varchar2(1020),
  "frxz" varchar2(1020),
  "industry" varchar2(1020),
  "investor" varchar2(1024),
  "investor_capital" varchar2(1020),
  "investor_capital_percent" varchar2(1020),
  "investor_capital_type" varchar2(1020),
  "investor_country" varchar2(1020),
  "is_foreign" varchar2(1020),
  "is_validity" varchar2(1020),
  "isjgxm" varchar2(1020),
  "lhjsgmdw" varchar2(1020),
  "lhjsgmdw2" varchar2(1020),
  "lhjsgmdw3" varchar2(1020),
  "lhjsgmlb" varchar2(1020),
  "lhjsgmlb2" varchar2(1020),
  "lhjsgmlb3" varchar2(1020),
  "lhjsgmsz" varchar2(1020),
  "lhjsgmsz2" varchar2(1020),
  "lhjsgmsz3" varchar2(1020),
  "nydmj" varchar2(1020),
  "person_certno" varchar2(1020),
  "person_certtype" varchar2(1020),
  "project_address" varchar2(1020),
  "project_dept" varchar2(1020),
  "project_endtime" varchar2(1020),
  "project_no" varchar2(1020),
  "project_property" varchar2(1020),
  "project_starttime" varchar2(1020),
  "project_type" varchar2(1020),
  "scale_content" varchar2(8000),
  "the_industry" varchar2(1020),
  "total_money" varchar2(1020),
  "xmzbj" varchar2(1020),
  "xzydmj" varchar2(1020),
  "ydmj" varchar2(1020),
  "zjly" varchar2(1020)
);

CREATE TABLE "project_item_info" (
  "item_uuid" varchar2(1020) NOT NULL,
  "is_validity" varchar2(1020),
  "item_code" varchar2(1020),
  "item_name" varchar2(1020),
  "parent_unit_id" varchar2(1020),
  "senddate" varchar2(1020),
  "unit_areacode" varchar2(1020),
  "unit_id" varchar2(1020),
  "unit_name" varchar2(1020),
  "dept_yw_id" varchar2(1020)
);

CREATE TABLE "project_temp_sel" (
  "id" varchar2(128) NOT NULL,
  "invitedid" varchar2(128)
);

CREATE TABLE "project_zj_fabao_form" (
  "id" varchar2(128) NOT NULL,
  "biaoduanguid" varchar2(1020),
  "biaoduanname" varchar2(1020),
  "biaoduanno" varchar2(1020),
  "cbrmc" varchar2(1020),
  "declareinfoid" varchar2(1020),
  "dingbiaoreason" varchar2(1020),
  "glmm" varchar2(1020),
  "gongqi" varchar2(1020),
  "gsmc" varchar2(1020),
  "jg" varchar2(1020),
  "pfm" varchar2(1020),
  "pushdate" varchar2(1020),
  "pushmsg" varchar2(1020),
  "pushstate" varchar2(1020),
  "xmjl" varchar2(1020),
  "xmjlzzdj" varchar2(1020),
  "xmmc" varchar2(1020),
  "zcb" varchar2(1020),
  "zcbh" varchar2(1020),
  "zjbbh" varchar2(1020),
  "zsbh" varchar2(1020),
  "zzdj" varchar2(1020),
  "remark" varchar2(1020),
  "dzh" varchar2(1020),
  "recordtime" timestamp(6)
);

CREATE TABLE "project_zj_fabao_info" (
  "id" varchar2(128) NOT NULL,
  "bd_jian_zhu_mian_ji" varchar2(1020),
  "biao_duan_guid" varchar2(1020),
  "biao_duan_name" varchar2(1020),
  "biao_duan_no" varchar2(1020),
  "fa_bao_name" varchar2(1020),
  "fa_bao_no" varchar2(1020),
  "jian_she_dan_wei" varchar2(1020),
  "jiao_yi_detail" varchar2(1020),
  "prj_password" varchar2(1020),
  "project_bh" varchar2(1020),
  "project_jiao_yi_type" varchar2(1020),
  "tou_zi_gu_suan" varchar2(1020),
  "unit_project_desp" varchar2(1020)
);

CREATE TABLE "project_zj_fabao_sync" (
  "id" varchar2(128) NOT NULL,
  "sync_date" varchar2(1020) NOT NULL
);

CREATE TABLE "publicsecurity_form_catalog" (
  "id" varchar2(128) NOT NULL,
  "create_time" timestamp(6),
  "is_deleted" numeric(1),
  "fileid" varchar2(1020),
  "filloutform_address" varchar2(1020),
  "form_name" varchar2(1020),
  "is_enable" varchar2(1020),
  "configuration_id" varchar2(128)
);

CREATE TABLE "public_api_info" (
  "id" varchar2(128) NOT NULL,
  "api_code" varchar2(1020),
  "api_method" varchar2(1020),
  "api_name" varchar2(1020),
  "api_type" varchar2(1020),
  "api_url" varchar2(1020),
  "is_delete" numeric DEFAULT 0,
  "post_content" clob,
  "post_type" varchar2(1020),
  "is_record_log" numeric(1),
  "result_content" clob
);

CREATE TABLE "public_api_log" (
  "id" varchar2(128) NOT NULL,
  "createtime" timestamp(6),
  "post_content" clob,
  "resultcontent" clob,
  "result_status" varchar2(1020),
  "api_id" varchar2(128)
);

CREATE TABLE "public_engineering_procurement" (
  "id" varchar2(128) NOT NULL,
  "bid_amount" varchar2(1020),
  "bid_date" timestamp(6),
  "bureau_id" varchar2(1020),
  "construction_unit_name" varchar2(1020),
  "is_deleted" numeric(1),
  "level_type" numeric(10),
  "project_name" varchar2(1020),
  "public_type" numeric(10),
  "sort_num" numeric(10),
  "successful_bidder_name" varchar2(1020),
  "successful_bidder_short_name" varchar2(1020)
);

CREATE TABLE "public_procurement" (
  "id" varchar2(128) NOT NULL,
  "bid_amount" varchar2(1020),
  "bureau_id" varchar2(1020),
  "company_name" varchar2(1020),
  "construction_unit_name" varchar2(1020),
  "day" varchar2(1020),
  "is_deleted" numeric(1),
  "project_name" varchar2(1020),
  "public_type" varchar2(1020),
  "sort_num" numeric(10)
);

CREATE TABLE "public_thrcapital_transaction" (
  "id" varchar2(128) NOT NULL,
  "bureau_id" varchar2(1020),
  "deal_amount" varchar2(1020),
  "deal_date" timestamp(6),
  "dealer_name" varchar2(1020),
  "is_deleted" numeric(1),
  "project_name" varchar2(1020),
  "sort_num" numeric(10),
  "transferor_name" varchar2(1020)
);

CREATE TABLE "qcode_info" (
  "id" varchar2(128) NOT NULL,
  "createtime" timestamp(6),
  "is_deleted" numeric(1),
  "description" varchar2(1020),
  "file_path" varchar2(1020),
  "qcode_id" varchar2(1020),
  "qcode_region" varchar2(1020),
  "updatetime" timestamp(6)
);

CREATE TABLE "qrtz_blob_triggers" (
  "sched_name" varchar2(120) NOT NULL,
  "trigger_name" varchar2(200) NOT NULL,
  "trigger_group" varchar2(200) NOT NULL,
  "blob_data" blob
);

CREATE TABLE "qrtz_calendars" (
  "sched_name" varchar2(120) NOT NULL,
  "calendar_name" varchar2(200) NOT NULL,
  "calendar" blob NOT NULL
);

CREATE TABLE "qrtz_cron_triggers" (
  "sched_name" varchar2(120) NOT NULL,
  "trigger_name" varchar2(200) NOT NULL,
  "trigger_group" varchar2(200) NOT NULL,
  "cron_expression" varchar2(120) NOT NULL,
  "time_zone_id" varchar2(80)
);

CREATE TABLE "qrtz_fired_triggers" (
  "sched_name" varchar2(120) NOT NULL,
  "entry_id" varchar2(95) NOT NULL,
  "trigger_name" varchar2(200) NOT NULL,
  "trigger_group" varchar2(200) NOT NULL,
  "instance_name" varchar2(200) NOT NULL,
  "fired_time" numeric(13) NOT NULL,
  "sched_time" numeric(13) NOT NULL,
  "priority" numeric(13) NOT NULL,
  "state" varchar2(16) NOT NULL,
  "job_name" varchar2(200),
  "job_group" varchar2(200),
  "is_nonconcurrent" varchar2(1),
  "requests_recovery" varchar2(1)
);

CREATE TABLE "qrtz_job_details" (
  "sched_name" varchar2(120) NOT NULL,
  "job_name" varchar2(200) NOT NULL,
  "job_group" varchar2(200) NOT NULL,
  "description" varchar2(250),
  "job_class_name" varchar2(250) NOT NULL,
  "is_durable" varchar2(1) NOT NULL,
  "is_nonconcurrent" varchar2(1) NOT NULL,
  "is_update_data" varchar2(1) NOT NULL,
  "requests_recovery" varchar2(1) NOT NULL,
  "job_data" blob
);

CREATE TABLE "qrtz_locks" (
  "sched_name" varchar2(120) NOT NULL,
  "lock_name" varchar2(40) NOT NULL
);

CREATE TABLE "qrtz_paused_trigger_grps" (
  "sched_name" varchar2(120) NOT NULL,
  "trigger_group" varchar2(200) NOT NULL
);

CREATE TABLE "qrtz_scheduler_state" (
  "sched_name" varchar2(120) NOT NULL,
  "instance_name" varchar2(200) NOT NULL,
  "last_checkin_time" numeric(13) NOT NULL,
  "checkin_interval" numeric(13) NOT NULL
);

CREATE TABLE "qrtz_simple_triggers" (
  "sched_name" varchar2(120) NOT NULL,
  "trigger_name" varchar2(200) NOT NULL,
  "trigger_group" varchar2(200) NOT NULL,
  "repeat_count" numeric(7) NOT NULL,
  "repeat_interval" numeric(12) NOT NULL,
  "times_triggered" numeric(10) NOT NULL
);

CREATE TABLE "qrtz_simprop_triggers" (
  "sched_name" varchar2(120) NOT NULL,
  "trigger_name" varchar2(200) NOT NULL,
  "trigger_group" varchar2(200) NOT NULL,
  "str_prop_1" varchar2(512),
  "str_prop_2" varchar2(512),
  "str_prop_3" varchar2(512),
  "int_prop_1" numeric(10),
  "int_prop_2" numeric(10),
  "long_prop_1" numeric(13),
  "long_prop_2" numeric(13),
  "dec_prop_1" numeric(13,4),
  "dec_prop_2" numeric(13,4),
  "bool_prop_1" varchar2(1),
  "bool_prop_2" varchar2(1)
);

CREATE TABLE "qrtz_triggers" (
  "sched_name" varchar2(120) NOT NULL,
  "trigger_name" varchar2(200) NOT NULL,
  "trigger_group" varchar2(200) NOT NULL,
  "job_name" varchar2(200) NOT NULL,
  "job_group" varchar2(200) NOT NULL,
  "description" varchar2(250),
  "next_fire_time" numeric(13),
  "prev_fire_time" numeric(13),
  "priority" numeric(13),
  "trigger_state" varchar2(16) NOT NULL,
  "trigger_type" varchar2(8) NOT NULL,
  "start_time" numeric(13) NOT NULL,
  "end_time" numeric(13),
  "calendar_name" varchar2(200),
  "misfire_instr" numeric(2),
  "job_data" blob
);

CREATE TABLE "scheduler_job_info" (
  "id" varchar2(128) NOT NULL,
  "crondesc" varchar2(1020),
  "cronexpression" varchar2(1020),
  "cronjob" numeric(1),
  "jobclass" varchar2(1020),
  "jobgroup" varchar2(1020),
  "jobname" varchar2(1020),
  "nexttime" numeric(19),
  "previoustime" numeric(19),
  "remark" varchar2(1020),
  "repeattime" numeric(19),
  "schedulername" varchar2(1020),
  "status" numeric(10)
);

CREATE TABLE "scheduler_job_log" (
  "id" varchar2(128) NOT NULL,
  "errormsg" varchar2(1020),
  "executeresult" numeric(1),
  "executetime" numeric(19),
  "jobclass" varchar2(1020),
  "jobgroup" varchar2(1020),
  "jobname" varchar2(1020),
  "schedulername" varchar2(1020),
  "triggertime" timestamp(6)
);

CREATE TABLE "security_form_configuration" (
  "id" varchar2(128) NOT NULL,
  "is_accept" numeric(1) DEFAULT 0,
  "is_bind_business" numeric(1) DEFAULT 0,
  "is_bind_businesss" numeric(1) DEFAULT 0,
  "catalogname" varchar2(1020),
  "catalog_type" varchar2(1020),
  "code" varchar2(1020),
  "cover" varchar2(1020),
  "createtime" timestamp(6),
  "is_delete" numeric(1),
  "depthcode" varchar2(1020),
  "directoryid" varchar2(1020),
  "enable" numeric(1),
  "externallinks" varchar2(1020),
  "icon" varchar2(1020),
  "parentcode" varchar2(1020),
  "is_show" numeric DEFAULT 1,
  "sort" numeric(10),
  "svg" varchar2(1020)
);

CREATE TABLE "send_message_conf" (
  "id" varchar2(128) NOT NULL,
  "approval_state" numeric(1),
  "powerbusiness_name" varchar2(1020),
  "createtime" timestamp(6),
  "isdelete" numeric(1),
  "message_type" varchar2(1020),
  "powerbusiness_id" varchar2(1020),
  "register" numeric(1),
  "isstart" numeric(1),
  "address" varchar2(1020)
);

CREATE TABLE "send_message_filter" (
  "id" varchar2(128) NOT NULL,
  "yw_id" varchar2(200)
);

CREATE TABLE "send_more_msg" (
  "id" varchar2(128) NOT NULL,
  "powerbusiness_name" varchar2(1020),
  "createtime" timestamp(6),
  "licensename" varchar2(1020),
  "message_type" varchar2(1020),
  "isdelete" numeric(1),
  "send_two" numeric(1),
  "isstart" numeric(1),
  "templete_code" varchar2(1020)
);

CREATE TABLE "sfz_instance_log" (
  "id" varchar2(128) NOT NULL,
  "instanceid" varchar2(1020),
  "syncapp" varchar2(1020),
  "syncdate" timestamp(6),
  "syncflag" numeric(1)
);

CREATE TABLE "sgxk_info" (
  "id" varchar2(128) NOT NULL,
  "is_deleted" numeric DEFAULT 0,
  "fzrq" varchar2(1020),
  "htjg" varchar2(1020),
  "htjgrq" varchar2(1020),
  "htkgrq" varchar2(1020),
  "jldw" varchar2(1020),
  "jldwzzjgdm" varchar2(1020),
  "jsdwmc" varchar2(1020),
  "jsdz" varchar2(1020),
  "jsgm" varchar2(1020),
  "kcdw" varchar2(1020),
  "sgdw" varchar2(1020),
  "sgdwlxdh" varchar2(1020),
  "sgdwzzjgdm" varchar2(1020),
  "sgxkz" varchar2(1020),
  "ssqy" varchar2(1020),
  "xmjl" varchar2(1020),
  "xmmc" varchar2(1020),
  "xmzj" varchar2(1020),
  "yyzzzch" varchar2(1020)
);

CREATE TABLE "signature_persons" (
  "id" varchar2(128) NOT NULL,
  "instance_id" varchar2(1020),
  "person_id" varchar2(1020),
  "person_name" varchar2(1020)
);

CREATE TABLE "spy_record" (
  "id" varchar2(128) NOT NULL,
  "address" varchar2(1020),
  "classname" varchar2(1020),
  "code" varchar2(1020),
  "description" varchar2(1020),
  "duration" numeric(19),
  "error" numeric(1),
  "header" clob,
  "ip" varchar2(1020),
  "message" varchar2(8000),
  "method" varchar2(1020),
  "methodname" varchar2(1020),
  "name" varchar2(1020),
  "originaladdress" varchar2(1020),
  "parameter" varchar2(1020),
  "pid" varchar2(1020),
  "requestbody" varchar2(1020),
  "response" clob,
  "spydate" timestamp(6),
  "type" varchar2(1020),
  "bureaucode" varchar2(1020)
);

CREATE TABLE "sso_ent_user" (
  "id" varchar2(128) NOT NULL,
  "address" varchar2(1020),
  "is_auth" varchar2(4),
  "card_id" varchar2(1020),
  "login_name" varchar2(1020),
  "mobile" varchar2(1020),
  "name" varchar2(1020),
  "org_number" varchar2(1020),
  "phone" varchar2(1020),
  "real_name" varchar2(1020),
  "reg_number" varchar2(1020),
  "reg_orgname" varchar2(1020),
  "scope" varchar2(1020),
  "sex" varchar2(4),
  "type" varchar2(4),
  "user_type" varchar2(4)
);

CREATE TABLE "sso_user" (
  "id" varchar2(128) NOT NULL,
  "is_auth" varchar2(4),
  "card_id" varchar2(1020),
  "code" varchar2(1020),
  "email" varchar2(1020),
  "head_ship" varchar2(1020),
  "login_name" varchar2(1020),
  "mobile" varchar2(1020),
  "name" varchar2(1020),
  "phone" varchar2(1020),
  "post" varchar2(1020),
  "qq" varchar2(1020),
  "user_type" varchar2(4),
  "uuid" varchar2(1020),
  "create_datetime" timestamp(6)
);

CREATE TABLE "sso_web_user" (
  "id" varchar2(128) NOT NULL,
  "authenticate" numeric(1) NOT NULL,
  "createtime" timestamp(6),
  "idcard" varchar2(1020),
  "lastlogintime" timestamp(6),
  "mobile" varchar2(1020),
  "name" varchar2(1020),
  "openid" varchar2(1020),
  "sex" varchar2(1020)
);

CREATE TABLE "sync_approval_instance_log" (
  "id" varchar2(128) NOT NULL,
  "instanceid" varchar2(1020),
  "syncapp" varchar2(1020),
  "syncdate" timestamp(6),
  "syncflag" numeric(1)
);

CREATE TABLE "sync_error_info" (
  "id" varchar2(128) NOT NULL,
  "createtime" timestamp(6),
  "error_msg" varchar2(1020),
  "row_guid" varchar2(1020),
  "task_name" varchar2(1020)
);

CREATE TABLE "sync_pro_approveitem" (
  "id" varchar2(128) NOT NULL,
  "approveitemguid" varchar2(1020),
  "createtime" timestamp(6),
  "item_code" varchar2(1020),
  "item_name" varchar2(1020),
  "item_uuid" varchar2(1020),
  "parent_unit_id" varchar2(1020),
  "unit_areacode" varchar2(1020),
  "unit_id" varchar2(1020),
  "unit_name" varchar2(1020),
  "unit_num" varchar2(1020)
);

CREATE TABLE "sync_ql_info_log" (
  "id" varchar2(128) NOT NULL,
  "create_date" timestamp(6),
  "info_id" varchar2(1020),
  "person_name" varchar2(1020),
  "relannx_id" varchar2(1020),
  "is_success" numeric(1),
  "tab_name" varchar2(1020),
  "update_type" varchar2(1020)
);

CREATE TABLE "sync_record_info" (
  "id" varchar2(128) NOT NULL,
  "snyc_time" timestamp(6)
);

CREATE TABLE "sys_config" (
  "config_id" numeric(20) NOT NULL,
  "config_name" varchar2(100),
  "config_key" varchar2(100),
  "config_value" varchar2(100),
  "config_type" char(1) DEFAULT 'N',
  "create_by" varchar2(64),
  "create_time" date,
  "update_by" varchar2(64),
  "update_time" date,
  "remark" varchar2(500)
);

CREATE TABLE "sys_dept" (
  "dept_id" numeric(20) NOT NULL,
  "parent_id" numeric(20) DEFAULT 0,
  "ancestors" varchar2(50),
  "dept_name" varchar2(100),
  "order_num" numeric(4) DEFAULT 0,
  "leader" varchar2(20),
  "phone" varchar2(30),
  "email" varchar2(50),
  "status" char(1) DEFAULT '0',
  "del_flag" char(1) DEFAULT '0',
  "create_by" varchar2(64),
  "create_time" date,
  "update_by" varchar2(64),
  "update_time" date,
  "agency_id" nvarchar2(32)
);

CREATE TABLE "sys_dict_data" (
  "dict_code" numeric(20) NOT NULL,
  "dict_sort" numeric(4) DEFAULT 0,
  "dict_label" varchar2(100),
  "dict_value" varchar2(100),
  "dict_type" varchar2(100),
  "css_class" varchar2(100),
  "list_class" varchar2(100),
  "is_default" char(1) DEFAULT 'N',
  "status" char(1) DEFAULT '0',
  "create_by" varchar2(64),
  "create_time" date,
  "update_by" varchar2(64),
  "update_time" date,
  "remark" varchar2(500)
);

CREATE TABLE "sys_dict_type" (
  "dict_id" numeric(20) NOT NULL,
  "dict_name" varchar2(100),
  "dict_type" varchar2(100),
  "status" char(1) DEFAULT '0',
  "create_by" varchar2(64),
  "create_time" date,
  "update_by" varchar2(64),
  "update_time" date,
  "remark" varchar2(500)
);

CREATE TABLE "sys_error_log_info" (
  "id" varchar2(128) NOT NULL,
  "createtime" timestamp(6),
  "error_content" clob,
  "request_ip" varchar2(1020),
  "request_param" clob
);

CREATE TABLE "sys_example_entity" (
  "id" varchar2(128) NOT NULL,
  "create_time" timestamp(6),
  "is_deleted" numeric(1) NOT NULL,
  "order_num" numeric(10) NOT NULL,
  "update_time" timestamp(6),
  "code" varchar2(200),
  "name" varchar2(200)
);

CREATE TABLE "sys_file" (
  "id" varchar2(128) NOT NULL,
  "create_datetime" timestamp(6),
  "create_personid" varchar2(128),
  "create_personname" varchar2(120),
  "create_persontype" varchar2(40),
  "is_encrypt" numeric(1),
  "file_name" varchar2(1020),
  "file_path" varchar2(1020),
  "file_size" numeric(19),
  "file_type" varchar2(80),
  "is_zip" numeric(1)
);

CREATE TABLE "sys_file_object" (
  "id" varchar2(128) NOT NULL,
  "attribute_type" varchar2(80),
  "file_id" varchar2(128),
  "is_marked" varchar2(1020),
  "object_id" varchar2(128),
  "object_type" varchar2(80),
  "original_fileid" varchar2(200),
  "tax_aotu_archive" numeric DEFAULT 0,
  "is_valid" numeric(1),
  "log_id" varchar2(1020)
);

CREATE TABLE "sys_job" (
  "job_id" numeric(20) NOT NULL,
  "job_name" varchar2(64) NOT NULL,
  "job_group" varchar2(64) NOT NULL,
  "invoke_target" varchar2(500) NOT NULL,
  "cron_expression" varchar2(255),
  "misfire_policy" varchar2(20) DEFAULT '3',
  "concurrent" char(1) DEFAULT '1',
  "status" char(1) DEFAULT '0',
  "create_by" varchar2(64),
  "create_time" date,
  "update_by" varchar2(64),
  "update_time" date,
  "remark" varchar2(500)
);

CREATE TABLE "sys_job_log" (
  "job_log_id" numeric(20) NOT NULL,
  "job_name" varchar2(64) NOT NULL,
  "job_group" varchar2(64) NOT NULL,
  "invoke_target" varchar2(500) NOT NULL,
  "job_message" varchar2(500),
  "status" char(1) DEFAULT '0',
  "exception_info" varchar2(2000),
  "create_time" date
);

CREATE TABLE "sys_logininfor" (
  "info_id" numeric(20) NOT NULL,
  "user_name" varchar2(50),
  "ipaddr" varchar2(128),
  "login_location" varchar2(255),
  "browser" varchar2(50),
  "os" varchar2(50),
  "status" char(1) DEFAULT '0',
  "msg" varchar2(255),
  "login_time" date
);

CREATE TABLE "sys_log_info" (
  "id" varchar2(128) NOT NULL,
  "createtime" timestamp(6),
  "op_content" varchar2(1020),
  "op_type" varchar2(1020),
  "op_user_id" varchar2(1020),
  "op_user_name" varchar2(1020)
);

CREATE TABLE "sys_menu" (
  "menu_id" numeric(20) NOT NULL,
  "menu_name" varchar2(50) NOT NULL,
  "parent_id" numeric(20) DEFAULT 0,
  "order_num" numeric(4) DEFAULT 0,
  "path" varchar2(200),
  "component" varchar2(255),
  "query" varchar2(255),
  "is_frame" numeric(1) DEFAULT 1,
  "is_cache" numeric(1) DEFAULT 0,
  "menu_type" char(1),
  "visible" char(1) DEFAULT 0,
  "status" char(1) DEFAULT 0,
  "perms" varchar2(100),
  "icon" varchar2(100) DEFAULT '#',
  "create_by" varchar2(64),
  "create_time" date,
  "update_by" varchar2(64),
  "update_time" date,
  "remark" varchar2(500)
);

CREATE TABLE "sys_message" (
  "id" varchar2(128) NOT NULL,
  "code" varchar2(1020),
  "createtime" timestamp(6),
  "params" varchar2(1020),
  "status" varchar2(1020)
);

CREATE TABLE "sys_message_inbox" (
  "id" varchar2(128) NOT NULL,
  "contact" varchar2(1020),
  "is_delete" numeric(1),
  "deletetime" timestamp(6),
  "failure_msg" varchar2(1020),
  "message_content" varchar2(1020),
  "message_title" varchar2(1020),
  "is_read" numeric(1),
  "read_time" timestamp(6),
  "receiver_id" varchar2(1020),
  "receiver_name" varchar2(1020),
  "is_remind" numeric(1),
  "status" varchar2(1020),
  "type" varchar2(1020),
  "sys_msg_id" varchar2(128),
  "createtime" timestamp(6)
);

CREATE TABLE "sys_message_setting" (
  "id" varchar2(128) NOT NULL,
  "required_type" varchar2(1020),
  "is_required" numeric(1),
  "updatetime" timestamp(6),
  "user_id" varchar2(1020),
  "templete_id" varchar2(128)
);

CREATE TABLE "sys_message_templete" (
  "id" varchar2(128) NOT NULL,
  "code" varchar2(1020),
  "createtime" timestamp(6),
  "is_delete" numeric(1),
  "forward_type" varchar2(1020),
  "message_type" varchar2(1020),
  "is_site_required" numeric(1),
  "site_templete" varchar2(4000),
  "is_sms_required" numeric(1),
  "sms_templete" varchar2(4000),
  "title" varchar2(1020),
  "is_miniprogrem_required" numeric DEFAULT 0,
  "mini_program_templete" varchar2(1020),
  "mini_program_templete_id" varchar2(1020),
  "cxz_sms_templete_id" varchar2(1020),
  "lh_sms_templete_id" varchar2(1020),
  "sms_templete_id" varchar2(1020),
  "inberval_time" varchar2(1020),
  "is_limittime" numeric DEFAULT 0,
  "max_time" varchar2(1020),
  "is_preventblast" numeric DEFAULT 0
);

CREATE TABLE "sys_notice" (
  "notice_id" numeric(20) NOT NULL,
  "notice_title" varchar2(50) NOT NULL,
  "notice_type" char(1) NOT NULL,
  "notice_content" clob,
  "status" char(1) DEFAULT '0',
  "create_by" varchar2(64),
  "create_time" date,
  "update_by" varchar2(64),
  "update_time" date,
  "remark" varchar2(255)
);

CREATE TABLE "sys_oper_log" (
  "oper_id" numeric(20) NOT NULL,
  "title" varchar2(50),
  "business_type" numeric(2) DEFAULT 0,
  "method" varchar2(100),
  "request_method" varchar2(10),
  "operator_type" numeric(1) DEFAULT 0,
  "oper_name" varchar2(50),
  "dept_name" varchar2(50),
  "oper_url" varchar2(255),
  "oper_ip" varchar2(128),
  "oper_location" varchar2(255),
  "oper_param" varchar2(2000),
  "json_result" varchar2(2000),
  "status" numeric(1) DEFAULT 0,
  "error_msg" varchar2(2000),
  "cost_time" numeric(20) DEFAULT 0,
  "oper_time" date
);

CREATE TABLE "sys_pdf_object" (
  "id" varchar2(128) NOT NULL,
  "attribute_type" varchar2(80),
  "file_id" varchar2(128),
  "is_marked" varchar2(1020),
  "object_id" varchar2(128),
  "object_type" varchar2(80),
  "original_fileid" varchar2(200),
  "type" varchar2(1020),
  "is_valid" numeric(1)
);

CREATE TABLE "sys_platform_properties" (
  "id" varchar2(128) NOT NULL,
  "createtime" timestamp(6),
  "properties_catlog" varchar2(1020),
  "properties_desc" varchar2(1020),
  "properties_name" varchar2(1020),
  "properties_value" varchar2(1020),
  "updatetime" timestamp(6)
);

CREATE TABLE "sys_post" (
  "post_id" numeric(20) NOT NULL,
  "post_code" varchar2(64) NOT NULL,
  "post_name" varchar2(50) NOT NULL,
  "post_sort" numeric(4) NOT NULL,
  "status" char(1) NOT NULL,
  "create_by" varchar2(64),
  "create_time" date,
  "update_by" varchar2(64),
  "update_time" date,
  "remark" varchar2(500)
);

CREATE TABLE "sys_properties" (
  "id" varchar2(128) NOT NULL,
  "properties_code" varchar2(1020),
  "properties_desc" varchar2(1020),
  "properties_name" varchar2(1020),
  "properties_value" varchar2(1020)
);

CREATE TABLE "sys_role" (
  "role_id" numeric(20) NOT NULL,
  "role_name" varchar2(30) NOT NULL,
  "role_key" varchar2(100) NOT NULL,
  "role_sort" numeric(4) NOT NULL,
  "data_scope" char(1) DEFAULT '1',
  "menu_check_strictly" numeric(1) DEFAULT 1,
  "dept_check_strictly" numeric(1) DEFAULT 1,
  "status" char(1) NOT NULL,
  "del_flag" char(1) DEFAULT '0',
  "create_by" varchar2(64),
  "create_time" date,
  "update_by" varchar2(64),
  "update_time" date,
  "remark" varchar2(500)
);

CREATE TABLE "sys_role_dept" (
  "role_id" numeric(20) NOT NULL,
  "dept_id" numeric(20) NOT NULL
);

CREATE TABLE "sys_role_menu" (
  "role_id" numeric(20) NOT NULL,
  "menu_id" numeric(20) NOT NULL
);

CREATE TABLE "sys_serial_number" (
  "id" varchar2(128) NOT NULL,
  "create_time" timestamp(6),
  "is_deleted" numeric(1) NOT NULL,
  "order_num" numeric(10) NOT NULL,
  "update_time" timestamp(6),
  "code" varchar2(200),
  "name" varchar2(200),
  "remark" varchar2(1020)
);

CREATE TABLE "sys_serial_number_part" (
  "id" varchar2(128) NOT NULL,
  "create_time" timestamp(6),
  "is_deleted" numeric(1) NOT NULL,
  "order_num" numeric(10) NOT NULL,
  "update_time" timestamp(6),
  "cron" varchar2(1020),
  "fill_length" numeric(10),
  "last_reset_time" timestamp(6),
  "present" varchar2(1020),
  "remark" varchar2(1020),
  "is_reset" numeric(1),
  "serial_number" varchar2(128),
  "fixed" varchar2(1020),
  "is_changeable" numeric(1),
  "increase_cron" varchar2(1020),
  "last_increase_time" timestamp(6),
  "reset_cron" varchar2(1020)
);

CREATE TABLE "sys_sms_log" (
  "id" varchar2(128) NOT NULL,
  "error_content" varchar2(1020),
  "mobile_number" varchar2(1020),
  "sendtime" timestamp(6),
  "sms_content" varchar2(1020),
  "status" varchar2(1020)
);

CREATE TABLE "sys_temp_fbt" (
  "schema" varchar2(32),
  "object_name" varchar2(32),
  "object#" numeric,
  "rid" varchar2(4000),
  "action" char(1)
);

CREATE TABLE "sys_user" (
  "user_id" numeric(20) NOT NULL,
  "dept_id" numeric(20),
  "user_name" varchar2(30) NOT NULL,
  "nick_name" varchar2(100),
  "user_type" varchar2(2) DEFAULT '00',
  "email" varchar2(50),
  "phonenumber" varchar2(11),
  "sex" char(1) DEFAULT '0',
  "avatar" varchar2(100),
  "password" varchar2(100),
  "status" char(1) DEFAULT '0',
  "del_flag" char(1) DEFAULT '0',
  "login_ip" varchar2(128),
  "login_date" date,
  "create_by" varchar2(64),
  "create_time" date,
  "update_by" varchar2(64),
  "update_time" date,
  "remark" varchar2(500),
  "agency_id" nvarchar2(32)
);

CREATE TABLE "sys_user_post" (
  "user_id" numeric(20) NOT NULL,
  "post_id" numeric(20) NOT NULL
);

CREATE TABLE "sys_user_role" (
  "user_id" numeric(20) NOT NULL,
  "role_id" numeric(20) NOT NULL
);

CREATE TABLE "tc_zw_rh" (
  "id" varchar2(128) NOT NULL,
  "rhyxnumber" varchar2(1020),
  "zwnumber" varchar2(1020),
  "deleted" varchar2(1020)
);

CREATE TABLE "test" (
  "id" varchar2(100)
);

CREATE TABLE "unfinished_sy_mts" (
  "id" varchar2(128) NOT NULL,
  "businesscode" varchar2(1020)
);

CREATE TABLE "unit_agent_info" (
  "id" varchar2(128) NOT NULL,
  "accountno" varchar2(1020),
  "cardno" varchar2(1020),
  "cardtype" varchar2(1020),
  "department" varchar2(1020),
  "divisionarea" varchar2(1020),
  "job" varchar2(1020),
  "mail" varchar2(1020),
  "mobilephone" varchar2(1020),
  "name" varchar2(1020),
  "remark" varchar2(1020),
  "unit" varchar2(1020),
  "unitbaseinfo" raw(255),
  "usertype" varchar2(1020),
  "workdateend" varchar2(1020),
  "workdatestart" varchar2(1020)
);

CREATE TABLE "unit_base_info" (
  "id" varchar2(128) NOT NULL,
  "business_range" varchar2(1020),
  "contact_cardno" varchar2(1020),
  "contact_card_type" varchar2(1020),
  "economics_type" varchar2(1020),
  "email" varchar2(1020),
  "engaged_count" varchar2(1020),
  "establish_date" varchar2(1020),
  "fax" varchar2(1020),
  "industry_type" varchar2(1020),
  "investment_area" varchar2(1020),
  "legal_representative" varchar2(1020),
  "legal_representative_cardno" varchar2(1020),
  "mobilephone" varchar2(1020),
  "office_address" varchar2(1020),
  "office_division" varchar2(1020),
  "organization_code_type" varchar2(1020),
  "organization_type" varchar2(1020),
  "regist_address" varchar2(1020),
  "regist_capital" varchar2(1020),
  "regist_currency" varchar2(1020),
  "regist_place_district" varchar2(1020),
  "remark" varchar2(1020),
  "social_credit_code" varchar2(1020),
  "telephone" varchar2(1020),
  "unit_name" varchar2(1020),
  "user_account" varchar2(1020),
  "workdate_end" varchar2(1020),
  "workdate_start" varchar2(1020)
);

CREATE TABLE "user_login_record" (
  "id" varchar2(128) NOT NULL,
  "behaviorlog" varchar2(1020),
  "bureauname" varchar2(1020),
  "createdate" timestamp(6),
  "deptname" varchar2(1020),
  "error_times" numeric(10),
  "ipaddress" varchar2(1020),
  "logsuc" numeric(1),
  "personname" varchar2(1020),
  "result_info" clob,
  "send_param" varchar2(1020),
  "user_name" varchar2(1020)
);
