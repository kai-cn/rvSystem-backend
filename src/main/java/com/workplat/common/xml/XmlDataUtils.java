package com.workplat.common.xml;

import lombok.extern.slf4j.Slf4j;
import org.dom4j.Attribute;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.Node;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class XmlDataUtils {

	private static String dataXmlFileName = "imallData.xml";

	private static Document getDataDocument(){
		URL url = XmlDataUtils.class.getResource("");
		String filePath = url.getPath()+dataXmlFileName;
		Document document = XmlUtils.getDocument(filePath);
		return document;
	}

	public static List<XmlData> getDataList(String dataName){
		List<XmlData> xmlDataList = new ArrayList<XmlData>();
		try{
			Document document = getDataDocument();
			if(document!=null){
				Element root = document.getRootElement();
				Node node = root.selectSingleNode("//datas[@id='"+dataName+"']");
				List nodes = node.selectNodes("data");
				for(Object obj:nodes){
					Element el = (Element)obj;
					String name = el.getText();
					String value = el.attributeValue("value");
					XmlData xmlData = new XmlData();
					xmlData.setName(name);
					xmlData.setValue(value);
					Attribute attribute = el.attribute("invalid");
					if(attribute!=null&&"true".equals(attribute.getValue())){
						xmlData.setInvalid(true);
					}
					Attribute attrA = el.attribute("attra");
					if(attrA!=null){
						xmlData.setAttrA(attrA.getValue());
					}
					xmlDataList.add(xmlData);
				}
			}
		}catch(Exception e){
			log.info(e.toString());
			return xmlDataList;
		}
		return xmlDataList;
	}
	/**
	 * 获取有效的数据
	 * @param dataName
	 * @return
	 */
	public static List<XmlData> getValidDataList(String dataName){
		List<XmlData> _xmlDataList = getDataList(dataName);
		List<XmlData> xmlDataList = new ArrayList<XmlData>();
		for(XmlData xmlData:_xmlDataList){
			if(!xmlData.isInvalid()){
				xmlDataList.add(xmlData);
			}
		}
		return xmlDataList;
	}

	public static XmlData getXmlDataByAttraOfDataName(String attra,String dataName){
		XmlData xmlData = null;
		List<XmlData> xmlDatas = getDataList(dataName);
		for(XmlData data:xmlDatas){
			String _attra = data.getAttrA();
			if(_attra!=null&&_attra.equals(attra)){
				xmlData = data;
				break;
			}
		}
		return xmlData;
	}

	public static XmlData getXmlDataByValueOfDataName(String value,String dataName){
		XmlData xmlData = null;
		List<XmlData> xmlDatas = getDataList(dataName);
		for(XmlData data:xmlDatas){
			String _value = data.getValue();
			if(_value!=null&&_value.equals(value)){
				xmlData = data;
				break;
			}
		}
		return xmlData;
	}

	public static String getNameByValueOfDataName(String value,String dataName){
		String name = "UNKNOW";
		XmlData xmlData = getXmlDataByValueOfDataName(value, dataName);
		if(xmlData!=null){
			name = xmlData.getName();
		}
		return name;
	}
}
