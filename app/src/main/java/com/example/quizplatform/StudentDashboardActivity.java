package com.example.quizplatform;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.quizplatform.adapters.QuizAdapter;
import com.example.quizplatform.models.Quiz;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class StudentDashboardActivity extends AppCompatActivity {
    private TextView welcomeText;
    private RecyclerView quizRecyclerView;
    private Button logoutBtn;
    private FirebaseFirestore db;
    private QuizAdapter adapter;
    private List<Quiz> quizList;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        db = FirebaseFirestore.getInstance();
        prefs = getSharedPreferences("QuizApp", MODE_PRIVATE);

        welcomeText = findViewById(R.id.welcomeText);
        quizRecyclerView = findViewById(R.id.quizRecyclerView);
        logoutBtn = findViewById(R.id.logoutBtn);

        String name = prefs.getString("name", "Student");
        welcomeText.setText("Welcome, " + name);

        quizList = new ArrayList<>();
        adapter = new QuizAdapter(quizList, quiz -> {
            Intent intent = new Intent(StudentDashboardActivity.this, TakeQuizActivity.class);
            intent.putExtra("quizId", quiz.getQuizId());
            intent.putExtra("quizTitle", quiz.getTitle());
            startActivity(intent);
        });

        quizRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        quizRecyclerView.setAdapter(adapter);

        loadQuizzes();

        logoutBtn.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            startActivity(new Intent(StudentDashboardActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void loadQuizzes() {
        db.collection("quizzes")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    quizList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Quiz quiz = new Quiz(
                                doc.getId(),
                                doc.getString("title"),
                                doc.getString("professorId"),
                                doc.getString("professorName"),
                                doc.getLong("createdAt")
                        );
                        quizList.add(quiz);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load quizzes", Toast.LENGTH_SHORT).show();
                });
    }
}