package com.practicas.proyectofinal;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.SignInButton;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.gson.Gson;
import com.practicas.proyectofinal.api.ApiClient;
import com.practicas.proyectofinal.api.MoodleApiService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "DEBUG_MAIN_ACTIVITY"; // Changed tag for easy filtering
    //private static final String MOODLE_WS_TOKEN = "";  //<---token estudiante
    private static final String MOODLE_WS_TOKEN = "";   //<--token admin

    private GoogleSignInClient mGoogleSignInClient;
    private SignInButton signInButton;

    private final ActivityResultLauncher<Intent> signInLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    Intent data = result.getData();
                    Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
                    handleSignInResult(task);
                } else {
                    Log.w(TAG, "Sign-in flow cancelled or failed. Result code: " + result.getResultCode());
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Log.d(TAG, "onCreate: Activity created.");

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        signInButton = findViewById(R.id.sign_in_button);
        signInButton.setOnClickListener(v -> {
            Log.d(TAG, "Sign-in button clicked.");
            signIn();
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Se deshabilita el inicio de sesión automático para que el usuario deba iniciar sesión cada vez.
    }

    private void signIn() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        signInLauncher.launch(signInIntent);
    }

    private void handleSignInResult(Task<GoogleSignInAccount> completedTask) {
        try {
            GoogleSignInAccount account = completedTask.getResult(ApiException.class);
            Log.d(TAG, "handleSignInResult: Google sign-in SUCCESS. Email: " + account.getEmail());
            validateEmailWithMoodle(account);
        } catch (ApiException e) {
            Log.e(TAG, "handleSignInResult: Google sign-in FAILED. Code: " + e.getStatusCode(), e);
            updateUI(null, -1);
        }
    }

    private void validateEmailWithMoodle(GoogleSignInAccount account) {
        if (account == null || account.getEmail() == null) {
            Log.e(TAG, "validateEmailWithMoodle: Google account or email is null. Cannot proceed.");
            return;
        }

        Log.d(TAG, "validateEmailWithMoodle: Attempting to validate email with Moodle: " + account.getEmail());
        Log.d(TAG, "Moodle API URL: " + ApiClient.getClient().baseUrl());
        Log.d(TAG, "Moodle WS Function: core_user_get_users_by_field");

        MoodleApiService moodleApiService = ApiClient.getClient().create(MoodleApiService.class);
        Call<Object> call = moodleApiService.getUsersByField(
                MOODLE_WS_TOKEN,
                "core_user_get_users_by_field",
                "json",
                "email",
                account.getEmail()
        );

        call.enqueue(new Callback<Object>() {
            @Override
            public void onResponse(Call<Object> call, Response<Object> response) {
                Log.d(TAG, "Moodle API onResponse. HTTP Code: " + response.code());
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "Moodle RAW successful response: " + new Gson().toJson(response.body()));

                    ArrayList<?> users = (ArrayList<?>) response.body();
                    if (!users.isEmpty()) {
                        Map<String, Object> user = (Map<String, Object>) users.get(0);
                        double id = (Double) user.get("id");
                        int userId = (int) id;

                        Log.d(TAG, "SUCCESS: Moodle user found! Email: " + account.getEmail() + ", Moodle ID: " + userId);
                        updateUI(account, userId);
                    } else {
                        Log.w(TAG, "FAILURE: Moodle user NOT found. The API returned an empty list for email: " + account.getEmail());
                        Toast.makeText(MainActivity.this, "El correo no está registrado en Moodle", Toast.LENGTH_LONG).show();
                        mGoogleSignInClient.signOut();
                        updateUI(null, -1);
                    }
                } else {
                    String errorBodyString = "";
                    try {
                        if(response.errorBody() != null) errorBodyString = response.errorBody().string();
                    } catch (IOException e) { e.printStackTrace(); }
                    Log.e(TAG, "FAILURE: Moodle API response was not successful. Code: " + response.code() + " | Message: " + response.message() + " | Error Body: " + errorBodyString);
                    Toast.makeText(MainActivity.this, "Error de la API de Moodle: " + response.code(), Toast.LENGTH_LONG).show();
                    mGoogleSignInClient.signOut();
                    updateUI(null, -1);
                }
            }

            @Override
            public void onFailure(Call<Object> call, Throwable t) {
                Log.e(TAG, "FAILURE: Moodle API call failed. A network error likely occurred.", t);
                Toast.makeText(MainActivity.this, "Fallo de red. ¿IP correcta? ¿Estás en la misma red?", Toast.LENGTH_LONG).show();
                mGoogleSignInClient.signOut();
                updateUI(null, -1);
            }
        });
    }

    private void updateUI(GoogleSignInAccount account, int moodleUserId) {
        if (account != null && moodleUserId != -1) {
            Log.d(TAG, "updateUI: Validation complete. Starting CourseListActivity...");
            Intent intent = new Intent(MainActivity.this, CourseListActivity.class);
            intent.putExtra("MOODLE_USER_ID", moodleUserId);
            intent.putExtra("MOODLE_WS_TOKEN", MOODLE_WS_TOKEN);
            startActivity(intent);
            // Cerramos la sesión de Google para que no se reanude automáticamente la próxima vez.
            mGoogleSignInClient.signOut();
            finish();
        } else {
            Log.d(TAG, "updateUI: Authentication failed or cancelled. Showing sign-in button.");
            signInButton.setVisibility(View.VISIBLE);
        }
    }
}
