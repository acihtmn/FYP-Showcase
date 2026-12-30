package com.fypshowcase.model;

import java.io.Serializable;

/** EVALUATION_WEIGHT table */
public class EvaluationWeight implements Serializable {

    private static final long serialVersionUID = 1L;

    private String criterion;
    private int weightPercentage;

    public EvaluationWeight() {
    }

    public String getCriterion() {
        return criterion;
    }

    public void setCriterion(String criterion) {
        this.criterion = criterion;
    }

    public int getWeightPercentage() {
        return weightPercentage;
    }

    public void setWeightPercentage(int weightPercentage) {
        this.weightPercentage = weightPercentage;
    }
}
