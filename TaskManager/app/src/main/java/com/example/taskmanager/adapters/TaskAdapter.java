package com.example.taskmanager.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.taskmanager.R;
import com.example.taskmanager.models.Task;

import java.util.List;

public class TaskAdapter extends ArrayAdapter<Task> {

    private Context context;
    private int resource;

    public TaskAdapter(@NonNull Context context, int resource, @NonNull List<Task> objects) {
        super(context, resource, objects);
        this.context = context;
        this.resource = resource;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(resource, parent, false);
        }

        Task task = getItem(position);

        if (task != null) {
            TextView tvTitle = convertView.findViewById(R.id.tvTaskTitle);
            TextView tvDescription = convertView.findViewById(R.id.tvTaskDescription);
            TextView tvDueDate = convertView.findViewById(R.id.tvTaskDueDate);
            TextView tvStatus = convertView.findViewById(R.id.tvTaskStatus);
            TextView tvPriority = convertView.findViewById(R.id.tvTaskPriority);
            View viewPriorityBar = convertView.findViewById(R.id.viewPriorityBar);

            tvTitle.setText(task.getTitle());
            tvDescription.setText(task.getDescription());
            tvDueDate.setText(task.getDueDate());
            tvStatus.setText(task.getStatus());
            tvPriority.setText(task.getPriority());

            // Set colors based on priority
            int priorityColor;
            switch (task.getPriority()) {
                case "Haute":
                    priorityColor = ContextCompat.getColor(context, R.color.priority_high);
                    break;
                case "Moyenne":
                    priorityColor = ContextCompat.getColor(context, R.color.priority_medium);
                    break;
                case "Basse":
                    priorityColor = ContextCompat.getColor(context, R.color.priority_low);
                    break;
                default:
                    priorityColor = ContextCompat.getColor(context, R.color.grey);
                    break;
            }
            viewPriorityBar.setBackgroundColor(priorityColor);
            tvPriority.setBackgroundColor(priorityColor);


            if ("Terminée".equals(task.getStatus())) {
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_done));
            } else {
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_in_progress));
            }
        }

        return convertView;
    }
}
