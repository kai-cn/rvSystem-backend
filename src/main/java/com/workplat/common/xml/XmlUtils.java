package com.workplat.common.xml;

import lombok.extern.slf4j.Slf4j;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.io.SAXReader;

import java.io.File;

@Slf4j
public class XmlUtils {

	public static Document getDocument(String filePath){
		Document document = null;
	    try {
	    	SAXReader reader = new SAXReader();
			document = reader.read(new File(filePath));
		} catch (DocumentException e) {
			log.info(e.toString());
		}
	    return document;
	}

}
