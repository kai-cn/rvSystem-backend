package com.workplat.approval.utils;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class MacMD5Util {

		//对字符串进行MD5摘要加密
		//移动
		public static	String md5(String input){
				if(input==null){
					input="";
				}
				String result=new String();
				// MessageDigest类用于为应用程序提供信息摘要算法的功能，如MD5或SHA算法
				MessageDigest messageDigest = null;
				try {
					messageDigest = MessageDigest.getInstance("MD5");
					
				} catch (NoSuchAlgorithmException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				// 获取输入
				try {
					messageDigest.update(input.getBytes("utf-8"));
				} catch (UnsupportedEncodingException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				
				// 获得产出（有符号的哈希值字节数组，包含16个元素）
				byte output[]=messageDigest.digest();
	
				// 获得产出（有符号的哈希值字节数组，包含16个元素）
				StringBuffer builder=new StringBuffer();
				String build0=null;
				// 下面进行十六进制的转换
				for(int offset=0; offset<output.length; offset++){
					int value=output[offset];
					
					Integer quotient=null;//求商
					Integer remain=null;//求余
					// 将负数转为正数（最终返回结果是无符号的）
					if(value<0){
						int value0=value+256;
						
						quotient=value0/16;
						remain=value0%16;
						build0=Transform(quotient);
						build0 +=Transform(remain);
						
						builder.append(build0);
					}
					// 小于16，转为十六进制后只有一个字节，左边追加0来补足2个字节
					if(0<value&&value<16||value==0){
						build0="0";
						build0 +=Transform(value);
						
						builder.append(build0);
					}
				    if(value>16||value==16){
				    	quotient=value/16;
						remain=value%16;
						build0=Transform(quotient);
						build0 +=Transform(remain);
					
						builder.append(build0);
				    }
				}
				return result=builder.toString();
				
			}
		//十进制数转换成16进制数
		private static String Transform(Integer num) {
			if(num==10){
				return "a";
			}else if (num==11) {
				return "b";
			}else if (num==12) {
				return "c";
			}else if (num==13) {
				return "d";
			}else if (num==14) {
				return "e";
			}else if(num==15){
				return "f";
			}
			return num.toString();
		}

		//融合云信
	/**加密**/
	public static String makeMD5(String plainText) {
		String re_md5 = new String();
		try {
			MessageDigest md = MessageDigest.getInstance("MD5");
			md.update(plainText.getBytes("UTF-8"));
			byte b[] = md.digest();

			int i;

			StringBuffer buf = new StringBuffer("");
			for (int offset = 0; offset < b.length; offset++) {
				i = b[offset];
				if (i < 0)
					i += 256;
				if (i < 16)
					buf.append("0");
				buf.append(Integer.toHexString(i));
			}

			re_md5 = buf.toString();

		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return re_md5;
	}
}
