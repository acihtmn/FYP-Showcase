package com.fypshowcase.model;

import java.io.Serializable;

/** TECHNOLOGY_DOMAIN table */
public class TechnologyDomain implements Serializable {

    private static final long serialVersionUID = 1L;

    private int domainId;
    private String domainName;

    public TechnologyDomain() {
    }

    public int getDomainId() {
        return domainId;
    }

    public void setDomainId(int domainId) {
        this.domainId = domainId;
    }

    public String getDomainName() {
        return domainName;
    }

    public void setDomainName(String domainName) {
        this.domainName = domainName;
    }
}
