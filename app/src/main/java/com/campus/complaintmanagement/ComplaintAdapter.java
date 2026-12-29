package com.campus.complaintmanagement;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView Adapter for displaying complaint cards in both
 * Student "My Complaints" and Admin Dashboard screens.
 */
public class ComplaintAdapter extends RecyclerView.Adapter<ComplaintAdapter.ComplaintViewHolder> {

    public interface OnComplaintClickListener {
        void onComplaintClick(Complaint complaint);
    }

    private final Context context;
    private final List<Complaint> complaintList = new ArrayList<>();
    private final OnComplaintClickListener listener;

    public ComplaintAdapter(Context context, List<Complaint> initialList, OnComplaintClickListener listener) {
        this.context = context;
        if (initialList != null) {
            this.complaintList.addAll(initialList);
        }
        this.listener = listener;
    }

    public void updateList(List<Complaint> newList) {
        complaintList.clear();
        if (newList != null) {
            complaintList.addAll(newList);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ComplaintViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_complaint, parent, false);
        return new ComplaintViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ComplaintViewHolder holder, int position) {
        Complaint complaint = complaintList.get(position);

        holder.tvComplaintId.setText(complaint.getComplaintId());
        holder.tvSubject.setText(complaint.getSubject());
        holder.tvCategoryBadge.setText(complaint.getCategory());
        holder.tvStudentMeta.setText(complaint.getStudentName() + " • " + complaint.getEnrollmentNumber());
        holder.tvDate.setText(complaint.getComplaintDate());

        // Apply color-coded status badge and progress indicator
        String status = complaint.getStatus();
        holder.tvStatusBadge.setText(status);

        int textColor = getStatusColor(context, status);
        int bgColor = getStatusBgColor(context, status);
        int progress = getStatusProgress(status);

        holder.tvStatusBadge.setTextColor(textColor);
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setShape(GradientDrawable.RECTANGLE);
        badgeBg.setCornerRadius(dpToPx(20));
        badgeBg.setColor(bgColor);
        holder.tvStatusBadge.setBackground(badgeBg);

        holder.statusProgress.setProgressCompat(progress, false);
        holder.statusProgress.setIndicatorColor(textColor);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onComplaintClick(complaint);
            }
        });
    }

    @Override
    public int getItemCount() {
        return complaintList.size();
    }

    private float dpToPx(int dp) {
        return dp * context.getResources().getDisplayMetrics().density;
    }

    /**
     * Shared helper to get the primary text/indicator color for a complaint status.
     */
    public static int getStatusColor(Context context, String status) {
        if (status == null) {
            return ContextCompat.getColor(context, R.color.status_pending);
        }
        switch (status) {
            case DatabaseHelper.STATUS_IN_PROGRESS:
                return ContextCompat.getColor(context, R.color.status_in_progress);
            case DatabaseHelper.STATUS_RESOLVED:
                return ContextCompat.getColor(context, R.color.status_resolved);
            case DatabaseHelper.STATUS_REJECTED:
                return ContextCompat.getColor(context, R.color.status_rejected);
            case DatabaseHelper.STATUS_PENDING:
            default:
                return ContextCompat.getColor(context, R.color.status_pending);
        }
    }

    /**
     * Shared helper to get the soft pill background color for a complaint status.
     */
    public static int getStatusBgColor(Context context, String status) {
        if (status == null) {
            return ContextCompat.getColor(context, R.color.status_pending_bg);
        }
        switch (status) {
            case DatabaseHelper.STATUS_IN_PROGRESS:
                return ContextCompat.getColor(context, R.color.status_in_progress_bg);
            case DatabaseHelper.STATUS_RESOLVED:
                return ContextCompat.getColor(context, R.color.status_resolved_bg);
            case DatabaseHelper.STATUS_REJECTED:
                return ContextCompat.getColor(context, R.color.status_rejected_bg);
            case DatabaseHelper.STATUS_PENDING:
            default:
                return ContextCompat.getColor(context, R.color.status_pending_bg);
        }
    }

    /**
     * Shared helper returning visual progress percentage for a status.
     */
    public static int getStatusProgress(String status) {
        if (status == null) {
            return 25;
        }
        switch (status) {
            case DatabaseHelper.STATUS_IN_PROGRESS:
                return 60;
            case DatabaseHelper.STATUS_RESOLVED:
            case DatabaseHelper.STATUS_REJECTED:
                return 100;
            case DatabaseHelper.STATUS_PENDING:
            default:
                return 25;
        }
    }

    static class ComplaintViewHolder extends RecyclerView.ViewHolder {
        final TextView tvComplaintId;
        final TextView tvStatusBadge;
        final TextView tvSubject;
        final TextView tvCategoryBadge;
        final TextView tvStudentMeta;
        final TextView tvDate;
        final LinearProgressIndicator statusProgress;

        ComplaintViewHolder(@NonNull View itemView) {
            super(itemView);
            tvComplaintId = itemView.findViewById(R.id.tvComplaintId);
            tvStatusBadge = itemView.findViewById(R.id.tvStatusBadge);
            tvSubject = itemView.findViewById(R.id.tvSubject);
            tvCategoryBadge = itemView.findViewById(R.id.tvCategoryBadge);
            tvStudentMeta = itemView.findViewById(R.id.tvStudentMeta);
            tvDate = itemView.findViewById(R.id.tvDate);
            statusProgress = itemView.findViewById(R.id.statusProgress);
        }
    }
}
