package com.example.quizplatform.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.quizplatform.R;
import com.example.quizplatform.models.QuizResponse;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ResultsAdapter extends RecyclerView.Adapter<ResultsAdapter.ResultViewHolder> {
    private List<QuizResponse> responses;

    public ResultsAdapter(List<QuizResponse> responses) {
        this.responses = responses;
    }

    @NonNull
    @Override
    public ResultViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_result, parent, false);
        return new ResultViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ResultViewHolder holder, int position) {
        QuizResponse response = responses.get(position);
        holder.bind(response);
    }

    @Override
    public int getItemCount() {
        return responses.size();
    }

    static class ResultViewHolder extends RecyclerView.ViewHolder {
        TextView studentNameText, scoreText, dateText;

        ResultViewHolder(@NonNull View itemView) {
            super(itemView);
            studentNameText = itemView.findViewById(R.id.studentName);
            scoreText = itemView.findViewById(R.id.scoreText);
            dateText = itemView.findViewById(R.id.submittedDate);
        }

        void bind(QuizResponse response) {
            studentNameText.setText(response.getStudentName());
            scoreText.setText("Score: " + response.getScore());
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
            dateText.setText(sdf.format(new Date(response.getSubmittedAt())));
        }
    }
}