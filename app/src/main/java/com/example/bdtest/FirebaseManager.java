package com.example.bdtest;
import android.util.Log;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.auth.AuthResult;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.OnCompleteListener;
import androidx.annotation.NonNull;
/**
 * Менеджер для работы с Firebase Authentication и Realtime Database.
 * Реализует паттерн Singleton для обеспечения единой точки доступа к Firebase сервисам.
 * Обрабатывает регистрацию, авторизацию пользователей и операции с базой данных.
 */
public class FirebaseManager {
    private static final String TAG = "FirebaseManager";
    private static FirebaseManager instance;
    private FirebaseAuth auth;
    private DatabaseReference databaseReference;
    private static final String DATABASE_URL = "https://bdtest-86414-default-rtdb.europe-west1.firebasedatabase.app/";
    /**
     * Приватный конструктор для реализации паттерна Singleton.
     * Инициализирует экземпляры Firebase Authentication и Realtime Database.
     * Обрабатывает возможные исключения при инициализации Firebase.
     */
    private FirebaseManager() {
        try {
            auth = FirebaseAuth.getInstance();
            // Инициализация Realtime Database с указанным URL
            if (DATABASE_URL != null && !DATABASE_URL.isEmpty() && !DATABASE_URL.equals("https://bdtest-86414-default-rtdb.europe-west1.firebasedatabase.app/")) {
                FirebaseDatabase database = FirebaseDatabase.getInstance(DATABASE_URL);
                databaseReference = database.getReference();
                Log.d(TAG, "Firebase Realtime Database инициализирован с URL: " + DATABASE_URL);
            } else {
                // Используем базу данных по умолчанию
                databaseReference = FirebaseDatabase.getInstance().getReference();
                Log.d(TAG, "Firebase Realtime Database инициализирован с URL по умолчанию");
            }
            Log.d(TAG, "FirebaseManager успешно инициализирован");
        } catch (Exception e) {
            Log.e(TAG, "Ошибка инициализации Firebase: " + e.getMessage());
        }
    }
    /**
     * Возвращает единственный экземпляр FirebaseManager.
     * Реализует ленивую инициализацию - экземпляр создается при первом вызове.
     *
     * @return экземпляр FirebaseManager
     */
    public static synchronized FirebaseManager getInstance() {
        if (instance == null) {
            instance = new FirebaseManager();
        }
        return instance;
    }

    /**
     * Возвращает экземпляр FirebaseAuth для работы с аутентификацией.
     *
     * @return экземпляр FirebaseAuth
     */
    public FirebaseAuth getAuth() {
        return auth;
    }

    /**
     * Возвращает ссылку на корневой узел Realtime Database.
     *
     * @return DatabaseReference для работы с базой данных
     */
    public DatabaseReference getDatabaseReference() {
        return databaseReference;
    }

    /**
     * Проверяет подключение к Firebase Realtime Database.
     * Выполняет тестовую запись в базу данных и возвращает результат через callback.
     *
     * @param callback интерфейс для обработки результата проверки подключения
     */
    public void checkFirebaseConnection(ConnectionCallback callback) {
        try {
            if (auth == null) {
                callback.onConnectionResult(false, "Firebase Auth не инициализирован");
                return;
            }
            if (databaseReference == null) {
                callback.onConnectionResult(false, "Firebase Database не инициализирован");
                return;
            }
            // Выполняем тестовую запись в базу данных
            databaseReference.child("connection_test").setValue(System.currentTimeMillis())
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            callback.onConnectionResult(true, "Firebase подключен успешно");
                        } else {
                            // Ошибка подключения к базе данных
                            callback.onConnectionResult(false, "Ошибка подключения: " + task.getException().getMessage());
                        }
                    });
        } catch (Exception e) {
            callback.onConnectionResult(false, "Исключение: " + e.getMessage());
        }
    }
    /**
     * Регистрирует нового пользователя с email и паролем.
     * Создает учетную запись в Firebase Authentication.
     *
     * @param email email пользователя для регистрации
     * @param password пароль пользователя (минимум 6 символов)
     * @param name имя пользователя для сохранения в базе данных
     * @param listener обработчик завершения операции регистрации
     */
    public void registerUser(String email, String password, String name, OnCompleteListener<AuthResult> listener) {
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(listener);
    }
    /**
     * Выполняет вход пользователя в систему с email и паролем.
     * Аутентифицирует пользователя в Firebase Authentication.
     *
     * @param email email пользователя для входа
     * @param password пароль пользователя
     * @param listener обработчик завершения операции входа
     */
    public void loginUser(String email, String password, OnCompleteListener<AuthResult> listener) {
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener(listener);
    }
    /**
     * Сохраняет данные пользователя в Realtime Database.
     * Создает запись в узле "users" с уникальным идентификатором пользователя.
     *
     * @param userId уникальный идентификатор пользователя из Firebase Authentication
     * @param name имя пользователя
     * @param email email пользователя
     */
    public void saveUserData(String userId, String name, String email) {
        try {
            User user = new User(name, email);
            databaseReference.child("users").child(userId).setValue(user)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Log.d(TAG, "Данные пользователя успешно сохранены в базу данных");
                        } else {
                            Log.e(TAG, "Ошибка сохранения данных пользователя: " + task.getException());
                        }
                    });
        } catch (Exception e) {
            Log.e(TAG, "Исключение при сохранении данных пользователя: " + e.getMessage());
        }
    }

    /**
     * Возвращает текущего авторизованного пользователя.
     * Если пользователь не авторизован, возвращает null.
     *
     * @return текущий пользователь Firebase или null
     */
    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    /**
     * Выполняет выход пользователя из системы.
     * Очищает данные аутентификации на устройстве.
     */
    public void logout() {
        auth.signOut();
        Log.d(TAG, "Пользователь вышел из системы");
    }

    /**
     * Интерфейс callback для обработки результатов проверки подключения к Firebase.
     */
    public interface ConnectionCallback {
        /**
         * Вызывается при завершении проверки подключения к Firebase.
         *
         * @param success true если подключение успешно, false в случае ошибки
         * @param message текстовое сообщение с результатом проверки
         */
        void onConnectionResult(boolean success, String message);
    }
}