package com.practicas.proyectofinal.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.practicas.proyectofinal.R;
import com.practicas.proyectofinal.model.ForumDiscussion;

import java.util.List;

public class ForumDiscussionAdapter extends RecyclerView.Adapter<ForumDiscussionAdapter.DiscussionViewHolder> {

    private List<ForumDiscussion> discussionList;
    private OnDiscussionClickListener listener;

    public interface OnDiscussionClickListener {
        void onDiscussionClick(ForumDiscussion discussion);
    }

    public void setOnDiscussionClickListener(OnDiscussionClickListener listener) {
        this.listener = listener;
    }

    public ForumDiscussionAdapter(List<ForumDiscussion> discussionList) {
        this.discussionList = discussionList;
    }

    @NonNull
    @Override
    public DiscussionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.forum_discussion_item, parent, false);
        return new DiscussionViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull DiscussionViewHolder holder, int position) {
        ForumDiscussion discussion = discussionList.get(position);
        holder.discussionSubject.setText(discussion.getName());
        holder.discussionAuthor.setText(discussion.getUserFullName());
    }

    @Override
    public int getItemCount() {
        return discussionList.size();
    }

    public class DiscussionViewHolder extends RecyclerView.ViewHolder {
        public TextView discussionSubject, discussionAuthor;

        public DiscussionViewHolder(View view) {
            super(view);
            discussionSubject = view.findViewById(R.id.discussion_subject);
            discussionAuthor = view.findViewById(R.id.discussion_author);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onDiscussionClick(discussionList.get(position));
                }
            });
        }
    }
}
