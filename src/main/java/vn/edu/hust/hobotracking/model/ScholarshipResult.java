package vn.edu.hust.hobotracking.model;

/**
 * Model Kết quả đối chiếu học bổng KKHT (Loại A, B, C)
 */
public class ScholarshipResult {
    private double currentGpa;
    private int currentTrainingPoint;

    // Đối chiếu Loại A
    private boolean eligibleA_Gpa;
    private boolean eligibleA_Tp;
    private double missingA_Gpa;
    private int missingA_Tp;
    private double probA;

    // Đối chiếu Loại B
    private boolean eligibleB_Gpa;
    private boolean eligibleB_Tp;
    private double missingB_Gpa;
    private int missingB_Tp;
    private double probB;

    // Đối chiếu Loại C
    private boolean eligibleC_Gpa;
    private boolean eligibleC_Tp;
    private double missingC_Gpa;
    private int missingC_Tp;
    private double probC;

    private String mostLikelyLevel; // "A", "B", "C", hoặc "Chưa đạt"
    private String conclusionText;  // Lời kết luận tự sinh
    private String actionSuggestion;// Gợi ý hành động lấy từ tiêu chí rèn luyện

    public ScholarshipResult() {}

    public double getCurrentGpa() { return currentGpa; }
    public void setCurrentGpa(double currentGpa) { this.currentGpa = currentGpa; }

    public int getCurrentTrainingPoint() { return currentTrainingPoint; }
    public void setCurrentTrainingPoint(int currentTrainingPoint) { this.currentTrainingPoint = currentTrainingPoint; }

    public boolean isEligibleA_Gpa() { return eligibleA_Gpa; }
    public void setEligibleA_Gpa(boolean eligibleA_Gpa) { this.eligibleA_Gpa = eligibleA_Gpa; }

    public boolean isEligibleA_Tp() { return eligibleA_Tp; }
    public void setEligibleA_Tp(boolean eligibleA_Tp) { this.eligibleA_Tp = eligibleA_Tp; }

    public double getMissingA_Gpa() { return missingA_Gpa; }
    public void setMissingA_Gpa(double missingA_Gpa) { this.missingA_Gpa = missingA_Gpa; }

    public int getMissingA_Tp() { return missingA_Tp; }
    public void setMissingA_Tp(int missingA_Tp) { this.missingA_Tp = missingA_Tp; }

    public double getProbA() { return probA; }
    public void setProbA(double probA) { this.probA = probA; }

    public boolean isEligibleB_Gpa() { return eligibleB_Gpa; }
    public void setEligibleB_Gpa(boolean eligibleB_Gpa) { this.eligibleB_Gpa = eligibleB_Gpa; }

    public boolean isEligibleB_Tp() { return eligibleB_Tp; }
    public void setEligibleB_Tp(boolean eligibleB_Tp) { this.eligibleB_Tp = eligibleB_Tp; }

    public double getMissingB_Gpa() { return missingB_Gpa; }
    public void setMissingB_Gpa(double missingB_Gpa) { this.missingB_Gpa = missingB_Gpa; }

    public int getMissingB_Tp() { return missingB_Tp; }
    public void setMissingB_Tp(int missingB_Tp) { this.missingB_Tp = missingB_Tp; }

    public double getProbB() { return probB; }
    public void setProbB(double probB) { this.probB = probB; }

    public boolean isEligibleC_Gpa() { return eligibleC_Gpa; }
    public void setEligibleC_Gpa(boolean eligibleC_Gpa) { this.eligibleC_Gpa = eligibleC_Gpa; }

    public boolean isEligibleC_Tp() { return eligibleC_Tp; }
    public void setEligibleC_Tp(boolean eligibleC_Tp) { this.eligibleC_Tp = eligibleC_Tp; }

    public double getMissingC_Gpa() { return missingC_Gpa; }
    public void setMissingC_Gpa(double missingC_Gpa) { this.missingC_Gpa = missingC_Gpa; }

    public int getMissingC_Tp() { return missingC_Tp; }
    public void setMissingC_Tp(int missingC_Tp) { this.missingC_Tp = missingC_Tp; }

    public double getProbC() { return probC; }
    public void setProbC(double probC) { this.probC = probC; }

    public String getMostLikelyLevel() { return mostLikelyLevel; }
    public void setMostLikelyLevel(String mostLikelyLevel) { this.mostLikelyLevel = mostLikelyLevel; }

    public String getConclusionText() { return conclusionText; }
    public void setConclusionText(String conclusionText) { this.conclusionText = conclusionText; }

    public String getActionSuggestion() { return actionSuggestion; }
    public void setActionSuggestion(String actionSuggestion) { this.actionSuggestion = actionSuggestion; }
}
