package com.example.lab6_20210779.ui;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab6_20210779.QrActivity;
import com.example.lab6_20210779.R;
import com.example.lab6_20210779.data.FirestoreRefs;
import com.example.lab6_20210779.model.Vehicle;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class VehiclesFragment extends Fragment {

    private RecyclerView recycler;
    private View emptyView;
    private final List<Vehicle> data = new ArrayList<>();
    private Adapter adapter;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle b) {
        View v = inf.inflate(R.layout.fragment_list, c, false);

        recycler = v.findViewById(R.id.recycler);
        emptyView = v.findViewById(R.id.emptyView);
        recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new Adapter();
        recycler.setAdapter(adapter);

        // 👇 ahora usamos ExtendedFloatingActionButton
        ExtendedFloatingActionButton fab = v.findViewById(R.id.fabAdd);
        fab.setOnClickListener(view -> showForm(null));

        return v;
    }

    @Override public void onStart() {
        super.onStart();
        FirestoreRefs.vehicles().orderBy("id").addSnapshotListener((snap, e) -> {
            data.clear();
            if (snap != null) {
                for (DocumentSnapshot d : snap.getDocuments()) {
                    Vehicle v = d.toObject(Vehicle.class);
                    if (v != null) data.add(v);
                }
            }
            adapter.notifyDataSetChanged();
            toggleEmpty();
        });
    }

    private void toggleEmpty() {
        boolean isEmpty = data.isEmpty();
        if (emptyView != null) emptyView.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recycler.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private class Adapter extends RecyclerView.Adapter<VH> {
        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
            return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_vehicle, p, false));
        }
        @Override public void onBindViewHolder(@NonNull VH h, int pos) {
            Vehicle v = data.get(pos);
            h.tvTitle.setText(v.id + " — " + v.placa);
            h.tvSubtitle.setText(v.marcaModelo + " · " + v.anio);
            h.btnEdit.setOnClickListener(b -> showForm(v));
            h.btnDelete.setOnClickListener(b -> FirestoreRefs.vehicles().document(v.id).delete());
            h.btnQR.setOnClickListener(b -> {
                Intent i = new Intent(getContext(), QrActivity.class);
                i.putExtra("placa", v.placa);
                i.putExtra("vehId", v.id);
                i.putExtra("fechaRtvMillis", v.fechaRtv != null ? v.fechaRtv.toDate().getTime() : 0L);
                startActivity(i);
            });
        }
        @Override public int getItemCount() { return data.size(); }
    }

    private static class VH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSubtitle; Button btnEdit, btnDelete, btnQR;
        VH(@NonNull View item) {
            super(item);
            tvTitle=item.findViewById(R.id.tvTitle); tvSubtitle=item.findViewById(R.id.tvSubtitle);
            btnEdit=item.findViewById(R.id.btnEdit); btnDelete=item.findViewById(R.id.btnDelete); btnQR=item.findViewById(R.id.btnQR);
        }
    }

    private void showForm(@Nullable Vehicle v0) {
        LinearLayout root = new LinearLayout(getContext());
        root.setOrientation(LinearLayout.VERTICAL); root.setPadding(32,32,32,12);

        EditText etId = new EditText(getContext()); etId.setHint("ID/Nickname");
        EditText etPlaca = new EditText(getContext()); etPlaca.setHint("Placa");
        EditText etMarca = new EditText(getContext()); etMarca.setHint("Marca/Modelo");
        EditText etAnio = new EditText(getContext()); etAnio.setHint("Año"); etAnio.setInputType(2);
        Button btnFecha = new Button(getContext()); btnFecha.setText("Fecha última RTV");

        root.addView(etId); root.addView(etPlaca); root.addView(etMarca); root.addView(etAnio); root.addView(btnFecha);

        final Timestamp[] fechaRtv = {null};
        btnFecha.setOnClickListener(b -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(getContext(), (view, y, m, d) -> {
                Calendar c2 = Calendar.getInstance(); c2.set(y, m, d, 0,0,0);
                fechaRtv[0] = new Timestamp(c2.getTime());
                btnFecha.setText("RTV: " + d + "/" + (m+1) + "/" + y);
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        if (v0 != null) {
            etId.setText(v0.id); etId.setEnabled(false);
            etPlaca.setText(v0.placa); etMarca.setText(v0.marcaModelo); etAnio.setText(String.valueOf(v0.anio));
            if (v0.fechaRtv != null) btnFecha.setText("RTV: " + v0.fechaRtv.toDate());
        }

        new android.app.AlertDialog.Builder(getContext())
                .setTitle(v0==null? "Nuevo vehículo":"Editar vehículo")
                .setView(root)
                .setPositiveButton("Guardar", (d, w) -> {
                    String id = etId.getText().toString().trim();
                    String placa = etPlaca.getText().toString().trim();
                    String mm = etMarca.getText().toString().trim();
                    int anio = Integer.parseInt(etAnio.getText().toString().trim());
                    Vehicle v = new Vehicle(id, placa, mm, anio, fechaRtv[0]);
                    FirestoreRefs.vehicles().document(id).set(v);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
