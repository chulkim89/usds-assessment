package com.example.ecfr.util;

import com.example.ecfr.model.RegSection;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Component
public class XmlParser {

    public List<RegSection> parse(InputStream inputStream) {
        List<RegSection> sections = new ArrayList<>();
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(inputStream);
            doc.getDocumentElement().normalize();
            NodeList nList = doc.getElementsByTagName("DIV5");
            for (int temp = 0; temp < nList.getLength(); temp++) {
                Node nNode = nList.item(temp);
                if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                    Element eElement = (Element) nNode;
                    RegSection section = new RegSection();
                    section.setPart(eElement.getAttribute("N"));
                    NodeList pList = eElement.getElementsByTagName("P");
                    StringBuilder text = new StringBuilder();
                    for (int i = 0; i < pList.getLength(); i++) {
                        text.append(pList.item(i).getTextContent());
                    }
                    section.setText(text.toString());
                    sections.add(section);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sections;
    }
}