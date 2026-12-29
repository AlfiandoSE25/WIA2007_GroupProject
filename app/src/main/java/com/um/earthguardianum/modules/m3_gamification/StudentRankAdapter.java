package com.um.earthguardianum.modules.m3_gamification;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.um.earthguardianum.R;
import com.um.earthguardianum.core.models.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StudentRankAdapter extends RecyclerView.Adapter<StudentRankAdapter.ViewHolder> {

    public static class StudentRankItem {
        private int rank;
        private User user;
        private boolean isCurrentUser;

        public StudentRankItem(int rank, User user, boolean isCurrentUser) {
            this.rank = rank;
            this.user = user;
            this.isCurrentUser = isCurrentUser;
        }

        public int getRank() { return rank; }
        public User getUser() { return user; }
        public boolean isCurrentUser() { return isCurrentUser; }
    }

    private List<StudentRankItem> studentList = new ArrayList<>();

    public void setStudentList(List<StudentRankItem> list) {
        this.studentList = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student_rank, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StudentRankItem item = studentList.get(position);
        User u = item.getUser();

        if (item.getRank() == 1) holder.tvRankNum.setText("🥇");
        else if (item.getRank() == 2) holder.tvRankNum.setText("🥈");
        else if (item.getRank() == 3) holder.tvRankNum.setText("🥉");
        else holder.tvRankNum.setText("#" + item.getRank());

        String name = u.getName() != null && !u.getName().isEmpty() ? u.getName() : "Student";
        holder.tvStudentName.setText(name);

        String abbr = extractAbbreviation(u.getFaculty());
        holder.tvFacultyStats.setText(String.format(Locale.US, "%s · %.1f kg CO₂ saved", abbr, u.getTotalCo2Saved()));
        holder.tvPoints.setText(String.format(Locale.US, "%,d Pts", u.getEcoPoints()));

        if (item.isCurrentUser()) {
            holder.tvYouTag.setVisibility(View.VISIBLE);
            holder.cardStudentRank.setStrokeColor(androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), com.um.earthguardianum.R.color.eco_accent));
            holder.cardStudentRank.setStrokeWidth(3);
        } else {
            holder.tvYouTag.setVisibility(View.GONE);
            holder.cardStudentRank.setStrokeColor(androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), com.um.earthguardianum.R.color.eco_primary_light));
            holder.cardStudentRank.setStrokeWidth(1);
        }
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    private String extractAbbreviation(String facultyFullName) {
        if (facultyFullName == null || facultyFullName.isEmpty()) return "UM";
        int startParen = facultyFullName.indexOf('(');
        int endParen = facultyFullName.indexOf(')');
        if (startParen != -1 && endParen > startParen) {
            return facultyFullName.substring(startParen + 1, endParen);
        }
        return "UM";
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardStudentRank;
        TextView tvRankNum, tvStudentName, tvYouTag, tvFacultyStats, tvPoints;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardStudentRank = itemView.findViewById(R.id.card_student_rank);
            tvRankNum = itemView.findViewById(R.id.tv_student_rank_num);
            tvStudentName = itemView.findViewById(R.id.tv_student_name);
            tvYouTag = itemView.findViewById(R.id.tv_you_tag);
            tvFacultyStats = itemView.findViewById(R.id.tv_student_faculty);
            tvPoints = itemView.findViewById(R.id.tv_student_points);
        }
    }
}