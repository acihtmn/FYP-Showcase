package com.fypshowcase.model;

import java.io.Serializable;
import java.sql.Timestamp;

/** PROJECT_VIEW table */
public class ProjectView implements Serializable {

    private static final long serialVersionUID = 1L;

    private int viewId;
    private int projectId;
    private String viewerType;
    private Timestamp viewDatetime;

    public ProjectView() {
    }

    public int getViewId() {
        return viewId;
    }

    public void setViewId(int viewId) {
        this.viewId = viewId;
    }

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public String getViewerType() {
        return viewerType;
    }

    public void setViewerType(String viewerType) {
        this.viewerType = viewerType;
    }

    public Timestamp getViewDatetime() {
        return viewDatetime;
    }

    public void setViewDatetime(Timestamp viewDatetime) {
        this.viewDatetime = viewDatetime;
    }
}
