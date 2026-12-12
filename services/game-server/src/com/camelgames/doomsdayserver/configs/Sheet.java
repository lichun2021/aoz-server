package com.camelgames.doomsdayserver.configs;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import com.camelgames.doomsdayserver.GameUtility;

public class Sheet {
    public List<Row> rows;
    public Element root;

    public static Sheet readSheet(String fileDir) throws DocumentException {
        SAXReader reader = new SAXReader();
        Document document;
        try {
            document = reader.read(GameUtility.getFileFromClassPath(fileDir));
        } catch (IOException e) {
            throw new DocumentException("no file ,filename=" + fileDir);
        }
        Sheet sheet = create(document.getRootElement());
        return sheet;
    }

    public static Sheet create(Element root) {
        Sheet sheet = new Sheet();
        sheet.root = root;
        sheet.rows = new ArrayList<Row>();
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            sheet.rows.add(new Row(child));
        }
        return sheet;
    }

    public Row get(int index) {
        if (rows.size() < index) {
            return null;
        }
        return rows.get(index);
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Row row : rows) {
            sb.append(row.toString() + "\n");
        }
        return sb.toString();
    }

    public List<Row> getRows() {
        return rows;
    }

    public String getSheetName() {
        return root.getName();
    }

}
