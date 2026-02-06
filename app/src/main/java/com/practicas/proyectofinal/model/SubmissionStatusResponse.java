package com.practicas.proyectofinal.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

// This class wraps the whole response from mod_assign_get_submission_status
public class SubmissionStatusResponse {

    @SerializedName("assignment")
    private TaskData assignment;

    @SerializedName("lastattempt")
    private LastAttempt lastAttempt;

    public TaskData getAssignmentData() {
        return assignment;
    }

    public LastAttempt getLastAttempt() {
        return lastAttempt;
    }

    // -- Helper classes for nested JSON structure --

    public static class LastAttempt {
        @SerializedName("submission")
        private Submission submission;

        public Submission getSubmission() {
            return submission;
        }
    }

    public static class Submission {
        @SerializedName("plugins")
        private List<Plugin> plugins;

        public String getOnlineText() {
            if (plugins != null) {
                for (Plugin plugin : plugins) {
                    if ("onlinetext".equals(plugin.getType()) && plugin.getEditorFields() != null) {
                        for (EditorField field : plugin.getEditorFields()) {
                            if ("text".equals(field.getName())) {
                                return field.getText();
                            }
                        }
                    }
                }
            }
            return null;
        }
    }

    public static class Plugin {
        @SerializedName("type")
        private String type;

        @SerializedName("editorfields")
        private List<EditorField> editorFields;

        public String getType() { return type; }
        public List<EditorField> getEditorFields() { return editorFields; }
    }

    public static class EditorField {
        @SerializedName("name")
        private String name;

        @SerializedName("text")
        private String text;

        public String getName() { return name; }
        public String getText() { return text; }
    }
}
