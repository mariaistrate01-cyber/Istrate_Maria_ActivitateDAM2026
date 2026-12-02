package com.example.laborator10;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddStudentActivity extends AppCompatActivity {

    private EditText etNume, etGrupa, etMedie;
    private Button btnSalveaza;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        etNume = findViewById(R.id.etNume);
        etGrupa = findViewById(R.id.etGrupa);
        etMedie = findViewById(R.id.etMedie);
        btnSalveaza = findViewById(R.id.btnSalveaza);

        btnSalveaza.setOnClickListener(v -> {
            String nume = etNume.getText().toString().trim();
            String grupa = etGrupa.getText().toString().trim();
            double medie = Double.parseDouble(etMedie.getText().toString().trim());

            Student studentNou = new Student(nume, grupa, medie);

            executor.execute(() -> {
                StudentDatabase db = StudentDatabase.getInstance(getApplicationContext());
                long idGenerat = db.studentDAO().insert(studentNou);

                handler.post(() -> {
                    Toast.makeText(AddStudentActivity.this,
                            "Student salvat cu ID: " + idGenerat, Toast.LENGTH_SHORT).show();
                    finish();
                });
            });
        });
    }
}