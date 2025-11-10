package com.example.lab6_20210779.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.lab6_20210779.R;
import com.example.lab6_20210779.data.FirestoreRefs;
import com.example.lab6_20210779.model.FuelRecord;
import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.firebase.firestore.DocumentSnapshot;

import java.text.DateFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class SummaryFragment extends Fragment {

    private BarChart bar;
    private PieChart pie;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle b) {
        View v = inf.inflate(R.layout.fragment_summary, c, false);
        bar = v.findViewById(R.id.barChart);
        pie = v.findViewById(R.id.pieChart);
        styleBar(bar);
        stylePie(pie);
        return v;
    }

    @Override
    public void onStart() {
        super.onStart();

        FirestoreRefs.records().get().addOnSuccessListener(snap -> {
            // ======= Acumulados =======
            Map<String, Float> litrosPorMes = new TreeMap<>();  // yyyy-MM -> litros
            Map<String, Float> porTipoRaw   = new HashMap<>();
            SimpleDateFormat key = new SimpleDateFormat("yyyy-MM", Locale.US);

            float totalLitros = 0f;

            for (DocumentSnapshot d : snap.getDocuments()) {
                FuelRecord r = d.toObject(FuelRecord.class);
                if (r == null || r.fecha == null) continue;

                String k = key.format(r.fecha.toDate());
                float l = (float) r.litros;
                totalLitros += l;

                litrosPorMes.put(k, litrosPorMes.getOrDefault(k, 0f) + l);

                String tipo = (r.tipo == null || r.tipo.trim().isEmpty()) ? "Otros" : r.tipo.trim();
                porTipoRaw.put(tipo, porTipoRaw.getOrDefault(tipo, 0f) + l);
            }

            // ======= BarChart: Litros por mes =======
            List<String> keys = new ArrayList<>(litrosPorMes.keySet());
            List<String> labels = new ArrayList<>(keys.size());
            for (String k : keys) labels.add(formatMonthLabel(k)); // "MMM yy"

            List<BarEntry> entries = new ArrayList<>();
            for (int i = 0; i < keys.size(); i++) {
                entries.add(new BarEntry(i, litrosPorMes.get(keys.get(i))));
            }

            BarDataSet set = new BarDataSet(entries, "Litros por mes");
            set.setColor(Color.parseColor("#6A5AE0")); // morado amable
            set.setHighLightAlpha(0);
            set.setDrawValues(true);
            set.setValueTextColor(Color.DKGRAY);
            set.setValueTextSize(11f);
            set.setValueFormatter(new ValueFormatter() {
                @Override public String getBarLabel(BarEntry barEntry) {
                    return String.format(Locale.US, "%.1f L", barEntry.getY());
                }
            });

            BarData data = new BarData(set);
            data.setBarWidth(0.45f);
            bar.setData(data);

            // Eje X: etiquetas de mes
            XAxis x = bar.getXAxis();
            x.setValueFormatter(new ValueFormatter() {
                @Override public String getAxisLabel(float value, AxisBase axis) {
                    int i = (int) value;
                    return (i >= 0 && i < labels.size()) ? labels.get(i) : "";
                }
            });
            x.setLabelRotationAngle(0f);
            x.setLabelCount(labels.size(), true);

            // Mensaje sin datos
            if (entries.isEmpty()) bar.setNoDataText("Sin datos de consumo aún");

            bar.animateY(800, Easing.EaseOutQuad);
            bar.invalidate();

            // ======= PieChart: Proporción por tipo =======
            // Paleta por tipo (colores consistentes)
            Map<String, Integer> palette = new HashMap<>();
            palette.put("Gasolina", Color.parseColor("#F44336")); // rojo
            palette.put("GLP",      Color.parseColor("#3F51B5")); // índigo
            palette.put("GNV",      Color.parseColor("#4CAF50")); // verde
            palette.put("Diésel",   Color.parseColor("#FF9800")); // naranja
            int other = Color.parseColor("#9E9E9E");              // gris

            // Orden estable: alfabético
            Map<String, Float> porTipo = new LinkedHashMap<>();
            porTipoRaw.keySet().stream().sorted().forEach(k -> porTipo.put(k, porTipoRaw.get(k)));

            List<PieEntry> pEntries = new ArrayList<>();
            List<Integer> colors = new ArrayList<>();
            for (Map.Entry<String, Float> e : porTipo.entrySet()) {
                pEntries.add(new PieEntry(e.getValue(), e.getKey()));
                colors.add(palette.getOrDefault(e.getKey(), other));
            }

            PieDataSet pds = new PieDataSet(pEntries, "");
            pds.setColors(colors);
            pds.setSliceSpace(2f);
            pds.setValueTextColor(Color.WHITE);
            pds.setValueTextSize(12f);

            PieData pData = new PieData(pds);
            pData.setValueFormatter(new PercentFormatter(pie));
            pie.setData(pData);

            // Centro con total
            pie.setCenterText(String.format(Locale.US, "Total\n%.1f L", totalLitros));
            pie.setCenterTextSize(14f);

            if (pEntries.isEmpty()) pie.setNoDataText("Sin datos de tipos de combustible");

            pie.animateY(800, Easing.EaseOutQuad);
            pie.invalidate();
        });
    }

    // ---------- Estilos bonitos ----------
    private void styleBar(BarChart chart) {
        chart.setDrawGridBackground(false);
        chart.setDrawBarShadow(false);
        chart.setTouchEnabled(true);
        chart.setScaleEnabled(false);
        chart.setPinchZoom(false);
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);

        XAxis x = chart.getXAxis();
        x.setPosition(XAxis.XAxisPosition.BOTTOM);
        x.setDrawAxisLine(false);
        x.setDrawGridLines(false);
        x.setTextColor(Color.DKGRAY);
        x.setTextSize(12f);
        x.setGranularity(1f);

        YAxis left = chart.getAxisLeft();
        left.setAxisMinimum(0f);
        left.setDrawAxisLine(false);
        left.setDrawGridLines(true);
        left.setGridColor(Color.parseColor("#EEEEEE"));
        left.setTextColor(Color.DKGRAY);
        left.setTextSize(12f);

        chart.getAxisRight().setEnabled(false);
        chart.setExtraOffsets(8, 8, 8, 8);
    }

    private void stylePie(PieChart chart) {
        chart.setUsePercentValues(true);
        chart.getDescription().setEnabled(false);
        chart.setDrawHoleEnabled(true);
        chart.setHoleRadius(52f);
        chart.setTransparentCircleRadius(57f);
        chart.setTransparentCircleColor(Color.parseColor("#226A5AE0"));
        chart.setTransparentCircleAlpha(60);
        chart.setEntryLabelColor(Color.DKGRAY);
        chart.setEntryLabelTextSize(12f);
        chart.setDrawEntryLabels(false); // etiquetas solo en leyenda
        chart.setExtraOffsets(8, 8, 8, 8);

        Legend l = chart.getLegend();
        l.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        l.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        l.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        l.setDrawInside(false);
        l.setWordWrapEnabled(true);
        l.setTextColor(Color.DKGRAY);
        l.setTextSize(12f);
    }

    private String formatMonthLabel(String ym) {
        // ym = "yyyy-MM" -> "MMM yy" (ej: "Nov 25")
        try {
            int y = Integer.parseInt(ym.substring(0, 4));
            int m = Integer.parseInt(ym.substring(5, 7)); // 1..12
            String mon = new DateFormatSymbols(Locale.getDefault()).getShortMonths()[m - 1];
            return (mon.substring(0, 1).toUpperCase() + mon.substring(1)) + " " + (y % 100);
        } catch (Exception e) {
            return ym;
        }
    }
}
