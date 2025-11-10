package com.example.lab6_20210779.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab6_20210779.R;
import com.example.lab6_20210779.data.FirestoreRefs;
import com.example.lab6_20210779.model.FuelRecord;
import com.example.lab6_20210779.model.Vehicle;
import com.example.lab6_20210779.util.Ids;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Query;

import java.util.*;

public class RecordsFragment extends Fragment {

    private RecyclerView recycler;
    private View emptyView;
    private final List<FuelRecord> data = new ArrayList<>();
    private Adapter adapter;

    private List<Vehicle> vehicles = new ArrayList<>();
    private String filterVehicleId = null;
    private Timestamp fromDate = null, toDate = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle b) {
        View v = inf.inflate(R.layout.fragment_list, c, false);

        recycler = v.findViewById(R.id.recycler);
        emptyView = v.findViewById(R.id.emptyView);
        recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new Adapter();
        recycler.setAdapter(adapter);

        // 👇 ExtendedFloatingActionButton
        ExtendedFloatingActionButton fab = v.findViewById(R.id.fabAdd);
        fab.setOnClickListener(view -> showForm(null));
        fab.setOnLongClickListener(view -> { showFilterDialog(); return true; });

        // Cargar vehículos
        FirestoreRefs.vehicles().orderBy("id").addSnapshotListener((snap, e) -> {
            vehicles.clear();
            if (snap != null) {
                for (DocumentSnapshot d : snap.getDocuments()) {
                    Vehicle vv = d.toObject(Vehicle.class);
                    if (vv != null) vehicles.add(vv);
                }
            }
        });

        return v;
    }

    @Override
    public void onStart() {
        super.onStart();
        reload();
    }

    private void toggleEmpty() {
        boolean isEmpty = data.isEmpty();
        if (emptyView != null) emptyView.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recycler.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private void reload() {
        Query q = FirestoreRefs.records().orderBy("fecha", Query.Direction.DESCENDING);
        if (filterVehicleId != null) q = q.whereEqualTo("vehicleId", filterVehicleId);
        if (fromDate != null) q = q.whereGreaterThanOrEqualTo("fecha", fromDate);
        if (toDate != null) q = q.whereLessThanOrEqualTo("fecha", toDate);

        q.addSnapshotListener((snap, e) -> {
            data.clear();
            if (snap != null) {
                for (DocumentSnapshot d : snap.getDocuments()) {
                    FuelRecord r = d.toObject(FuelRecord.class);
                    if (r != null) data.add(r);
                }
            }
            adapter.notifyDataSetChanged();
            toggleEmpty();
        });
    }

    private class Adapter extends RecyclerView.Adapter<VH> {
        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
            return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_record, p, false));
        }
        @Override public void onBindViewHolder(@NonNull VH h, int pos) {
            FuelRecord r = data.get(pos);
            h.tvTitle.setText(r.id5 + " – " + r.vehicleId + " – " + (r.fecha != null ? r.fecha.toDate() : ""));
            h.tvSubtitle.setText(String.format(Locale.US,
                    "%.2f L  |  %d km  |  S/%.2f  |  %s", r.litros, r.kmActual, r.precioTotal, r.tipo));
            h.btnEdit.setOnClickListener(b -> showForm(r));
            h.btnDelete.setOnClickListener(b -> FirestoreRefs.records().document(r.id5).delete());
        }
        @Override public int getItemCount() { return data.size(); }
    }

    private static class VH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSubtitle;
        Button btnEdit, btnDelete;
        VH(@NonNull View item) {
            super(item);
            tvTitle = item.findViewById(R.id.tvTitle);
            tvSubtitle = item.findViewById(R.id.tvSubtitle);
            btnEdit = item.findViewById(R.id.btnEdit);
            btnDelete = item.findViewById(R.id.btnDelete);
        }
    }

    private void showForm(@Nullable FuelRecord r0) {
        LinearLayout root = new LinearLayout(getContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32,32,32,12);

        TextView tvVeh = new TextView(getContext()); tvVeh.setText("Vehículo:");
        Spinner spVeh = new Spinner(getContext());
        List<String> vehIds = new ArrayList<>();
        for (Vehicle v: vehicles) vehIds.add(v.id);
        ArrayAdapter<String> aa = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_dropdown_item, vehIds);
        spVeh.setAdapter(aa);

        Button btnFecha = new Button(getContext()); btnFecha.setText("Fecha");
        EditText etLitros = new EditText(getContext()); etLitros.setHint("Litros"); etLitros.setInputType(8194);
        EditText etKm    = new EditText(getContext()); etKm.setHint("Kilometraje actual"); etKm.setInputType(2);
        EditText etPrecio= new EditText(getContext()); etPrecio.setHint("Precio total (S/)"); etPrecio.setInputType(8194);

        // 👉 Tipo: Spinner (ya no texto libre)
        TextView tvTipo = new TextView(getContext()); tvTipo.setText("Tipo de combustible:");
        Spinner spTipo = new Spinner(getContext());
        final String[] tipos = new String[]{"Gasolina","GLP","GNV","Diésel"};
        spTipo.setAdapter(new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_dropdown_item, tipos));

        root.addView(tvVeh); root.addView(spVeh);
        root.addView(btnFecha); root.addView(etLitros); root.addView(etKm); root.addView(etPrecio);
        root.addView(tvTipo); root.addView(spTipo);

        final Timestamp[] fechaSel = {null};
        btnFecha.setOnClickListener(b -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(getContext(), (view, y, m, d) -> {
                Calendar c2 = Calendar.getInstance(); c2.set(y, m, d, 0,0,0);
                fechaSel[0] = new Timestamp(c2.getTime());
                btnFecha.setText("Fecha: " + d + "/" + (m+1) + "/" + y);
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        if (r0 != null) {
            int idx = vehIds.indexOf(r0.vehicleId); if (idx>=0) spVeh.setSelection(idx);
            if (r0.fecha != null) btnFecha.setText("Fecha: " + r0.fecha.toDate());
            etLitros.setText(String.valueOf(r0.litros));
            etKm.setText(String.valueOf(r0.kmActual));
            etPrecio.setText(String.valueOf(r0.precioTotal));
            // preseleccionar tipo si coincide
            if (r0.tipo != null) {
                for (int i=0;i<tipos.length;i++) {
                    if (r0.tipo.equalsIgnoreCase(tipos[i])) { spTipo.setSelection(i); break; }
                }
            }
        }

        new android.app.AlertDialog.Builder(getContext())
                .setTitle(r0==null? "Nuevo registro":"Editar registro")
                .setView(root)
                .setPositiveButton("Guardar", (d, w) -> {
                    String vehId = (spVeh.getSelectedItem()==null)? null : spVeh.getSelectedItem().toString();
                    if (vehId == null) {
                        Toast.makeText(getContext(),"Seleccione vehículo",Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String id5 = (r0==null)? Ids.random5(): r0.id5;
                    double litros = Double.parseDouble(etLitros.getText().toString());
                    long km = Long.parseLong(etKm.getText().toString());
                    double precio = Double.parseDouble(etPrecio.getText().toString());
                    String tipo = spTipo.getSelectedItem().toString();
                    Timestamp fecha = (fechaSel[0]!=null)? fechaSel[0] : (r0!=null? r0.fecha : new Timestamp(new Date()));

                    // Validación de km (sin índice compuesto)
                    FirestoreRefs.records()
                            .whereEqualTo("vehicleId", vehId)
                            .get()
                            .addOnSuccessListener(snap -> {
                                long ultimoKm = 0L;
                                for (com.google.firebase.firestore.DocumentSnapshot ds : snap.getDocuments()) {
                                    Long k = ds.getLong("kmActual");
                                    if (k != null && k > ultimoKm) ultimoKm = k;
                                }
                                if (km <= ultimoKm) {
                                    Toast.makeText(getContext(),
                                            "El kilometraje debe ser MAYOR que el último ("+ultimoKm+")",
                                            Toast.LENGTH_LONG).show();
                                    return;
                                }
                                FuelRecord r = new FuelRecord(id5, vehId, fecha, litros, km, precio, tipo);
                                FirestoreRefs.records().document(id5).set(r);
                            });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private interface TimeCb { void set(Timestamp t); }
    private void pickDate(TimeCb cb, Button btn) {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(getContext(), (view, y, m, d) -> {
            Calendar c2 = Calendar.getInstance(); c2.set(y,m,d,0,0,0);
            Timestamp ts = new Timestamp(c2.getTime());
            cb.set(ts);
            btn.setText(d + "/" + (m+1) + "/" + y);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showFilterDialog() {
        LinearLayout root = new LinearLayout(getContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32,32,32,12);

        TextView tv1 = new TextView(getContext()); tv1.setText("Filtrar por vehículo:");
        Spinner sp = new Spinner(getContext());
        List<String> vehIds = new ArrayList<>(); vehIds.add("(Todos)");
        for (Vehicle v: vehicles) vehIds.add(v.id);
        sp.setAdapter(new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_dropdown_item, vehIds));
        Button bFrom = new Button(getContext()); bFrom.setText("Desde");
        Button bTo = new Button(getContext()); bTo.setText("Hasta");
        root.addView(tv1); root.addView(sp); root.addView(bFrom); root.addView(bTo);

        bFrom.setOnClickListener(v -> pickDate(ts -> fromDate = ts, bFrom));
        bTo.setOnClickListener(v -> pickDate(ts -> toDate = ts, bTo));

        new android.app.AlertDialog.Builder(getContext())
                .setTitle("Filtros")
                .setView(root)
                .setPositiveButton("Aplicar", (d,w)->{
                    int pos = sp.getSelectedItemPosition();
                    filterVehicleId = pos<=0 ? null : vehIds.get(pos);
                    reload();
                })
                .setNegativeButton("Limpiar", (d,w)->{
                    filterVehicleId=null; fromDate=null; toDate=null; reload();
                })
                .show();
    }
}
