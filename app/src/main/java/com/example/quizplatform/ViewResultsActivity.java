package com.example.quizplatform;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.quizplatform.adapters.ResultsAdapter;
import com.example.quizplatform.models.QuizResponse;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

/**
 * Activity for professors to view the results (responses) for a specific quiz,
 * including individual student scores and overall statistics.
 */
public class ViewResultsActivity extends AppCompatActivity {
    private TextView quizTitleText, statsText;
    private RecyclerView resultsRecyclerView;
    private FirebaseFirestore db;
    private ResultsAdapter adapter;
    private List<QuizResponse> responses;
    private String quizId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_results);

        db = FirebaseFirestore.getInstance();

        // Get quiz details passed from the dashboard
        quizId = getIntent().getStringExtra("quizId");
        String quizTitle = getIntent().getStringExtra("quizTitle");

        // Initialize UI components
        quizTitleText = findViewById(R.id.quizTitleText);
        statsText = findViewById(R.id.statsText);
        resultsRecyclerView = findViewById(R.id.resultsRecyclerView);

        quizTitleText.setText(quizTitle);

        // Setup RecyclerView
        responses = new ArrayList<>();
        adapter = new ResultsAdapter(responses);
        resultsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        resultsRecyclerView.setAdapter(adapter);

        // Load data
        loadResults();
    }

    /**
     * Loads student responses for the current quiz from the "responses" collection in Firestore.
     */
    private void loadResults() {
        if (quizId == null || quizId.isEmpty()) return;

        db.collection("responses")
                .whereEqualTo("quizId", quizId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    responses.clear();
                    int totalScore = 0;

                    // Iterate through responses and calculate statistics
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        // Note: Casting to (List<Integer>) might require suppression or checking
                        // depending on how Firebase retrieves the data type.
                        List<Integer> answers = (List<Integer>) doc.get("answers");

                        QuizResponse response = new QuizResponse(
                                doc.getId(),
                                doc.getString("quizId"),
                                doc.getString("studentId"),
                                doc.getString("studentName"),
                                answers,
                                doc.getLong("score") != null ? doc.getLong("score").intValue() : 0,
                                doc.getLong("submittedAt")
                        );
                        responses.add(response);
                        totalScore += response.getScore();
                    }
                    adapter.notifyDataSetChanged();

                    // Update stats text
                    if (!responses.isEmpty()) {
                        double avgScore = (double) totalScore / responses.size();
                        statsText.setText(String.format("Total Responses: %d | Average Score: %.2f",
                                responses.size(), avgScore));
                    } else {
                        statsText.setText("No responses yet");
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load results", Toast.LENGTH_SHORT).show();
                });
    }
}
