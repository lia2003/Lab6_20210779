package com.example.lab6_20210779;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.lab6_20210779.data.FirestoreRefs;
import com.google.firebase.firestore.Query;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;

public class QrActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ImageView iv = new ImageView(this);
        setContentView(iv);

        String placa = getIntent().getStringExtra("placa");
        String vehId = getIntent().getStringExtra("vehId");
        long rtvMillis = getIntent().getLongExtra("fechaRtvMillis", 0L);

        FirestoreRefs.records()
                .whereEqualTo("vehicleId", vehId)
                .get()
                .addOnSuccessListener(snap -> {
                    long ultimoKm = 0L;
                    for (com.google.firebase.firestore.DocumentSnapshot ds : snap.getDocuments()) {
                        Long k = ds.getLong("kmActual");
                        if (k != null && k > ultimoKm) ultimoKm = k;
                    }
                    String payload = "{ \"placa\":\""+placa+"\", \"ultimoKm\":"+ultimoKm+
                            ", \"fechaUltRTV\":\""+(rtvMillis==0? "" : new java.util.Date(rtvMillis))+"\" }";
                    try {
                        Bitmap bmp = new BarcodeEncoder().encodeBitmap(payload, BarcodeFormat.QR_CODE, 800, 800);
                        iv.setImageBitmap(bmp);
                    } catch (WriterException e) { e.printStackTrace(); }
                });
    }
}
