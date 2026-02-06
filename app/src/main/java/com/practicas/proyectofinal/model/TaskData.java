package com.practicas.proyectofinal.model;

import com.google.gson.annotations.SerializedName;

public class TaskData {

    // This class is a simplification to hold the assignment description.
    // The actual Moodle API response is much more complex.

    @SerializedName("intro")
    private String description;

    public String getDescription() {
        return description;
    }
}
