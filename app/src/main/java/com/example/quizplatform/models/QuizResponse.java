package com.example.quizplatform.models;

import java.util.List;

public class QuizResponse {
    private String responseId;
    private String quizId;
    private String studentId;
    private String studentName;
    private List<Integer> answers;
    private int score;
    private long submittedAt;

    public QuizResponse() {}

    public QuizResponse(String responseId, String quizId, String studentId, String studentName,
                        List<Integer> answers, int score, long submittedAt) {
        this.responseId = responseId;
        this.quizId = quizId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.answers = answers;
        this.score = score;
        this.submittedAt = submittedAt;
    }

    public String getResponseId() { return responseId; }
    public void setResponseId(String responseId) { this.responseId = responseId; }
    public String getQuizId() { return quizId; }
    public void setQuizId(String quizId) { this.quizId = quizId; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public List<Integer> getAnswers() { return answers; }
    public void setAnswers(List<Integer> answers) { this.answers = answers; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public long getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(long submittedAt) { this.submittedAt = submittedAt; }
}