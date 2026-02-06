package com.practicas.proyectofinal.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class CourseSection {

    @SerializedName("id")
    private int id;

    @SerializedName("name")
    private String name;

    @SerializedName("modules")
    private List<CourseModule> modules;

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<CourseModule> getModules() {
        return modules;
    }
}
