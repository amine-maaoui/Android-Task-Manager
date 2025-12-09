// Ensure this package name matches your project's package name
package com.example.taskmanager.activities; // <-- FIX IS HERE

import com.example.taskmanager.R;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import android.content.Intent;
import android.view.View;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView tvTotalCount, tvCompletedCount, tvInProgressCount;
    private Spinner spinnerStatusFilter, spinnerPriorityFilter;
    private ListView listViewTasks;
    private TextView tvEmptyState;
    private FloatingActionButton fabAddTask;

    private com.example.taskmanager.database.DatabaseHelper databaseHelper;
    private com.example.taskmanager.adapters.TaskAdapter taskAdapter;
    private java.util.List<com.example.taskmanager.models.Task> taskList;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_dashboard);

        initViews();

        setSupportActionBar(toolbar);

        databaseHelper = new com.example.taskmanager.database.DatabaseHelper(this);

        userId = getIntent().getIntExtra("USER_ID", -1);

        if (userId == -1) {
            finish();
            return;
        }


        taskList = new java.util.ArrayList<>();
        taskAdapter = new com.example.taskmanager.adapters.TaskAdapter(this, R.layout.item_task, taskList);
        listViewTasks.setAdapter(taskAdapter);


        fabAddTask.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, AddEditTaskActivity.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
            }
        });


        listViewTasks.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(android.widget.AdapterView<?> parent, View view, int position, long id) {
                com.example.taskmanager.models.Task selectedTask = taskList.get(position);
                Intent intent = new Intent(DashboardActivity.this, AddEditTaskActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.putExtra("TASK_ID", selectedTask.getId());
                startActivity(intent);
            }
        });

        setupFilters();
        loadTasks();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    private void initViews() {

        toolbar = findViewById(R.id.toolbar);


        tvTotalCount = findViewById(R.id.tvTotalCount);
        tvCompletedCount = findViewById(R.id.tvCompletedCount);
        tvInProgressCount = findViewById(R.id.tvInProgressCount);


        spinnerStatusFilter = findViewById(R.id.spinnerStatusFilter);
        spinnerPriorityFilter = findViewById(R.id.spinnerPriorityFilter);


        listViewTasks = findViewById(R.id.listViewTasks);
        tvEmptyState = findViewById(R.id.tvEmptyState);


        fabAddTask = findViewById(R.id.fabAddTask);
    }

    private void setupFilters() {
        // Setup Status Spinner
        android.widget.ArrayAdapter<CharSequence> statusAdapter = android.widget.ArrayAdapter.createFromResource(this,
                R.array.status_filter_array, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatusFilter.setAdapter(statusAdapter);

        spinnerStatusFilter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                loadTasks();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });


        android.widget.ArrayAdapter<CharSequence> priorityAdapter = android.widget.ArrayAdapter.createFromResource(this,
                R.array.priority_filter_array, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriorityFilter.setAdapter(priorityAdapter);

        spinnerPriorityFilter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                loadTasks();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
    }

    private void loadTasks() {
        taskList.clear();

        String statusFilter = spinnerStatusFilter.getSelectedItem().toString();
        String priorityFilter = spinnerPriorityFilter.getSelectedItem().toString();


        boolean filterByStatus = !statusFilter.equals("Tout");
        boolean filterByPriority = !priorityFilter.equals("Tout");

        List<com.example.taskmanager.models.Task> allTasks = databaseHelper.getAllTasks(userId);

        for (com.example.taskmanager.models.Task task : allTasks) {
            boolean matchesStatus = !filterByStatus || task.getStatus().equals(statusFilter);
            boolean matchesPriority = !filterByPriority || task.getPriority().equals(priorityFilter);

            if (matchesStatus && matchesPriority) {
                taskList.add(task);
            }
        }

        taskAdapter.notifyDataSetChanged();
        updateStatistics();

        if (taskList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            listViewTasks.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            listViewTasks.setVisibility(View.VISIBLE);
        }
    }

    private void updateStatistics() {
        int total = databaseHelper.getTotalTaskCount(userId);
        int completed = databaseHelper.getTaskCountByStatus(userId, "Terminée");
        int inProgress = databaseHelper.getTaskCountByStatus(userId, "En cours");

        tvTotalCount.setText(String.valueOf(total));
        tvCompletedCount.setText(String.valueOf(completed));
        tvInProgressCount.setText(String.valueOf(inProgress));
    }
}
