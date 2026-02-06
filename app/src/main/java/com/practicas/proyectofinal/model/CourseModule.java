package com.practicas.proyectofinal.model;

import com.google.gson.annotations.SerializedName;

public class CourseModule {

    @SerializedName("id")
    private int id;

    @SerializedName("name")
    private String name;

    // modname can be 'forum', 'assign', 'resource', etc.
    @SerializedName("modname")
    private String modName;

    @SerializedName("modicon")
    private String modIconUrl;

    @SerializedName("instance")
    private int instance;

    public int getInstance() {
        return instance;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getModName() {
        return modName;
    }

    public String getModIconUrl() {
        return modIconUrl;
    }
}
