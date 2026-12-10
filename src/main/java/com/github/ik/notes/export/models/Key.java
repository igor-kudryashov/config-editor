package com.github.ik.notes.export.models;

import javax.xml.bind.annotation.*;
import java.io.Serializable;

/**
 * Created by Igor Kudryashov on 01.09.2016.
 */

@XmlType(name = "key")
@XmlAccessorType(XmlAccessType.FIELD)

public class Key implements Serializable, Comparable<Key>{
    @XmlAttribute(name = "position", required = true)
    private int position;
    @XmlElement(name = "type", required = true)
    private String type;
    @XmlElement(name = "value", required = true)
    private String value;
    @XmlElement(name = "comment")
    private String comment;

    public Key() {
        this.position = 1;
        this.type = "";
        this.value = "";
        this.comment = "";
    }

    public Key(int position, String type, String value, String comment) {
        this.position = position;
        this.type = type;
        this.value = value;
        this.comment = comment;
    }
    
	@Override
	public int compareTo(Key o) {
		return position - o.getPosition();
	}

    @Override
    public String toString() {
        return String.format("%d: %s", position, value);
    }

	public int getPosition() {
		return position;
	}

	public void setPosition(int position) {
		this.position = position;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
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
}
