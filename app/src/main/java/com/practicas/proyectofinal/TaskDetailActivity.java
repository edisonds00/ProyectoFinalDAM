package com.practicas.proyectofinal;

import android.os.Bundle;
import android.text.Html;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.practicas.proyectofinal.api.ApiClient;
import com.practicas.proyectofinal.api.MoodleApiService;
import com.practicas.proyectofinal.model.SubmissionStatusResponse;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TaskDetailActivity extends AppCompatActivity {

    private static final String TAG = "TaskDetailActivity";

    private TextView taskDescription;
    private EditText taskSubmissionText;
    private Button submitTaskButton;

    private int taskInstanceId;
    private String moodleWsToken;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);

        taskInstanceId = getIntent().getIntExtra("TASK_INSTANCE_ID", -1);
        moodleWsToken = getIntent().getStringExtra("MOODLE_WS_TOKEN");

        Log.d(TAG, "onCreate: taskInstanceId = " + taskInstanceId);
        Log.d(TAG, "onCreate: moodleWsToken = " + moodleWsToken);


        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Detalle de la Tarea");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        taskDescription = findViewById(R.id.task_description);
        taskSubmissionText = findViewById(R.id.task_submission_text);
        submitTaskButton = findViewById(R.id.submit_task_button);

        if (taskInstanceId != -1 && moodleWsToken != null) {
            fetchTaskDetails();
        } else {
            Log.e(TAG, "onCreate: Invalid taskInstanceId or moodleWsToken.");
            Toast.makeText(this, "Error: ID de tarea inválido.", Toast.LENGTH_LONG).show();
        }

        submitTaskButton.setOnClickListener(v -> saveSubmission());
    }

    private void fetchTaskDetails() {
        Log.d(TAG, "fetchTaskDetails: Fetching details for task instance " + taskInstanceId);
        MoodleApiService apiService = ApiClient.getClient().create(MoodleApiService.class);
        Call<SubmissionStatusResponse> call = apiService.getSubmissionStatus(
                moodleWsToken,
                "mod_assign_get_submission_status",
                "json",
                taskInstanceId
        );

        call.enqueue(new Callback<SubmissionStatusResponse>() {
            @Override
            public void onResponse(Call<SubmissionStatusResponse> call, Response<SubmissionStatusResponse> response) {
                Log.d(TAG, "onResponse: Received response for task details.");
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "onResponse: Response is successful and body is not null.");
                    Log.d(TAG, "onResponse: Body: " + new Gson().toJson(response.body()));

                    SubmissionStatusResponse data = response.body();

                    if (data.getAssignmentData() != null && data.getAssignmentData().getDescription() != null) {
                        String description = data.getAssignmentData().getDescription();
                        Log.d(TAG, "onResponse: Description found: " + description);
                        taskDescription.setText(Html.fromHtml(description, Html.FROM_HTML_MODE_COMPACT));
                    } else {
                        Log.w(TAG, "onResponse: Assignment data or description is null.");
                    }

                    if (data.getLastAttempt() != null && data.getLastAttempt().getSubmission() != null) {
                        String onlineText = data.getLastAttempt().getSubmission().getOnlineText();
                        if (onlineText != null) {
                            Log.d(TAG, "onResponse: Previous submission text found: " + onlineText);
                            taskSubmissionText.setText(Html.fromHtml(onlineText, Html.FROM_HTML_MODE_COMPACT));
                        } else {
                            Log.d(TAG, "onResponse: Previous submission online text is null.");
                        }
                    } else {
                        Log.w(TAG, "onResponse: Last attempt or submission is null.");
                    }
                } else {
                    Log.e(TAG, "onResponse: Error fetching task details. Code: " + response.code());
                    if(response.errorBody() != null) {
                        try {
                            Log.e(TAG, "onResponse: Error Body: " + response.errorBody().string());
                        } catch (IOException e) {
                            Log.e(TAG, "onResponse: Error reading error body.", e);
                        }
                    }
                    Toast.makeText(TaskDetailActivity.this, "Error al cargar detalles.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<SubmissionStatusResponse> call, Throwable t) {
                Log.e(TAG, "API call to fetch task details failed: ", t);
                Toast.makeText(TaskDetailActivity.this, "Fallo de conexión.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveSubmission() {
        String submissionText = taskSubmissionText.getText().toString();
        Log.d(TAG, "saveSubmission: Saving submission text: " + submissionText);

        MoodleApiService apiService = ApiClient.getClient().create(MoodleApiService.class);
        Call<Object> call = apiService.saveSubmission(
                moodleWsToken,
                "mod_assign_save_submission",
                "json",
                taskInstanceId,
                submissionText,
                1 // Format: 1 for HTML
        );

        call.enqueue(new Callback<Object>() {
            @Override
            public void onResponse(Call<Object> call, Response<Object> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "Submission successful.");
                    Toast.makeText(TaskDetailActivity.this, "Entrega guardada con éxito", Toast.LENGTH_SHORT).show();
                    finish(); // Go back to the previous screen
                } else {
                    Log.e(TAG, "Error saving submission. Code: " + response.code() + " - " + response.message());
                    if(response.errorBody() != null) {
                        try {
                            Log.e(TAG, "onResponse: Error Body: " + response.errorBody().string());
                        } catch (IOException e) {
                            Log.e(TAG, "onResponse: Error reading error body.", e);
                        }
                    }
                    Toast.makeText(TaskDetailActivity.this, "Error al guardar la entrega.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Object> call, Throwable t) {
                Log.e(TAG, "API call to save submission failed: ", t);
                Toast.makeText(TaskDetailActivity.this, "Fallo de conexión al guardar.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
