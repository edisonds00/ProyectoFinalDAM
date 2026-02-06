package com.practicas.proyectofinal;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.practicas.proyectofinal.adapter.DiscussionPostAdapter;
import com.practicas.proyectofinal.api.ApiClient;
import com.practicas.proyectofinal.api.MoodleApiService;
import com.practicas.proyectofinal.model.DiscussionPost;
import com.practicas.proyectofinal.model.DiscussionPostsResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DiscussionActivity extends AppCompatActivity {

    private static final String TAG = "DiscussionActivity";

    private RecyclerView postsRecyclerView;
    private DiscussionPostAdapter postAdapter;
    private List<DiscussionPost> postList = new ArrayList<>();
    private EditText replyText;
    private Button sendReplyButton;

    private int discussionId;
    private String moodleWsToken;
    private int replyToPostId = -1; // ID of the post to reply to (usually the first post)
    private String replySubject = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_discussion);

        discussionId = getIntent().getIntExtra("DISCUSSION_ID", -1);
        moodleWsToken = getIntent().getStringExtra("MOODLE_WS_TOKEN");

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Discusión");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        postsRecyclerView = findViewById(R.id.discussion_posts_recycler_view);
        replyText = findViewById(R.id.reply_text);
        sendReplyButton = findViewById(R.id.send_reply_button);

        postsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        postAdapter = new DiscussionPostAdapter(postList);
        postsRecyclerView.setAdapter(postAdapter);

        if (discussionId != -1 && moodleWsToken != null) {
            fetchPosts();
        } else {
            Toast.makeText(this, "Error: ID de discusión inválido.", Toast.LENGTH_LONG).show();
        }

        sendReplyButton.setOnClickListener(v -> sendReply());
    }

    private void fetchPosts() {
        MoodleApiService apiService = ApiClient.getClient().create(MoodleApiService.class);
        Call<DiscussionPostsResponse> call = apiService.getDiscussionPosts(
                moodleWsToken,
                "mod_forum_get_discussion_posts",
                "json",
                discussionId
        );

        call.enqueue(new Callback<DiscussionPostsResponse>() {
            @Override
            public void onResponse(Call<DiscussionPostsResponse> call, Response<DiscussionPostsResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getPosts() != null) {
                    Log.d(TAG, "Posts fetched successfully. Count: " + response.body().getPosts().size());
                    postList.clear();
                    postList.addAll(response.body().getPosts());
                    postAdapter.notifyDataSetChanged();

                    // Prepare for replying: get the ID and subject of the first post
                    if (!postList.isEmpty()) {
                        DiscussionPost firstPost = postList.get(0);
                        replyToPostId = firstPost.getId();
                        replySubject = "Re: " + firstPost.getSubject();
                    }

                } else {
                    //Log.e(TAG, "Error fetching posts. Code: " + response.code());
                    //Toast.makeText(DiscussionActivity.this, "Error al cargar los mensajes.", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error fetching posts. Code: " + response.code());
                    if (response.errorBody() != null) {
                        try {
                            String error = response.errorBody().string();
                            Log.e(TAG, "Error body: " + error);
                        } catch (Exception e) {
                            Log.e(TAG, "Error reading error body", e);
                        }
                    }
                    Toast.makeText(DiscussionActivity.this, "Error al cargar los mensajes.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<DiscussionPostsResponse> call, Throwable t) {
                Log.e(TAG, "API call to fetch posts failed: ", t);
                Toast.makeText(DiscussionActivity.this, "Fallo de conexión.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendReply() {
        String message = replyText.getText().toString().trim();
        if (TextUtils.isEmpty(message)) {
            Toast.makeText(this, "El mensaje no puede estar vacío", Toast.LENGTH_SHORT).show();
            return;
        }

        if (replyToPostId == -1) {
            Toast.makeText(this, "No se puede responder, no se encontró el mensaje original.", Toast.LENGTH_SHORT).show();
            return;
        }

        MoodleApiService apiService = ApiClient.getClient().create(MoodleApiService.class);
        Call<Object> call = apiService.addDiscussionPost(
                moodleWsToken,
                "mod_forum_add_discussion_post",
                "json",
                replyToPostId,
                replySubject,
                message
        );

        call.enqueue(new Callback<Object>() {
            @Override
            public void onResponse(Call<Object> call, Response<Object> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "Reply sent successfully.");
                    Toast.makeText(DiscussionActivity.this, "Respuesta enviada", Toast.LENGTH_SHORT).show();
                    replyText.setText("");
                    fetchPosts(); // Refresh the posts list to show the new reply
                } else {
                    Log.e(TAG, "Error sending reply. Code: " + response.code());
                    Toast.makeText(DiscussionActivity.this, "Error al enviar la respuesta.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Object> call, Throwable t) {
                Log.e(TAG, "API call to send reply failed: ", t);
                Toast.makeText(DiscussionActivity.this, "Fallo de conexión al enviar.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
