package model;

public class GradeBreakdown {
    private int id;
    private int enrollmentId;
    private int criteriaId;
    private float score; // Score for this criterion (0-100)

    public GradeBreakdown(int id, int enrollmentId, int criteriaId, float score) {
        this.id = id;
        this.enrollmentId = enrollmentId;
        this.criteriaId = criteriaId;
        this.score = score;
    }

    public int getId() { return id; }
    public int getEnrollmentId() { return enrollmentId; }
    public int getCriteriaId() { return criteriaId; }
    public float getScore() { return score; }
    
    public void setScore(float score) { this.score = score; }
}

