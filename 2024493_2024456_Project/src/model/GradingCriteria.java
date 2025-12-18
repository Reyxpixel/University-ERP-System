package model;

public class GradingCriteria {
    private int id;
    private int sectionId;
    private String type; // "endsem", "midsem", "quiz", "assignment", "bonus"
    private String name; // e.g., "Quiz 1", "Quiz 2", "Assignment 1"
    private float weightage; // Percentage (0-100)

    public GradingCriteria(int id, int sectionId, String type, String name, float weightage) {
        this.id = id;
        this.sectionId = sectionId;
        this.type = type;
        this.name = name;
        this.weightage = weightage;
    }

    public int getId() { return id; }
    public int getSectionId() { return sectionId; }
    public String getType() { return type; }
    public String getName() { return name; }
    public float getWeightage() { return weightage; }
    
    public void setWeightage(float weightage) { this.weightage = weightage; }
    public void setName(String name) { this.name = name; }
}

