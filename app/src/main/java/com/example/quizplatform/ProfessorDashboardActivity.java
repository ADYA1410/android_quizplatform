package com.example.quizplatform;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.quizplatform.adapters.ProfessorQuizAdapter;
import com.example.quizplatform.models.Quiz;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class ProfessorDashboardActivity extends AppCompatActivity implements ProfessorQuizAdapter.OnQuizClickListener {
    private TextView welcomeText;
    private Button createQuizBtn, logoutBtn;
    private RecyclerView myQuizzesRecyclerView;
    private FirebaseFirestore db;
    private ProfessorQuizAdapter adapter;
    private List<Quiz> quizList;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_professor_dashboard);

        db = FirebaseFirestore.getInstance();
        prefs = getSharedPreferences("QuizApp", MODE_PRIVATE);

        welcomeText = findViewById(R.id.welcomeText);
        createQuizBtn = findViewById(R.id.createQuizBtn);
        logoutBtn = findViewById(R.id.logoutBtn);
        myQuizzesRecyclerView = findViewById(R.id.myQuizzesRecyclerView);

        // Set welcome message
        String name = prefs.getString("name", "Professor");
        welcomeText.setText("Welcome, " + name + "!");

        // Set up RecyclerView
        quizList = new ArrayList<>();
        adapter = new ProfessorQuizAdapter(quizList, this);
        myQuizzesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        myQuizzesRecyclerView.setAdapter(adapter);

        createQuizBtn.setOnClickListener(v -> {
            startActivity(new Intent(this, CreateQuizActivity.class));
        });

        logoutBtn.setOnClickListener(v -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.clear();
            editor.apply();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        loadMyQuizzes();
    }

    private void loadMyQuizzes() {
        String professorId = prefs.getString("userId", "");
        if (professorId.isEmpty()) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("quizzes")
                .whereEqualTo("professorId", professorId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    quizList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Quiz quiz = new Quiz();
                        quiz.setQuizId(doc.getId());
                        quiz.setTitle(doc.getString("title"));
                        quiz.setProfessorName(doc.getString("professorName"));
                        quiz.setCreatedAt(doc.getLong("createdAt"));
                        quizList.add(quiz);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load quizzes", Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public void onQuizClick(Quiz quiz) {
        // Navigate to view results for this quiz
        Intent intent = new Intent(this, ViewResultsActivity.class);
        intent.putExtra("quizId", quiz.getQuizId());
        intent.putExtra("quizTitle", quiz.getTitle());
        startActivity(intent);
    }

    @Override
    public void onQuizDelete(Quiz quiz) {
        // Show confirmation dialog
        new AlertDialog.Builder(this)
                .setTitle("Delete Quiz")
                .setMessage("Are you sure you want to delete '" + quiz.getTitle() + "'? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteQuiz(quiz);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteQuiz(Quiz quiz) {
        // Delete quiz from Firebase
        db.collection("quizzes")
                .document(quiz.getQuizId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Quiz deleted successfully", Toast.LENGTH_SHORT).show();
                    // Refresh the quiz list
                    loadMyQuizzes();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to delete quiz: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

}
