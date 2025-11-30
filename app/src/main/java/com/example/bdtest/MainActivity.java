package com.example.bdtest;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import androidx.annotation.NonNull;
public class MainActivity extends AppCompatActivity {
    private TextView textViewUserName, textViewUserEmail, textViewRegistrationDate, textViewUserId, textViewFirebaseStatus;
    private Button buttonLogout, buttonCheckConnectionMain;
    private FirebaseManager firebaseManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        firebaseManager = FirebaseManager.getInstance();
        checkUserAuthentication();
        initViews();
        setupClickListeners();
        loadUserData();
        checkFirebaseConnection();
    }
    private void checkUserAuthentication() {
        if (firebaseManager.getCurrentUser() == null) {
            Toast.makeText(this, "Пожалуйста, войдите в систему", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }
    }
    private void initViews() {
        textViewUserName = findViewById(R.id.textViewUserName);
        textViewUserEmail = findViewById(R.id.textViewUserEmail);
        textViewRegistrationDate = findViewById(R.id.textViewRegistrationDate);
        textViewUserId = findViewById(R.id.textViewUserId);
        textViewFirebaseStatus = findViewById(R.id.textViewFirebaseStatus);
        buttonLogout = findViewById(R.id.buttonLogout);
        buttonCheckConnectionMain = findViewById(R.id.buttonCheckConnectionMain);
    }
    private void setupClickListeners() {
        buttonLogout.setOnClickListener(v -> logoutUser());
        buttonCheckConnectionMain.setOnClickListener(v -> checkFirebaseConnection());
    }
    private void loadUserData() {
        FirebaseUser currentUser = firebaseManager.getCurrentUser();
        if (currentUser != null) {
            textViewUserEmail.setText(currentUser.getEmail());
            textViewUserId.setText(currentUser.getUid());
            // Загрузка данных из Realtime Database
            firebaseManager.getDatabaseReference().child("users").child(currentUser.getUid())
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                            if (dataSnapshot.exists()) {
                                User user = dataSnapshot.getValue(User.class);
                                if (user != null) {
                                    textViewUserName.setText(user.getName());
                                    textViewRegistrationDate.setText(user.getRegistrationDate());
                                }
                            }
                        }
                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {
                            textViewUserName.setText("Ошибка загрузки");
                        }
                    });
        }
    }
    private void checkFirebaseConnection() {
        textViewFirebaseStatus.setText("Проверка подключения...");
        firebaseManager.checkFirebaseConnection(new FirebaseManager.ConnectionCallback() {
            @Override
            public void onConnectionResult(boolean success, String message) {
                runOnUiThread(() -> {
                    textViewFirebaseStatus.setText(message);
                });
            }
        });
    }
    private void logoutUser() {
        firebaseManager.logout();
        Toast.makeText(this, "Вы вышли из системы", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}