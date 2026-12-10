package com.github.ik.notes.export.models;

/**
 * Created by Igor Kudryashov on 01.09.2016.
 */

import javax.xml.bind.annotation.*;

@XmlType(name = "field")
@XmlAccessorType(XmlAccessType.FIELD)
public class Field implements Comparable<Field>{
    @XmlAttribute(name = "position")
    private int position;
    @XmlElement(name = "title", required = true)
    private String title;
    @XmlElement(name = "value")
    private String value;
    @XmlElement(name = "comment")
    private String comment;

    public Field() {
        this.position = 1;
        this.title = "";
        this.value = "";
        this.comment = "";
    }

    public Field(int position, String title, String value, String comment) {
        this.position = position;
        this.title = title;
        this.value = value;
        this.comment = comment;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    @Override
	public int compareTo(Field o) {
		return position - o.getPosition();
	}

    @Override
    public String toString() {
        return "Field{" +
                "position=" + position +
                ", title='" + title + '\'' +
                ", value='" + value + '\'' +
                '}';
    }
}
