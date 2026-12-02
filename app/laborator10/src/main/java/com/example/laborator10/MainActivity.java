package com.example.laborator10;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private ListView listView;
    private Button btnAdauga, btnFiltreaza;

    private ArrayAdapter<Student> adapter;
    private List<Student> listaStudenti = new ArrayList<>();

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listView = findViewById(R.id.listView);
        btnAdauga = findViewById(R.id.btnAdauga);
        btnFiltreaza = findViewById(R.id.btnFiltreaza);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaStudenti);
        listView.setAdapter(adapter);

        btnAdauga.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddStudentActivity.class);
            startActivity(intent);
        });

        btnFiltreaza.setOnClickListener(v -> testSelectieDupaCriteriu());

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Student studentSelectat = listaStudenti.get(position);

            double medieNoua = Math.min(10.0, studentSelectat.getMedie() + 0.50);
            studentSelectat.setMedie(medieNoua);

            executor.execute(() -> {
                StudentDatabase db = StudentDatabase.getInstance(getApplicationContext());
                int randuriModificate = db.studentDAO().update(studentSelectat);

                handler.post(() -> {
                    if (randuriModificate > 0) {
                        Toast.makeText(MainActivity.this,
                                "Medie actualizată la " + medieNoua + " pentru " + studentSelectat.getNume(),
                                Toast.LENGTH_SHORT).show();
                        adapter.notifyDataSetChanged();
                    }
                });
            });
        });

        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            Student studentDeSters = listaStudenti.get(position);

            executor.execute(() -> {
                StudentDatabase db = StudentDatabase.getInstance(getApplicationContext());
                int randuriSterse = db.studentDAO().delete(studentDeSters);

                handler.post(() -> {
                    if (randuriSterse > 0) {
                        Toast.makeText(MainActivity.this,
                                "Studentul " + studentDeSters.getNume() + " a fost șters!",
                                Toast.LENGTH_SHORT).show();
                        listaStudenti.remove(position);
                        adapter.notifyDataSetChanged();
                    }
                });
            });
            return true;
        });

        incarcaStudentiDinDatabase();
    }

    @Override
    protected void onResume() {
        super.onResume();
        incarcaStudentiDinDatabase();
    }

    private void incarcaStudentiDinDatabase() {
        executor.execute(() -> {
            StudentDatabase db = StudentDatabase.getInstance(getApplicationContext());
            List<Student> dateDb = db.studentDAO().getAll();

            handler.post(() -> {
                listaStudenti.clear();
                listaStudenti.addAll(dateDb);
                adapter.notifyDataSetChanged();
            });
        });
    }

    private void testSelectieDupaCriteriu() {
        executor.execute(() -> {
            StudentDatabase db = StudentDatabase.getInstance(getApplicationContext());
            List<Student> studentiFiltrati = db.studentDAO().getStudentiCuMedieMare(8.50);

            handler.post(() -> {
                Toast.makeText(MainActivity.this,
                        "S-au găsit " + studentiFiltrati.size() + " studenți cu medie >= 8.50",
                        Toast.LENGTH_LONG).show();
            });
        });
    }
}