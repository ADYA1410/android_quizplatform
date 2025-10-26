package com.example.quizplatform;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CreateQuizActivity extends AppCompatActivity {
    private EditText quizTitleInput;
    private LinearLayout questionsContainer;
    private Button addQuestionBtn, saveQuizBtn;
    private List<QuestionView> questionViews;
    private FirebaseFirestore db;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_quiz);

        // Initialize Firebase properly
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this);
        }
        db = FirebaseFirestore.getInstance();
        prefs = getSharedPreferences("QuizApp", MODE_PRIVATE);

        quizTitleInput = findViewById(R.id.quizTitleInput);
        questionsContainer = findViewById(R.id.questionsContainer);
        addQuestionBtn = findViewById(R.id.addQuestionBtn);
        saveQuizBtn = findViewById(R.id.saveQuizBtn);

        questionViews = new ArrayList<>();

        addQuestionBtn.setOnClickListener(v -> addQuestionView());
        saveQuizBtn.setOnClickListener(v -> saveQuiz());

        addQuestionView();
    }

    private void addQuestionView() {
        View questionView = LayoutInflater.from(this).inflate(R.layout.item_question_creator, questionsContainer, false);
        QuestionView qv = new QuestionView(questionView);
        questionViews.add(qv);
        questionsContainer.addView(questionView);
    }

    private void saveQuiz() {
        String title = quizTitleInput.getText().toString().trim();
        if (title.isEmpty()) {
            Toast.makeText(this, "Please enter quiz title", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Map<String, Object>> questions = new ArrayList<>();
        for (QuestionView qv : questionViews) {
            String questionText = qv.questionInput.getText().toString().trim();
            String opt1 = qv.option1Input.getText().toString().trim();
            String opt2 = qv.option2Input.getText().toString().trim();
            String opt3 = qv.option3Input.getText().toString().trim();
            String opt4 = qv.option4Input.getText().toString().trim();
            int correctAnswer = qv.correctAnswerGroup.getCheckedRadioButtonId();

            if (questionText.isEmpty() || opt1.isEmpty() || opt2.isEmpty() ||
                    opt3.isEmpty() || opt4.isEmpty() || correctAnswer == -1) {
                Toast.makeText(this, "Please complete all questions", Toast.LENGTH_SHORT).show();
                return;
            }

            int correctIndex = 0;
            if (correctAnswer == qv.correctOpt2.getId()) correctIndex = 1;
            else if (correctAnswer == qv.correctOpt3.getId()) correctIndex = 2;
            else if (correctAnswer == qv.correctOpt4.getId()) correctIndex = 3;

            Map<String, Object> question = new HashMap<>();
            question.put("questionText", questionText);
            List<String> options = new ArrayList<>();
            options.add(opt1);
            options.add(opt2);
            options.add(opt3);
            options.add(opt4);
            question.put("options", options);
            question.put("correctAnswerIndex", correctIndex);
            questions.add(question);
        }

        Map<String, Object> quiz = new HashMap<>();
        quiz.put("title", title);
        quiz.put("professorId", prefs.getString("userId", ""));
        quiz.put("professorName", prefs.getString("name", ""));
        quiz.put("questions", questions);
        quiz.put("createdAt", System.currentTimeMillis());

        db.collection("quizzes")
                .add(quiz)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Quiz created successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to create quiz: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private class QuestionView {
        EditText questionInput, option1Input, option2Input, option3Input, option4Input;
        RadioGroup correctAnswerGroup;
        RadioButton correctOpt1, correctOpt2, correctOpt3, correctOpt4;

        QuestionView(View view) {
            questionInput = view.findViewById(R.id.questionInput);
            option1Input = view.findViewById(R.id.option1Input);
            option2Input = view.findViewById(R.id.option2Input);
            option3Input = view.findViewById(R.id.option3Input);
            option4Input = view.findViewById(R.id.option4Input);
            correctAnswerGroup = view.findViewById(R.id.correctAnswerGroup);
            correctOpt1 = view.findViewById(R.id.correctOpt1);
            correctOpt2 = view.findViewById(R.id.correctOpt2);
            correctOpt3 = view.findViewById(R.id.correctOpt3);
            correctOpt4 = view.findViewById(R.id.correctOpt4);
        }
    }
}