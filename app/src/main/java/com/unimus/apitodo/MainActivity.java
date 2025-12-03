package com.unimus.apitodo;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    EditText inputTodo;
    Button btnAdd;
    RecyclerView rvTodo;
    LinearLayout emptyState, statsBar;
    TodoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputTodo = findViewById(R.id.inputTodo);
        btnAdd = findViewById(R.id.btnAdd);
        rvTodo = findViewById(R.id.rvTodo);
        emptyState = findViewById(R.id.emptyState);
        statsBar = findViewById(R.id.statsBar);

        // Setup RecyclerView
        rvTodo.setLayoutManager(new LinearLayoutManager(this));
        rvTodo.setHasFixedSize(true);

        // Hilangkan edge effect yang default
        rvTodo.setOverScrollMode(View.OVER_SCROLL_NEVER);

        loadTodo();
        btnAdd.setOnClickListener(v -> addTodo());
    }

    private void addTodo() {
        String title = inputTodo.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, "Judul tugas tidak boleh kosong", Toast.LENGTH_SHORT).show();
            inputTodo.requestFocus();
            inputTodo.setError("Silakan isi judul tugas");
            return;
        }

        ApiClient.getService().addTodo(title).enqueue(new Callback<BasicResponse>() {
            @Override
            public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().status) {
                        Toast.makeText(MainActivity.this, "✓ Tugas ditambahkan", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MainActivity.this, response.body().message, Toast.LENGTH_SHORT).show();
                    }
                }
                inputTodo.setText("");
                inputTodo.setError(null);
                loadTodo();
            }

            @Override
            public void onFailure(Call<BasicResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "✗ Gagal menghubungi server", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadTodo() {
        ApiClient.getService().getTodo().enqueue(new Callback<TodoResponse>() {
            @Override
            public void onResponse(Call<TodoResponse> call, Response<TodoResponse> r) {
                if (r.isSuccessful() && r.body() != null) {
                    if (r.body().status){
                        adapter = new TodoAdapter(r.body().getData());
                        rvTodo.setAdapter(adapter);

                        // Tampilkan empty state jika tidak ada data
                        if (r.body().getData().isEmpty()) {
                            emptyState.setVisibility(View.VISIBLE);
                            rvTodo.setVisibility(View.GONE);
                            statsBar.setVisibility(View.GONE);
                        } else {
                            emptyState.setVisibility(View.GONE);
                            rvTodo.setVisibility(View.VISIBLE);
                            statsBar.setVisibility(View.VISIBLE);

                            // Update stats
                            updateStats(r.body().getData().size());
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<TodoResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Gagal memuat data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateStats(int totalTasks) {
        // Update text di statsBar jika diperlukan
        // Misalnya: totalTasksTextView.setText("Total: " + totalTasks);
    }
}