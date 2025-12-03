package com.unimus.apitodo;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.ViewHolder> {

    List<Todo> list;
    Context context;

    public TodoAdapter(List<Todo> list) {
        this.list = list;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        context = parent.getContext();
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_todo, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        holder.title.setText(list.get(position).getTitle());

        // KLIK UNTUK EDIT (TETAP SAMA)
        holder.itemView.setOnClickListener(v -> {
            AlertDialog.Builder dialog = new AlertDialog.Builder(v.getContext());
            dialog.setTitle("Edit Tugas");

            final EditText input = new EditText(v.getContext());
            input.setText(list.get(position).getTitle());
            dialog.setView(input);

            dialog.setPositiveButton("Update", (d, w) -> {
                String newTitle = input.getText().toString().trim();

                if (newTitle.isEmpty()) {
                    input.setError("Judul tidak boleh kosong");
                    input.requestFocus();
                    return;
                }

                ApiClient.getService().updateTodo(list.get(position).getId(), newTitle)
                        .enqueue(new Callback<BasicResponse>() {
                            @Override
                            public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                                if (response.isSuccessful() && response.body() != null) {
                                    if (response.body().status) {
                                        list.get(position).setTitle(newTitle);
                                        notifyItemChanged(position);
                                        Toast.makeText(context, "Tugas diperbarui", Toast.LENGTH_SHORT).show();
                                    } else {
                                        Toast.makeText(context, response.body().message, Toast.LENGTH_SHORT).show();
                                    }
                                }
                            }

                            @Override
                            public void onFailure(Call<BasicResponse> call, Throwable t) {
                                Toast.makeText(context, "Gagal memperbarui", Toast.LENGTH_SHORT).show();
                            }
                        });
            });

            dialog.setNegativeButton("Batal", null);
            dialog.show();
        });

        // KLIK DELETE DENGAN KONFIRMASI (PERUBAHAN INI)
        holder.btnDelete.setOnClickListener(v -> {
            // TAMPILKAN DIALOG KONFIRMASI SEBELUM HAPUS
            showDeleteConfirmationDialog(position);
        });
    }

    // METHOD BARU: DIALOG KONFIRMASI HAPUS
    private void showDeleteConfirmationDialog(int position) {
        AlertDialog.Builder dialog = new AlertDialog.Builder(context);
        dialog.setTitle("Konfirmasi Hapus");
        dialog.setMessage("Apakah Anda yakin ingin menghapus tugas ini?\n\n\"" +
                list.get(position).getTitle() + "\"");

        dialog.setPositiveButton("Ya, Hapus", (d, w) -> {
            // JIKA USER KLIK YA, LANJUTKAN PROSES HAPUS
            deleteTodoItem(position);
        });

        dialog.setNegativeButton("Batal", (d, w) -> {
            // JIKA USER KLIK BATAL, TUTUP DIALOG
            d.dismiss();
        });

        // OPSIONAL: Tambahkan button netral jika perlu
        // dialog.setNeutralButton("Nanti", null);

        // Buat dan tampilkan dialog
        AlertDialog alertDialog = dialog.create();
        alertDialog.show();

        // OPSIONAL: Ubah warna button untuk emphasis
        // alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Color.RED);
    }

    // METHOD BARU: PROSES HAPUS SETELAH KONFIRMASI
    private void deleteTodoItem(int position) {
        int todoId = list.get(position).getId();
        String todoTitle = list.get(position).getTitle();

        ApiClient.getService().deleteTodo(todoId)
                .enqueue(new Callback<BasicResponse>() {
                    @Override
                    public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            if (response.body().status) {
                                // Hapus dari list lokal
                                list.remove(position);

                                // Update RecyclerView
                                notifyItemRemoved(position);
                                notifyItemRangeChanged(position, list.size());

                                // Tampilkan pesan sukses
                                Toast.makeText(context,
                                        "Tugas \"" + todoTitle + "\" berhasil dihapus",
                                        Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(context,
                                        "Gagal menghapus: " + response.body().message,
                                        Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(context, "Terjadi kesalahan", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<BasicResponse> call, Throwable t) {
                        Toast.makeText(context,
                                "Gagal menghubungi server: " + t.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        ImageView btnDelete;

        public ViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txtTitle);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}