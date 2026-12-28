package com.fypshowcase.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.fypshowcase.model.EvaluationWeight;

/**
 * Business logic: weighted scoring.
 *
 * Final score = (prototype x wPrototype + report x wReport + presentation x wPresentation) / 100
 *
 * Before a score is stored, the weighting structure is checked:
 *  - all three criteria (Prototype, Report, Presentation) have a weight, and no unknown criterion
 *  - each weight is between 0 and 100
 *  - the weights add up to exactly 100
 *  - each score is between 0 and 100
 */
public class ScoringService {

    public static final String PROTOTYPE = "Prototype";
    public static final String REPORT = "Report";
    public static final String PRESENTATION = "Presentation";

    private final Map<String, Integer> weights = new LinkedHashMap<>();

    /** Uses the weights from EVALUATION_WEIGHT; falls back to 40/30/30 when the table is empty. */
    public ScoringService(List<EvaluationWeight> weightList) {
        if (weightList == null || weightList.isEmpty()) {
            weightList = defaultWeights();
        }
        for (EvaluationWeight w : weightList) {
            weights.put(w.getCriterion(), w.getWeightPercentage());
        }
    }

    /** Default weights from the group checklist: Prototype 40, Report 30, Presentation 30. */
    public static List<EvaluationWeight> defaultWeights() {
        List<EvaluationWeight> list = new ArrayList<>();
        list.add(makeWeight(PROTOTYPE, 40));
        list.add(makeWeight(REPORT, 30));
        list.add(makeWeight(PRESENTATION, 30));
        return list;
    }

    private static EvaluationWeight makeWeight(String criterion, int percentage) {
        EvaluationWeight w = new EvaluationWeight();
        w.setCriterion(criterion);
        w.setWeightPercentage(percentage);
        return w;
    }

    /** Checks the weighting structure only. Returns a list of problems (empty = valid). */
    public List<String> validateWeights() {
        List<String> errors = new ArrayList<>();
        int total = 0;

        for (String criterion : new String[] { PROTOTYPE, REPORT, PRESENTATION }) {
            if (!weights.containsKey(criterion)) {
                errors.add("Weight for " + criterion + " is missing.");
            }
        }
        for (Map.Entry<String, Integer> entry : weights.entrySet()) {
            String criterion = entry.getKey();
            int weight = entry.getValue();
            if (!PROTOTYPE.equals(criterion) && !REPORT.equals(criterion) && !PRESENTATION.equals(criterion)) {
                errors.add("Unknown criterion in weight settings: " + criterion + ".");
            }
            if (weight < 0 || weight > 100) {
                errors.add("Weight for " + criterion + " must be between 0 and 100.");
            }
            total += weight;
        }
        if (total != 100) {
            errors.add("Criteria weights must add up to 100% (currently " + total + "%).");
        }
        return errors;
    }

    /** Checks the weights and the three scores. Returns a list of problems (empty = valid). */
    public List<String> validate(double prototype, double report, double presentation) {
        List<String> errors = validateWeights();
        checkScore(errors, PROTOTYPE, prototype);
        checkScore(errors, REPORT, report);
        checkScore(errors, PRESENTATION, presentation);
        return errors;
    }

    private void checkScore(List<String> errors, String criterion, double score) {
        if (score < 0 || score > 100) {
            errors.add(criterion + " score must be between 0 and 100.");
        }
    }

    /** Calculates the weighted final score, rounded to 2 decimal places. Call validate() first. */
    public double calculateFinalScore(double prototype, double report, double presentation) {
        double total = prototype * weights.get(PROTOTYPE)
                + report * weights.get(REPORT)
                + presentation * weights.get(PRESENTATION);
        return Math.round(total / 100.0 * 100.0) / 100.0;
    }
}
