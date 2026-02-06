package com.practicas.proyectofinal.api;

import com.practicas.proyectofinal.model.CourseSection;
import com.practicas.proyectofinal.model.DiscussionPostsResponse;
import com.practicas.proyectofinal.model.EnrolledCoursesResponse;
import com.practicas.proyectofinal.model.ForumDiscussionsResponse;
import com.practicas.proyectofinal.model.SubmissionStatusResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface MoodleApiService {

    @GET("webservice/rest/server.php")
    Call<Object> getUsersByField(
            @Query("wstoken") String token,
            @Query("wsfunction") String function,
            @Query("moodlewsrestformat") String format,
            @Query("field") String field,
            @Query("values[0]") String value
    );

    @GET("webservice/rest/server.php")
    Call<EnrolledCoursesResponse> getEnrolledCourses(
            @Query("wstoken") String token,
            @Query("wsfunction") String function,
            @Query("moodlewsrestformat") String format,
            @Query("classification") String classification
    );

    @GET("webservice/rest/server.php")
    Call<List<CourseSection>> getCourseContents(
            @Query("wstoken") String token,
            @Query("wsfunction") String function,
            @Query("moodlewsrestformat") String format,
            @Query("courseid") int courseId
    );

    //@FormUrlEncoded
    //@POST("webservice/rest/server.php")
    @GET("webservice/rest/server.php")
    Call<SubmissionStatusResponse> getSubmissionStatus(
        @Query("wstoken") String token,
        @Query("wsfunction") String function,
        @Query("moodlewsrestformat") String format,
        @Query("assignmentid") int assignmentId
    );

    @FormUrlEncoded
    @POST("webservice/rest/server.php")
    Call<Object> saveSubmission(
        @Query("wstoken") String token,
        @Query("wsfunction") String function,
        @Query("moodlewsrestformat") String format,
        @Field("assignmentid") int assignmentId,
        @Field("plugindata[onlinetext_editor][text]") String onlineText,
        @Field("plugindata[onlinetext_editor][format]") int formatType
    );

    @GET("webservice/rest/server.php")
    Call<ForumDiscussionsResponse> getForumDiscussions(
        @Query("wstoken") String token,
        @Query("wsfunction") String function,
        @Query("moodlewsrestformat") String format,
        @Query("forumid") int forumId
    );

    @GET("webservice/rest/server.php")
    Call<DiscussionPostsResponse> getDiscussionPosts(
        @Query("wstoken") String token,
        @Query("wsfunction") String function,
        @Query("moodlewsrestformat") String format,
        @Query("discussionid") int discussionId
    );

    @FormUrlEncoded
    @POST("webservice/rest/server.php")
    Call<Object> addDiscussionPost(
        @Query("wstoken") String token,
        @Query("wsfunction") String function,
        @Query("moodlewsrestformat") String format,
        @Field("postid") int postId, // ID of the post to reply to
        @Field("subject") String subject,
        @Field("message") String message
    );
}
