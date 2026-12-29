package com.um.earthguardianum.modules.m3_gamification;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.um.earthguardianum.R;
import com.um.earthguardianum.core.models.FacultyScore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FacultyRankAdapter extends RecyclerView.Adapter<FacultyRankAdapter.ViewHolder> {

    private List<FacultyScore> facultyList = new ArrayList<>();
    private String userFacultyName = "";

    public void setFacultyList(List<FacultyScore> list, String userFacultyName) {
        this.facultyList = list != null ? list : new ArrayList<>();
        this.userFacultyName = userFacultyName != null ? userFacultyName : "";
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_faculty_rank, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FacultyScore item = facultyList.get(position);

        holder.tvRankNum.setText("#" + item.getRank());
        holder.tvFacultyAbbr.setText(item.getFacultyAbbr());
        holder.tvFacultyFullName.setText(item.getFacultyName());
        holder.tvTotalPoints.setText(String.format(Locale.US, "%,d", item.getTotalEcoPoints()));
        holder.tvFacultyStats.setText(String.format(Locale.US, "%d Students · %.1f kg CO₂ saved",
                item.getStudentCount(), item.getTotalCo2Saved()));

        boolean isUserFac = userFacultyName.equalsIgnoreCase(item.getFacultyName());
        if (isUserFac) {
            holder.tvYourFacultyTag.setVisibility(View.VISIBLE);
            holder.cardFacultyRank.setStrokeColor(androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), com.um.earthguardianum.R.color.eco_accent));
            holder.cardFacultyRank.setStrokeWidth(4);
        } else {
            holder.tvYourFacultyTag.setVisibility(View.GONE);
            holder.cardFacultyRank.setStrokeColor(androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), com.um.earthguardianum.R.color.eco_primary_light));
            holder.cardFacultyRank.setStrokeWidth(2);
        }

        if (item.getRank() == 1) {
            holder.layoutRankBadge.setBackgroundResource(R.drawable.bg_m2_chip);
            holder.tvRankNum.setText("🥇");
        } else if (item.getRank() == 2) {
            holder.layoutRankBadge.setBackgroundResource(R.drawable.bg_m2_chip);
            holder.tvRankNum.setText("🥈");
        } else if (item.getRank() == 3) {
            holder.layoutRankBadge.setBackgroundResource(R.drawable.bg_m2_chip);
            holder.tvRankNum.setText("🥉");
        } else {
            holder.tvRankNum.setText("#" + item.getRank());
        }
    }

    @Override
    public int getItemCount() {
        return facultyList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardFacultyRank;
        FrameLayout layoutRankBadge;
        TextView tvRankNum, tvFacultyAbbr, tvYourFacultyTag, tvFacultyFullName, tvFacultyStats, tvTotalPoints;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardFacultyRank = itemView.findViewById(R.id.card_faculty_rank);
            layoutRankBadge = itemView.findViewById(R.id.layout_rank_badge);
            tvRankNum = itemView.findViewById(R.id.tv_faculty_rank_num);
            tvFacultyAbbr = itemView.findViewById(R.id.tv_faculty_abbr);
            tvYourFacultyTag = itemView.findViewById(R.id.tv_your_faculty_tag);
            tvFacultyFullName = itemView.findViewById(R.id.tv_faculty_full_name);
            tvFacultyStats = itemView.findViewById(R.id.tv_faculty_stats);
            tvTotalPoints = itemView.findViewById(R.id.tv_faculty_total_points);
        }
    }
}