package com.practicas.proyectofinal.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

// This class wraps the response from mod_forum_get_forum_discussion_posts
public class DiscussionPostsResponse {

    @SerializedName("posts")
    private List<DiscussionPost> posts;

    public List<DiscussionPost> getPosts() {
        return posts;
    }
}
