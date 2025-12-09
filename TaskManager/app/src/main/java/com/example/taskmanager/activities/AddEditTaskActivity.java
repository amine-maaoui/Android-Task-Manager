package com.example.taskmanager.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.taskmanager.R;
import com.example.taskmanager.database.DatabaseHelper;
import com.example.taskmanager.models.Task;
import java.util.Calendar;
import java.util.Locale;

public class AddEditTaskActivity extends AppCompatActivity {

    private EditText etTitle, etDescription, etDueDate;
    private Spinner spinnerPriority, spinnerStatus;
    private Button btnSave, btnCancel;
    private ImageButton btnSelectDate;
    private DatabaseHelper databaseHelper;
    private int userId;
    private int taskId = -1;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        databaseHelper = new DatabaseHelper(this);

        userId = getIntent().getIntExtra("USER_ID", -1);
        if (getIntent().hasExtra("TASK_ID")) {
            taskId = getIntent().getIntExtra("TASK_ID", -1);
            isEditMode = true;
        }

        initViews();
        setupSpinners();
        setupDatePicker();

        if (isEditMode && taskId != -1) {
            loadTaskData();
            getSupportActionBar().setTitle("Modifier Tâche");
        } else {
            getSupportActionBar().setTitle("Nouvelle Tâche");
        }

        setupButtons();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etDueDate = findViewById(R.id.etDueDate);
        spinnerPriority = findViewById(R.id.spinnerPriority);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        btnSelectDate = findViewById(R.id.btnSelectDate);
    }

    private void setupSpinners() {
        // Priority Spinner
        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(this,
                R.array.priority_array, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(priorityAdapter);

        // Status Spinner
        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(this,
                R.array.status_array, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(statusAdapter);
    }

    private void setupDatePicker() {
        View.OnClickListener dateClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final Calendar c = Calendar.getInstance();
                int year = c.get(Calendar.YEAR);
                int month = c.get(Calendar.MONTH);
                int day = c.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(AddEditTaskActivity.this,
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                                String selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", year,
                                        monthOfYear + 1, dayOfMonth);
                                etDueDate.setText(selectedDate);
                            }
                        }, year, month, day);
                datePickerDialog.show();
            }
        };

        etDueDate.setOnClickListener(dateClickListener);
        btnSelectDate.setOnClickListener(dateClickListener);
    }

    private void loadTaskData() {
        // Fetch task directly from database using ID
        Task t = databaseHelper.getTaskById(taskId);

        if (t != null) {
            etTitle.setText(t.getTitle());
            etDescription.setText(t.getDescription());
            etDueDate.setText(t.getDueDate());

            // Set Spinners
            setSpinnerValue(spinnerPriority, t.getPriority());
            setSpinnerValue(spinnerStatus, t.getStatus());
        } else {
            Toast.makeText(this, "Erreur: Tâche non trouvée", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setSpinnerValue(Spinner spinner, String value) {
        ArrayAdapter adapter = (ArrayAdapter) spinner.getAdapter();
        if (adapter != null) {
            int position = adapter.getPosition(value);
            if (position >= 0) {
                spinner.setSelection(position);
            }
        }
    }

    private void setupButtons() {
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTask();
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void saveTask() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String priority = spinnerPriority.getSelectedItem().toString();
        String status = spinnerStatus.getSelectedItem().toString();
        String dueDate = etDueDate.getText().toString().trim();

        if (title.isEmpty()) {
            etTitle.setError("Le titre est requis");
            return;
        }

        if (userId == -1) {
            Toast.makeText(this, "Erreur utilisateur", Toast.LENGTH_SHORT).show();
            return;
        }

        Task task = new Task();
        task.setUserId(userId);
        task.setTitle(title);
        task.setDescription(description);
        task.setPriority(priority);
        task.setStatus(status);
        task.setDueDate(dueDate);

        if (isEditMode) {
            task.setId(taskId);
            databaseHelper.updateTask(task);
            Toast.makeText(this, "Tâche mise à jour", Toast.LENGTH_SHORT).show();
        } else {
            databaseHelper.addTask(task);
            Toast.makeText(this, "Tâche ajoutée", Toast.LENGTH_SHORT).show();
        }

        setResult(RESULT_OK);
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
