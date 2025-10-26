package com.example.quizplatform;

import android.Manifest;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.example.quizplatform.models.Question;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class TakeQuizActivity extends AppCompatActivity {
    private static final int CAMERA_PERMISSION_CODE = 100;
    private TextView questionText, questionNumber;
    private RadioGroup optionsGroup;
    private Button nextBtn, submitBtn;
    private PreviewView cameraPreview;
    private FirebaseFirestore db;
    private SharedPreferences prefs;
    private String quizId, quizTitle;
    private List<Question> questions;
    private List<Integer> userAnswers;
    private int currentQuestionIndex = 0;
    private boolean isCameraActive = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_take_quiz);

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
        );

        db = FirebaseFirestore.getInstance();
        prefs = getSharedPreferences("QuizApp", MODE_PRIVATE);

        quizId = getIntent().getStringExtra("quizId");
        quizTitle = getIntent().getStringExtra("quizTitle");

        questionText = findViewById(R.id.questionText);
        questionNumber = findViewById(R.id.questionNumber);
        optionsGroup = findViewById(R.id.optionsGroup);
        nextBtn = findViewById(R.id.nextBtn);
        submitBtn = findViewById(R.id.submitBtn);
        cameraPreview = findViewById(R.id.cameraPreview);

        questions = new ArrayList<>();
        userAnswers = new ArrayList<>();

        if (checkCameraPermission()) {
            startCamera();
        } else {
            requestCameraPermission();
        }

        loadQuiz();

        nextBtn.setOnClickListener(v -> nextQuestion());
        submitBtn.setOnClickListener(v -> submitQuiz());
    }

    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCameraPermission() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.CAMERA},
                CAMERA_PERMISSION_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera();
            } else {
                Toast.makeText(this, "Camera permission required to take quiz", Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(cameraPreview.getSurfaceProvider());

                CameraSelector cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA;
                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview);
                isCameraActive = true;
            } catch (ExecutionException | InterruptedException e) {
                Toast.makeText(this, "Camera initialization failed", Toast.LENGTH_SHORT).show();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void loadQuiz() {
        db.collection("quizzes").document(quizId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        List<Map<String, Object>> questionsData =
                                (List<Map<String, Object>>) documentSnapshot.get("questions");

                        if (questionsData != null) {
                            for (Map<String, Object> qData : questionsData) {
                                Question q = new Question(
                                        (String) qData.get("questionText"),
                                        (List<String>) qData.get("options"),
                                        ((Long) qData.get("correctAnswerIndex")).intValue()
                                );
                                questions.add(q);
                                userAnswers.add(-1);
                            }
                            displayQuestion();
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load quiz", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

    private void displayQuestion() {
        if (currentQuestionIndex >= questions.size()) return;

        Question question = questions.get(currentQuestionIndex);
        questionNumber.setText("Question " + (currentQuestionIndex + 1) + " of " + questions.size());
        questionText.setText(question.getQuestionText());

        optionsGroup.removeAllViews();
        List<String> options = question.getOptions();
        for (int i = 0; i < options.size(); i++) {
            RadioButton rb = new RadioButton(this);
            rb.setText(options.get(i));
            rb.setId(i);
            optionsGroup.addView(rb);

            if (userAnswers.get(currentQuestionIndex) == i) {
                rb.setChecked(true);
            }
        }

        if (currentQuestionIndex == questions.size() - 1) {
            nextBtn.setVisibility(Button.GONE);
            submitBtn.setVisibility(Button.VISIBLE);
        } else {
            nextBtn.setVisibility(Button.VISIBLE);
            submitBtn.setVisibility(Button.GONE);
        }
    }

    private void nextQuestion() {
        saveCurrentAnswer();
        currentQuestionIndex++;
        displayQuestion();
    }

    private void saveCurrentAnswer() {
        int selectedId = optionsGroup.getCheckedRadioButtonId();
        if (selectedId != -1) {
            userAnswers.set(currentQuestionIndex, selectedId);
        }
    }

    private void submitQuiz() {
        saveCurrentAnswer();

        int score = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (userAnswers.get(i) == questions.get(i).getCorrectAnswerIndex()) {
                score++;
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("quizId", quizId);
        response.put("studentId", prefs.getString("userId", ""));
        response.put("studentName", prefs.getString("name", ""));
        response.put("answers", userAnswers);
        response.put("score", score);
        response.put("totalQuestions", questions.size());
        response.put("submittedAt", System.currentTimeMillis());

        final int finalScore = score;
        db.collection("responses")
                .add(response)
                .addOnSuccessListener(documentReference -> {
                    new AlertDialog.Builder(this)
                            .setTitle("Quiz Submitted")
                            .setMessage("Your score: " + finalScore + "/" + questions.size())
                            .setPositiveButton("OK", (dialog, which) -> finish())
                            .setCancelable(false)
                            .show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to submit quiz", Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isCameraActive) {
            new AlertDialog.Builder(this)
                    .setTitle("Quiz Interrupted")
                    .setMessage("You left the quiz. Your progress may not be saved.")
                    .setPositiveButton("Resume", (dialog, which) -> {})
                    .setCancelable(false)
                    .show();
        }
    }

    @Override
    public void onBackPressed() {
        new AlertDialog.Builder(this)
                .setTitle("Exit Quiz?")
                .setMessage("Are you sure you want to exit? Your progress will be lost.")
                .setPositiveButton("Exit", (dialog, which) -> finish())
                .setNegativeButton("Stay", null)
                .show();
    }
}