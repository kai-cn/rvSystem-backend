package com.workplat.restapi.model;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.HashMap;

/**
 * restapi调用工具
 * @author Mr.Zhanghui
 *
 */
public class GenericResult extends HashMap<String,Object>{

private static final long serialVersionUID = 1L;

	public static final int RETCODE_SUCCESS = 0;
	public static final int RETCODE_FAILURE = 1;

	private static final String RETCODE_LABEL = "retcode";

	public int getRetcode() {
		return (Integer)this.get(RETCODE_LABEL);
	}

	public GenericResult setRetcode(int retcode) {
		this.put(RETCODE_LABEL, retcode);
		return this;
	}

	public boolean isSuccess(){
		if(this.getRetcode() == RETCODE_SUCCESS){
			return true;
		}else{
			return false;
		}
	}

	public GenericResult setAttr(String key, Object value){
		this.put(key, value);
		return this;
	}

	public GenericResult removeAttr(String key){
		this.remove(key);
		return this;
	}


	public String toJsonString() throws JsonProcessingException{
		ObjectMapper mapper = new ObjectMapper();
		String json = mapper.writeValueAsString(this);
		return json;
	}

}
