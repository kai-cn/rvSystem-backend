package com.workplat.common;

public class CommonEnum {
	
	public static final boolean debugger = true;
	
	public enum XmlDataTypeEnum{
		SPRINGFILETYPE("sys.springFileType");
		
		private String value;
		
		private XmlDataTypeEnum(String value){
			this.value = value;
		}

		public String getValue() {
			return value;
		}
	}
	
}
