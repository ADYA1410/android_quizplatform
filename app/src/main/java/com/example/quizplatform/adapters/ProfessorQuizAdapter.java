package com.example.quizplatform.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.quizplatform.R;
import com.example.quizplatform.models.Quiz;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProfessorQuizAdapter extends RecyclerView.Adapter<ProfessorQuizAdapter.QuizViewHolder> {
    private List<Quiz> quizzes;
    private OnQuizClickListener listener;

    public interface OnQuizClickListener {
        void onQuizClick(Quiz quiz);
        void onQuizDelete(Quiz quiz);
    }

    public ProfessorQuizAdapter(List<Quiz> quizzes, OnQuizClickListener listener) {
        this.quizzes = quizzes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public QuizViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_professor_quiz, parent, false);
        return new QuizViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull QuizViewHolder holder, int position) {
        Quiz quiz = quizzes.get(position);
        holder.bind(quiz, listener);
    }

    @Override
    public int getItemCount() {
        return quizzes.size();
    }

    static class QuizViewHolder extends RecyclerView.ViewHolder {
        TextView titleText, dateText;
        Button deleteBtn;

        QuizViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.quizTitle);
            dateText = itemView.findViewById(R.id.dateCreated);
            deleteBtn = itemView.findViewById(R.id.deleteQuizBtn);
        }

        void bind(Quiz quiz, OnQuizClickListener listener) {
            titleText.setText(quiz.getTitle());
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            dateText.setText(sdf.format(new Date(quiz.getCreatedAt())));
            
            itemView.setOnClickListener(v -> listener.onQuizClick(quiz));
            deleteBtn.setOnClickListener(v -> listener.onQuizDelete(quiz));
        }
    }
}