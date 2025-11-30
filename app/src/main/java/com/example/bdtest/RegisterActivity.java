package com.example.bdtest;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.AuthResult;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseUser;
import androidx.annotation.NonNull;
/**
 * Активность для регистрации нового пользователя.
 * Создает учетную запись в Firebase Authentication и сохраняет данные пользователя в Realtime Database.
 * После успешной регистрации автоматически выполняет вход пользователя в систему.
 */
public class RegisterActivity extends AppCompatActivity {
    private EditText editTextName, editTextEmail, editTextPassword;
    private Button buttonRegister;
    private FirebaseManager firebaseManager;
    /**
     * Вызывается при создании активности регистрации.
     * Инициализирует Firebase Manager и настраивает пользовательский интерфейс.
     *
     * @param savedInstanceState сохраненное состояние активности
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        firebaseManager = FirebaseManager.getInstance();
        initViews();
        setupClickListeners();
    }
    /**
     * Инициализирует элементы пользовательского интерфейса.
     * Находит все необходимые View элементы по их идентификаторам.
     */
    private void initViews() {
        editTextName = findViewById(R.id.editTextName);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonRegister = findViewById(R.id.buttonRegister);
    }

    /**
     * Настраивает обработчики нажатий для элементов интерфейса.
     * Подключает обработчик для кнопки регистрации пользователя.
     */
    private void setupClickListeners() {
        buttonRegister.setOnClickListener(v -> registerUser());
    }

    /**
     * Выполняет регистрацию нового пользователя.
     * Проверяет валидность введенных данных, создает учетную запись в Firebase Authentication
     * и сохраняет данные пользователя в Realtime Database.
     * После успешной регистрации автоматически выполняет вход пользователя в систему.
     */
    private void registerUser() {
        String name = editTextName.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        // Проверка на заполнение всех обязательных полей
        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Пожалуйста, заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        // Проверка на минимальную длину пароля (Firebase требует минимум 6 символов)
        if (password.length() < 6) {
            Toast.makeText(this, "Пароль должен содержать минимум 6 символов", Toast.LENGTH_SHORT).show();
            return;
        }

        // Блокируем кнопку регистрации во время выполнения операции
        buttonRegister.setEnabled(false);
        buttonRegister.setText("Регистрация...");

        // Выполняем регистрацию пользователя в Firebase Authentication
        firebaseManager.registerUser(email, password, name, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        // Восстанавливаем состояние кнопки после завершения операции
                        buttonRegister.setEnabled(true);
                        buttonRegister.setText("Зарегистрироваться");
                        if (task.isSuccessful()) {
                            FirebaseUser user = firebaseManager.getCurrentUser();
                            if (user != null) {
                                // Сохраняем данные пользователя в Realtime Database
                                firebaseManager.saveUserData(user.getUid(), name, email);
                                Toast.makeText(RegisterActivity.this, "Регистрация успешно завершена!", Toast.LENGTH_SHORT).show();
                                // После успешной регистрации происходит:
                                // 1. Пользователь автоматически входит в систему
                                // 2. Данные сохраняются в Firebase Database
                                // 3. Активность регистрации закрывается (finish())
                                // 4. Пользователь возвращается в LoginActivity уже авторизованным
                                // 5. LoginActivity автоматически перенаправляет в MainActivity
                                finish();
                            }
                        } else {
                            String error = task.getException() != null ? task.getException().getMessage() : "Неизвестная ошибка регистрации";
                            Toast.makeText(RegisterActivity.this, "Ошибка регистрации: " + error, Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }
}