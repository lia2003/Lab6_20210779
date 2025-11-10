package com.example.lab6_20210779.util;

import com.example.lab6_20210779.data.FirestoreRefs;
import com.example.lab6_20210779.model.FuelRecord;
import com.example.lab6_20210779.model.Vehicle;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.Query;

import java.util.Calendar;

public class DemoData {

    public static void ensureSeed() {
        // ¿Ya hay vehículos?
        FirestoreRefs.vehicles().limit(1).get().addOnSuccessListener(vsnap -> {
            if (vsnap.isEmpty()) {
                // 2 vehículos demo
                Vehicle v1 = new Vehicle("Carro1","ABC-123","Toyota Corolla",2018, ts(2025, 6, 15));
                Vehicle v2 = new Vehicle("Moto1","XYZ-987","Honda CB",2022, ts(2025, 8, 2));
                FirestoreRefs.vehicles().document(v1.id).set(v1);
                FirestoreRefs.vehicles().document(v2.id).set(v2);

                // 3 registros demo
                FirestoreRefs.records().document("00001").set(
                        new FuelRecord("00001","Carro1", ts(2025, 9, 20), 12.5, 45000, 75.0,"Gasolina"));
                FirestoreRefs.records().document("00002").set(
                        new FuelRecord("00002","Carro1", ts(2025,10, 05), 10.0, 45550, 62.0,"Gasolina"));
                FirestoreRefs.records().document("00003").set(
                        new FuelRecord("00003","Moto1",  ts(2025,10, 12),  4.0,  8200, 18.0,"Gasolina"));
            }
        });
    }

    private static Timestamp ts(int year, int month1to12, int day) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.YEAR, year);
        c.set(Calendar.MONTH, month1to12 - 1);
        c.set(Calendar.DAY_OF_MONTH, day);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return new Timestamp(c.getTime());
    }
}
