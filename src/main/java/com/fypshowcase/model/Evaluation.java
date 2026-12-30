package com.fypshowcase.model;

import java.io.Serializable;
import java.sql.Date;

/** EVALUATION table */
public class Evaluation implements Serializable {

    private static final long serialVersionUID = 1L;

    private int evaluationId;
    private int projectId;
    private int lecturerId;
    private double prototypeScore;
    private double reportScore;
    private double presentationScore;
    private double finalScore;
    private Date evaluationDate;

    public Evaluation() {
    }

    public int getEvaluationId() {
        return evaluationId;
    }

    public void setEvaluationId(int evaluationId) {
        this.evaluationId = evaluationId;
    }

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public int getLecturerId() {
        return lecturerId;
    }

    public void setLecturerId(int lecturerId) {
        this.lecturerId = lecturerId;
    }

    public double getPrototypeScore() {
        return prototypeScore;
    }

    public void setPrototypeScore(double prototypeScore) {
        this.prototypeScore = prototypeScore;
    }

    public double getReportScore() {
        return reportScore;
    }

    public void setReportScore(double reportScore) {
        this.reportScore = reportScore;
    }

    public double getPresentationScore() {
        return presentationScore;
    }

    public void setPresentationScore(double presentationScore) {
        this.presentationScore = presentationScore;
    }

    public double getFinalScore() {
        return finalScore;
    }

    public void setFinalScore(double finalScore) {
        this.finalScore = finalScore;
    }

    public Date getEvaluationDate() {
        return evaluationDate;
    }

    public void setEvaluationDate(Date evaluationDate) {
        this.evaluationDate = evaluationDate;
    }
}
