
package com.practicas.proyectofinal.adapter;

import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.practicas.proyectofinal.R;
import com.practicas.proyectofinal.model.DiscussionPost;

import java.util.List;

public class DiscussionPostAdapter extends RecyclerView.Adapter<DiscussionPostAdapter.PostViewHolder> {

    private List<DiscussionPost> postList;

    public DiscussionPostAdapter(List<DiscussionPost> postList) {
        this.postList = postList;
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.discussion_post_item, parent, false);
        return new PostViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        DiscussionPost post = postList.get(position);
        holder.postAuthor.setText(post.getUserfullname());
        holder.postSubject.setText(post.getSubject());
        // The message from Moodle is in HTML format
        holder.postMessage.setText(Html.fromHtml(post.getMessage(), Html.FROM_HTML_MODE_COMPACT));
    }

    @Override
    public int getItemCount() {
        return postList.size();
    }

    public static class PostViewHolder extends RecyclerView.ViewHolder {
        public TextView postAuthor, postSubject, postMessage;

        public PostViewHolder(View view) {
            super(view);
            postAuthor = view.findViewById(R.id.post_author);
            postSubject = view.findViewById(R.id.post_subject);
            postMessage = view.findViewById(R.id.post_message);
        }
    }
}
