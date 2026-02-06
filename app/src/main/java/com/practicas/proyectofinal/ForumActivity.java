package com.practicas.proyectofinal;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.practicas.proyectofinal.adapter.ForumDiscussionAdapter;
import com.practicas.proyectofinal.api.ApiClient;
import com.practicas.proyectofinal.api.MoodleApiService;
import com.practicas.proyectofinal.model.ForumDiscussion;
import com.practicas.proyectofinal.model.ForumDiscussionsResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForumActivity extends AppCompatActivity implements ForumDiscussionAdapter.OnDiscussionClickListener {

    private static final String TAG = "ForumActivity";

    private RecyclerView discussionsRecyclerView;
    private ForumDiscussionAdapter discussionAdapter;
    private List<ForumDiscussion> discussionList = new ArrayList<>();

    private int forumId;
    private String moodleWsToken;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forum);

        forumId = getIntent().getIntExtra("FORUM_ID", -1);
        moodleWsToken = getIntent().getStringExtra("MOODLE_WS_TOKEN");

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Discusiones del Foro");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        discussionsRecyclerView = findViewById(R.id.forum_discussions_recycler_view);
        discussionsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        discussionAdapter = new ForumDiscussionAdapter(discussionList);
        discussionAdapter.setOnDiscussionClickListener(this);
        discussionsRecyclerView.setAdapter(discussionAdapter);

        if (forumId != -1 && moodleWsToken != null) {
            fetchDiscussions();
        } else {
            Toast.makeText(this, "Error: ID de foro inválido.", Toast.LENGTH_LONG).show();
        }
    }

    private void fetchDiscussions() {
        MoodleApiService apiService = ApiClient.getClient().create(MoodleApiService.class);
        Call<ForumDiscussionsResponse> call = apiService.getForumDiscussions(
                moodleWsToken,
                "mod_forum_get_forum_discussions",
                "json",
                forumId
        );

        call.enqueue(new Callback<ForumDiscussionsResponse>() {
            @Override
            public void onResponse(Call<ForumDiscussionsResponse> call, Response<ForumDiscussionsResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getDiscussions() != null) {
                    Log.d(TAG, "Discussions fetched successfully. Count: " + response.body().getDiscussions().size());
                    discussionList.clear();
                    discussionList.addAll(response.body().getDiscussions());
                    discussionAdapter.notifyDataSetChanged();
                } else {
                    Log.e(TAG, "Error fetching discussions. Code: " + response.code());
                    Toast.makeText(ForumActivity.this, "Error al cargar las discusiones.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ForumDiscussionsResponse> call, Throwable t) {
                Log.e(TAG, "API call to fetch discussions failed: ", t);
                Toast.makeText(ForumActivity.this, "Fallo de conexión.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDiscussionClick(ForumDiscussion discussion) {
        Log.d(TAG, "Clicked on discussion: " + discussion.getName());
        Intent intent = new Intent(this, DiscussionActivity.class);
        intent.putExtra("DISCUSSION_ID", discussion.getDiscussionId());
        intent.putExtra("MOODLE_WS_TOKEN", moodleWsToken);
        startActivity(intent);
    }
}
