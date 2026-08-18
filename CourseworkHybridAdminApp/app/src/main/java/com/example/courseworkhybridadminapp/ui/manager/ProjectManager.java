package com.example.courseworkhybridadminapp.ui.manager;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.courseworkhybridadminapp.R;
import com.example.courseworkhybridadminapp.model.Project;

import java.util.List;

public class ProjectManager extends RecyclerView.Adapter<ProjectManager.ProjectViewHolder> {

    public interface OnProjectActionListener {
        void onEditClick(Project project);
        void onDeleteClick(Project project);
        void onItemClick(Project project);
    }

    private final Context context;
    private List<Project> projectList;
    private final OnProjectActionListener listener;

    public ProjectManager(Context context, List<Project> projectList,
                          OnProjectActionListener listener) {
        this.context     = context;
        this.projectList = projectList;
        this.listener    = listener;
    }

    @NonNull
    @Override
    public ProjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_project, parent, false);
        return new ProjectViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProjectViewHolder holder, int position) {
        Project project = projectList.get(position);

        holder.tvName.setText(project.getName());
        holder.tvManager.setText("👤 " + project.getManager());
        holder.tvDateRange.setText("📅 " + project.getStartDate() + " → " + project.getEndDate());
        holder.tvBudget.setText("💰 $" + String.format("%,.0f", project.getBudget()));
        holder.tvStatus.setText(project.getStatus());
        holder.tvStatus.setBackgroundColor(getStatusColor(project.getStatus()));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(project);
        });
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEditClick(project);
        });
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(project);
        });
    }

    @Override
    public int getItemCount() { return projectList != null ? projectList.size() : 0; }

    public void updateData(List<Project> newList) {
        this.projectList = newList;
        notifyDataSetChanged();
    }

    private int getStatusColor(String status) {
        if (status == null) return Color.GRAY;
        switch (status) {
            case "Active":    return Color.parseColor("#4CAF50");
            case "Completed": return Color.parseColor("#2196F3");
            case "On Hold":   return Color.parseColor("#FF9800");
            default:          return Color.GRAY;
        }
    }

    static class ProjectViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvManager, tvDateRange, tvBudget, tvStatus;
        Button   btnEdit, btnDelete;

        public ProjectViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName      = itemView.findViewById(R.id.tvProjectName);
            tvManager   = itemView.findViewById(R.id.tvManager);
            tvDateRange = itemView.findViewById(R.id.tvDateRange);
            tvBudget    = itemView.findViewById(R.id.tvBudget);
            tvStatus    = itemView.findViewById(R.id.tvStatus);
            btnEdit     = itemView.findViewById(R.id.btnEdit);
            btnDelete   = itemView.findViewById(R.id.btnDelete);
        }
    }
}