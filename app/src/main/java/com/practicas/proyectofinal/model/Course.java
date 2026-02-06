package com.practicas.proyectofinal.model;

import com.google.gson.annotations.SerializedName;

public class Course {

    @SerializedName("id")
    private int id;

    @SerializedName("fullname")
    private String fullName;

    @SerializedName("shortname")
    private String shortName;

    // The teacher's name is not directly available in the enrolled courses endpoint.
    // We will have to fetch it separately or find it in a different field.
    // For now, let's assume we can get it and add a placeholder.
    @SerializedName("displayname") // This is often the field for the teacher's name in contacts
    private String teacher;

    public int getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getShortName() {
        return shortName;
    }

    public String getTeacher() {
        return teacher;
    }

    // Setters might be useful for testing or manual creation
    public void setTeacher(String teacher) {
        this.teacher = teacher;
    }
}
