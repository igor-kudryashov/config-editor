package com.github.ik.notes.export.models;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.*;

/**
 * Represents the configuration data of the application.
 */

@XmlRootElement (name = "configuration")
@XmlAccessorType(XmlAccessType.FIELD)
public class Configuration {
    @XmlElement(name = "server", required = true)
	private String server;
    @XmlElement(name = "filename", required = true)
	private String filename;
    @XmlElement(name = "view")
	private String view;
    @XmlElement(name = "search")
	private String search;
    @XmlElement(name = "output")
	private String output;
    @XmlElementWrapper(name = "fields", required = true)
    @XmlElement(name = "field")
    private List<Field> fields;
    @XmlElementWrapper(name = "keys")
    @XmlElement(name = "key")
    private List<Key> keys;

    /**
     * Default constructor without parameters
     */
    public Configuration() {
        this.server = "";
        this.filename = "";
        this.view = "";
        this.search = "";
        this.output = "";
        this.keys = new ArrayList<>();
        this.fields = new ArrayList<>();
    }
	
	public String getServer() {
		return server;
	}

	public void setServer(String server) {
		this.server = server;
	}

	public String getFilename() {
		return filename;
	}

	public void setFilename(String filename) {
		this.filename = filename;
	}

	public String getOutput(){
		return output;
	}

	public void setOutput(String output){
		this.output = output;
	}

	public String getView() {
		return view;
	}

	public void setView(String view) {
		this.view = view;
	}

	public String getSearch() {
		return search;
	}

	public void setSearch(String search) {
		this.search = search;
	}

	public List<Field> getFields() {
		return fields;
	}

	public void setFields(List<Field> fields) {
		this.fields = fields;
	}

	public List<Key> getKeys() {
		return keys;
	}

	public void setKeys(List<Key> keys) {
		this.keys = keys;
	}
}
