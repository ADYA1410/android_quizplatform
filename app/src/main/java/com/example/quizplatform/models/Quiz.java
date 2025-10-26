package com.example.quizplatform.models;

import java.util.List;

public class Quiz {
    private String quizId;
    private String title;
    private String professorId;
    private String professorName;
    private long createdAt;
    private List<Question> questions;

    public Quiz() {}

    public Quiz(String quizId, String title, String professorId, String professorName, long createdAt) {
        this.quizId = quizId;
        this.title = title;
        this.professorId = professorId;
        this.professorName = professorName;
        this.createdAt = createdAt;
    }

    public String getQuizId() { return quizId; }
    public void setQuizId(String quizId) { this.quizId = quizId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getProfessorId() { return professorId; }
    public void setProfessorId(String professorId) { this.professorId = professorId; }
    public String getProfessorName() { return professorName; }
    public void setProfessorName(String professorName) { this.professorName = professorName; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public List<Question> getQuestions() { return questions; }
    public void setQuestions(List<Question> questions) { this.questions = questions; }
}