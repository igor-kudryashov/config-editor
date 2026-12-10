package com.github.ik.notes.export;

import com.github.ik.notes.export.models.Configuration;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import java.io.File;

public class ConfigurationWriter {
    private Configuration config;
    private String filename;

    public ConfigurationWriter() {

    }

    public ConfigurationWriter(Configuration configData, String filename) {
        this.filename = filename;
        this.config = configData;
    }

    public void setConfigData(Configuration config) {
        this.config = config;
    }

    public ConfigurationWriter withConfigData(Configuration config){
        this.config = config;
        return this;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public ConfigurationWriter withFilename(String filename){
        this.filename = filename;
        return this;
    }


    public void write() throws JAXBException {
        write(config, filename);
    }

    public void write(Configuration config, String filename) throws JAXBException {
        if (config == null) {
            throw new RuntimeException("Configuration data has not been initialized");
        }
        if (filename == null || filename.isEmpty()) {
            throw new RuntimeException("Configuration filename is missing");
        }

        File file = new File(filename);
        JAXBContext context = JAXBContext.newInstance(Configuration.class);
        Marshaller marshaller = context.createMarshaller();

        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
        marshaller.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");

        marshaller.marshal(config, file);
    }
}
