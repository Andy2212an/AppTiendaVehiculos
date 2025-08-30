package com.example.apptiendavehiculos;

import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class Listar extends AppCompatActivity {

    ListView lstVehiculos;
    private static final String URL = "http://192.168.18.31:3000/vehiculos";
    RequestQueue requestQueue;

    private void loadUI() {
        lstVehiculos = findViewById(R.id.lstVehiculos);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_listar);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            return insets;
        });

        loadUI();
        getData();
    }

    private void getData() {
        requestQueue = Volley.newRequestQueue(this);

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET,
                URL,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        Log.d("Datos recibidos", response.toString());
                        renderData(response);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Error en el servicio", error.toString());
                    }
                }
        );
        // Ejecutar la solicitud
        requestQueue.add(jsonArrayRequest);
    }

    private void renderData(JSONArray jsonArray) {
        try {
            ArrayList<String> listaVehiculos = new ArrayList<>(); //Contenedor datos

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);

                String placa = jsonObject.getString("placa");
                String marca = jsonObject.getString("marca");
                String modelo = jsonObject.getString("modelo");

                // 🔹 Formato: "Marca Modelo | Placa: XXX-111"
                listaVehiculos.add(marca + " " + modelo + " | Placa: " + placa);
            }

            // Mostrar datos en el ListView
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_list_item_1,
                    listaVehiculos
            );

            lstVehiculos.setAdapter(adapter);

        } catch (Exception error) {
            Log.e("Error renderizado:", error.toString());
        }
    }
}

