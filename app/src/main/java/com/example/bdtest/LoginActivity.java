package com.example.bdtest;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.firebase.auth.AuthResult;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import androidx.annotation.NonNull;

/**
 * Активность для входа пользователя в систему.
 * Предоставляет интерфейс аутентификации и проверяет подключение к Firebase.
 * Автоматически перенаправляет авторизованных пользователей на главный экран.
 */
public class LoginActivity extends AppCompatActivity {

    private EditText editTextEmail, editTextPassword;
    private Button buttonLogin, buttonCheckConnection;
    private TextView textViewRegister, textViewStatus;
    private FirebaseManager firebaseManager;

    /**
     * Вызывается при создании активности.
     * Инициализирует Firebase Manager, проверяет авторизацию пользователя
     * и настраивает пользовательский интерфейс.
     *
     * @param savedInstanceState сохраненное состояние активности
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Инициализация Firebase Manager
        firebaseManager = FirebaseManager.getInstance();

        // Проверяем авторизацию пользователя
        // Если пользователь уже авторизован, перенаправляем на главный экран
        if (firebaseManager.getCurrentUser() != null) {
            Toast.makeText(this, "Авторизованный пользователь обнаружен", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MainActivity.class));
            finish(); // Завершаем текущую активность чтобы пользователь не мог вернуться назад
            return;
        }

        initViews();
        setupClickListeners();
        checkFirebaseConnection();
    }

    /**
     * Инициализирует все элементы пользовательского интерфейса.
     * Находит View элементы по их идентификаторам в макете.
     */
    private void initViews() {
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonCheckConnection = findViewById(R.id.buttonCheckConnection);
        textViewRegister = findViewById(R.id.textViewRegister);
        textViewStatus = findViewById(R.id.textViewStatus);
    }

    /**
     * Настраивает обработчики нажатий для различных элементов интерфейса.
     * Подключает обработчики для кнопок входа, проверки подключения и перехода к регистрации.
     */
    private void setupClickListeners() {
        // Обработчик кнопки входа в систему
        buttonLogin.setOnClickListener(v -> loginUser());

        // Обработчик кнопки проверки подключения к базе данных
        buttonCheckConnection.setOnClickListener(v -> checkFirebaseConnection());

        // Обработчик перехода к экрану регистрации
        textViewRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    /**
     * Проверяет подключение к Firebase Realtime Database.
     * Обновляет текстовое поле статуса в зависимости от результата проверки.
     * Изменяет цвет текста статуса: зеленый для успеха, красный для ошибки.
     */
    private void checkFirebaseConnection() {
        textViewStatus.setText("Проверка подключения к Firebase...");
        firebaseManager.checkFirebaseConnection(new FirebaseManager.ConnectionCallback() {
            @Override
            public void onConnectionResult(boolean success, String message) {
                runOnUiThread(() -> {
                    textViewStatus.setText(message);
                    // Устанавливаем цвет текста в зависимости от результата проверки
                    textViewStatus.setTextColor(success ?
                            ContextCompat.getColor(LoginActivity.this, android.R.color.holo_green_dark) :
                            ContextCompat.getColor(LoginActivity.this, android.R.color.holo_red_dark));
                });
            }
        });
    }

    /**
     * Выполняет вход пользователя в систему с введенными email и паролем.
     * Проверяет валидность введенных данных и обрабатывает результат аутентификации.
     * При успешном входе перенаправляет пользователя на главный экран.
     */
    private void loginUser() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        // Проверка на заполнение обязательных полей
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Пожалуйста, заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        // Проверка минимальной длины пароля
        if (password.length() < 6) {
            Toast.makeText(this, "Пароль должен содержать минимум 6 символов", Toast.LENGTH_SHORT).show();
            return;
        }

        // Блокируем кнопку во время выполнения запроса аутентификации
        buttonLogin.setEnabled(false);
        buttonLogin.setText("Выполняется вход...");

        // Выполняем аутентификацию пользователя
        firebaseManager.loginUser(email, password, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                // Восстанавливаем состояние кнопки после завершения операции
                buttonLogin.setEnabled(true);
                buttonLogin.setText("Войти");
                if (task.isSuccessful()) {
                    Toast.makeText(LoginActivity.this, "Успешный вход в систему!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    finish(); // Завершаем текущую активность
                } else {
                    String error = task.getException() != null ?
                            task.getException().getMessage() : "Неизвестная ошибка аутентификации";
                    Toast.makeText(LoginActivity.this, "Ошибка входа: " + error, Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}