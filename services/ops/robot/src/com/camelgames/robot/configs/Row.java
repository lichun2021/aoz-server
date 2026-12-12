package com.camelgames.robot.configs;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.robot.configs.Cell;
import org.dom4j.Element;

public class Row {
    public List<Cell> cells;
    public Element root;

    public Row(Element root) {
        this.root = root;
        cells = new ArrayList<Cell>();
        List<Element> elementList = root.elements();
        for (Element ele : elementList) {
            cells.add(new Cell(ele));
        }
    }

    public Cell getCellByName(String name) {
        for (Cell cell : cells) {
            if (name.equalsIgnoreCase(cell.getName())) {
                return cell;
            }
        }
        return Cell.Null;
    }

    //
    // public Cell getCell(int index) {
    // if (cells.size() <= index) {
    // return null;
    // }
    // return cells.get(index);
    // }

    public int size() {
        return cells.size();
    }

    public List<Cell> getCells() {
        return cells;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Cell cell : cells) {
            sb.append(cell.toString() + "\n");
        }
        return sb.toString();
    }

    public String getText() {
        return root.asXML();
    }

    public String getAttrByStr(String attName) {
        return root.attributeValue(attName);
    }

    public int getInt(String name) {
        Cell cell = getCellByName(name);
        return cell.getInt();
    }

    public int getInt(String name, int defaultValue) {
        Cell cell = getCellByName(name);
        return cell.getInt(defaultValue);
    }

    public String getString(String name) {
        Cell cell = getCellByName(name);
        return cell.getString();
    }

    public String getString(String name, String defaultValue) {
        Cell cell = getCellByName(name);
        return cell.getString(defaultValue);
    }

    public float getFloat(String name) {
        Cell cell = getCellByName(name);
        return cell.getFloat();
    }

    public float getFloat(String name, float defaultValue) {
        Cell cell = getCellByName(name);
        return cell.getFloat(defaultValue);
    }

    public boolean getBoolean(String name) {
        Cell cell = getCellByName(name);
        return Boolean.getBoolean(cell.getString());
    }

}
