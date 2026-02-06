package com.practicas.proyectofinal.model;

import com.google.gson.annotations.SerializedName;

public class ForumDiscussion {

    @SerializedName("discussion")
    private int discussion;

    @SerializedName("name")
    private String name; // The subject of the discussion

    @SerializedName("userfullname")
    private String userFullName;

    @SerializedName("message")
    private String message; // The initial post message


    public int getDiscussionId() {
        return discussion;
    }

    public String getName() {
        return name;
    }

    public String getUserFullName() {
        return userFullName;
    }

    public String getMessage() {
        return message;
    }
}
