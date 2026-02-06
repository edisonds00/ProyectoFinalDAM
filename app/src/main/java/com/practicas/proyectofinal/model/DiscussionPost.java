
package com.practicas.proyectofinal.model;

import com.google.gson.annotations.SerializedName;

public class DiscussionPost {

    @SerializedName("id")
    private int id;

    @SerializedName("userfullname")
    private String userfullname;

    @SerializedName("subject")
    private String subject;

    @SerializedName("message")
    private String message;

    public int getId() {
        return id;
    }

    public String getUserfullname() {
        return userfullname;
    }

    public String getSubject() {
        return subject;
    }

    public String getMessage() {
        return message;
    }
}
