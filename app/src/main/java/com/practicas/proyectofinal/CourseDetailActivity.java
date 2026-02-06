package com.practicas.proyectofinal;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.practicas.proyectofinal.adapter.CourseContentAdapter;
import com.practicas.proyectofinal.api.ApiClient;
import com.practicas.proyectofinal.api.MoodleApiService;
import com.practicas.proyectofinal.model.CourseModule;
import com.practicas.proyectofinal.model.CourseSection;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CourseDetailActivity extends AppCompatActivity implements CourseContentAdapter.OnModuleClickListener {

    private static final String TAG = "CourseDetailActivity";

    private RecyclerView courseContentsRecyclerView;
    private CourseContentAdapter courseContentAdapter;
    private List<Object> contentItems = new ArrayList<>();

    private String courseName;
    private int courseId;
    private String moodleWsToken;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_detail);

        courseId = getIntent().getIntExtra("COURSE_ID", -1);
        courseName = getIntent().getStringExtra("COURSE_NAME");
        moodleWsToken = getIntent().getStringExtra("MOODLE_WS_TOKEN");

        if (getSupportActionBar() != null && courseName != null) {
            getSupportActionBar().setTitle(courseName);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        courseContentsRecyclerView = findViewById(R.id.course_contents_recycler_view);
        courseContentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        courseContentAdapter = new CourseContentAdapter(this, contentItems);
        courseContentAdapter.setOnModuleClickListener(this);
        courseContentsRecyclerView.setAdapter(courseContentAdapter);

        if (courseId != -1 && moodleWsToken != null) {
            fetchCourseContents();
        } else {
            Toast.makeText(this, "Error: No se pudo obtener la información del curso.", Toast.LENGTH_LONG).show();
            Log.e(TAG, "Course ID or Moodle Token is invalid.");
        }
    }

    private void fetchCourseContents() {
        MoodleApiService moodleApiService = ApiClient.getClient().create(MoodleApiService.class);
        Call<List<CourseSection>> call = moodleApiService.getCourseContents(
                moodleWsToken,
                "core_course_get_contents",
                "json",
                courseId
        );

        call.enqueue(new Callback<List<CourseSection>>() {
            @Override
            public void onResponse(Call<List<CourseSection>> call, Response<List<CourseSection>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "Course contents fetched successfully.");
                    contentItems.clear();
                    for (CourseSection section : response.body()) {
                        contentItems.add(section.getName());
                        if (section.getModules() != null) {
                            contentItems.addAll(section.getModules());
                        }
                    }
                    courseContentAdapter.notifyDataSetChanged();
                } else {
                    Log.e(TAG, "Failed to fetch course contents. Code: " + response.code());
                    Toast.makeText(CourseDetailActivity.this, "Error al obtener los contenidos.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<CourseSection>> call, Throwable t) {
                Log.e(TAG, "API call to fetch course contents failed: ", t);
                Toast.makeText(CourseDetailActivity.this, "Fallo de conexión al obtener contenidos.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onModuleClick(CourseModule module) {
        Log.d(TAG, "Module clicked: " + module.getName() + " (type: " + module.getModName() + ")");

        if ("assign".equals(module.getModName())) {
            Intent intent = new Intent(this, TaskDetailActivity.class);
            intent.putExtra("TASK_INSTANCE_ID", module.getInstance());
            intent.putExtra("MOODLE_WS_TOKEN", moodleWsToken);
            startActivity(intent);
        } else if ("forum".equals(module.getModName())) {
            Intent intent = new Intent(this, ForumActivity.class);
            intent.putExtra("FORUM_ID", module.getInstance());
            intent.putExtra("MOODLE_WS_TOKEN", moodleWsToken);
            startActivity(intent);
        } else {
            // TODO: Handle other module types like resources (PDFs, etc.)
            Toast.makeText(this, "Recurso: " + module.getName(), Toast.LENGTH_SHORT).show();
        }
    }
}
