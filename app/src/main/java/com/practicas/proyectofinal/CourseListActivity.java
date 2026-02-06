package com.practicas.proyectofinal;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.practicas.proyectofinal.adapter.CourseAdapter;
import com.practicas.proyectofinal.api.ApiClient;
import com.practicas.proyectofinal.api.MoodleApiService;
import com.practicas.proyectofinal.model.Course;
import com.practicas.proyectofinal.model.EnrolledCoursesResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CourseListActivity extends AppCompatActivity implements CourseAdapter.OnItemClickListener {

    private static final String TAG = "CourseListActivity";

    private RecyclerView coursesRecyclerView;
    private CourseAdapter courseAdapter;
    private List<Course> courseList = new ArrayList<>();

    private int moodleUserId;
    private String moodleWsToken;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_list);

        moodleUserId = getIntent().getIntExtra("MOODLE_USER_ID", -1); // Keep for now, might be useful later
        moodleWsToken = getIntent().getStringExtra("MOODLE_WS_TOKEN");

        coursesRecyclerView = findViewById(R.id.courses_recycler_view);
        coursesRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Pass 'this' as the OnItemClickListener
        courseAdapter = new CourseAdapter(courseList, this);
        coursesRecyclerView.setAdapter(courseAdapter);

        if (moodleWsToken != null) {
            fetchCourses();
        } else {
            Toast.makeText(this, "Error: No se pudo obtener la información del usuario.", Toast.LENGTH_LONG).show();
            Log.e(TAG, "Moodle Token is invalid.");
        }
    }

    private void fetchCourses() {
        MoodleApiService moodleApiService = ApiClient.getClient().create(MoodleApiService.class);
        Call<EnrolledCoursesResponse> call = moodleApiService.getEnrolledCourses(
                moodleWsToken,
                "core_course_get_enrolled_courses_by_timeline_classification",
                "json",
                "all"
        );

        call.enqueue(new Callback<EnrolledCoursesResponse>() {
            @Override
            public void onResponse(Call<EnrolledCoursesResponse> call, Response<EnrolledCoursesResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Course> courses = response.body().getCourses();
                    if (courses != null) {
                        Log.d(TAG, "Courses fetched successfully. Count: " + courses.size());
                        courseList.clear();
                        courseList.addAll(courses);
                        courseAdapter.notifyDataSetChanged();

                        if (courses.isEmpty()) {
                            Toast.makeText(CourseListActivity.this, "No estás matriculado en ningún curso.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.e(TAG, "API call to fetch courses returned a null list.");
                        Toast.makeText(CourseListActivity.this, "No se pudieron cargar los cursos (lista nula).", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorBodyString = "";
                    try {
                        if (response.errorBody() != null) errorBodyString = response.errorBody().string();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    Log.e(TAG, "Failed to fetch courses. Code: " + response.code() + " | Error Body: " + errorBodyString);
                    Toast.makeText(CourseListActivity.this, "Error al obtener los cursos: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<EnrolledCoursesResponse> call, Throwable t) {
                Log.e(TAG, "API call to fetch courses failed: ", t);
                Toast.makeText(CourseListActivity.this, "Fallo de conexión al obtener cursos.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onItemClick(Course course) {
        Log.d(TAG, "Clicked on course: " + course.getFullName());
        Intent intent = new Intent(this, CourseDetailActivity.class);
        intent.putExtra("COURSE_ID", course.getId());
        intent.putExtra("COURSE_NAME", course.getFullName());
        intent.putExtra("MOODLE_WS_TOKEN", moodleWsToken);
        startActivity(intent);
    }
}
