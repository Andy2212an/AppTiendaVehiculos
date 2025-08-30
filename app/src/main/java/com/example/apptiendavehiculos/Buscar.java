package com.example.apptiendavehiculos;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class Buscar extends AppCompatActivity {

    EditText edtPlacaBuscar;
    Button btnBuscar, btnEditar, btnEliminar;
    TextView txtResultado;
    RequestQueue requestQueue;

    String vehiculoId = ""; // Guardar ID encontrado
    JSONObject ultimoVehiculo; // Guardar datos encontrados
    private static final String URL_BASE = "http://192.168.18.31:3000/vehiculos/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_buscar);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Vincular elementos
        edtPlacaBuscar = findViewById(R.id.edtPlacaBuscar);
        btnBuscar = findViewById(R.id.btnBuscar);
        btnEditar = findViewById(R.id.btnEditar);
        btnEliminar = findViewById(R.id.btnEliminar);
        txtResultado = findViewById(R.id.txtResultado);

        requestQueue = Volley.newRequestQueue(this);

        // Botón Buscar
        btnBuscar.setOnClickListener(v -> buscarVehiculo());

        // Botón Editar
        btnEditar.setOnClickListener(v -> mostrarDialogoEditar());

        // Botón Eliminar
        btnEliminar.setOnClickListener(v -> eliminarVehiculo());
    }

    private void buscarVehiculo() {
        String placa = edtPlacaBuscar.getText().toString().trim();
        if (placa.isEmpty()) {
            Toast.makeText(this, "Ingrese una placa", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = URL_BASE + placa;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        vehiculoId = response.getString("id");
                        ultimoVehiculo = response; // Guardamos los datos

                        String info = "ID: " + response.getString("id") + "\n" +
                                "Marca: " + response.getString("marca") + "\n" +
                                "Modelo: " + response.getString("modelo") + "\n" +
                                "Color: " + response.getString("color") + "\n" +
                                "Precio: " + response.getString("precio") + "\n" +
                                "Placa: " + response.getString("placa");

                        txtResultado.setText(info);

                        btnEditar.setEnabled(true);
                        btnEliminar.setEnabled(true);

                    } catch (Exception e) {
                        Log.e("Error JSON", e.toString());
                        Toast.makeText(this, "Error procesando datos", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("Error Buscar", error.toString());
                    txtResultado.setText("Vehículo no encontrado.");
                    btnEditar.setEnabled(false);
                    btnEliminar.setEnabled(false);
                }
        );

        requestQueue.add(request);
    }

    private void mostrarDialogoEditar() {
        if (ultimoVehiculo == null) {
            Toast.makeText(this, "Primero busque un vehículo", Toast.LENGTH_SHORT).show();
            return;
        }

        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_editar, null);

        EditText etMarca = dialogView.findViewById(R.id.etMarca);
        EditText etModelo = dialogView.findViewById(R.id.etModelo);
        EditText etColor = dialogView.findViewById(R.id.etColor);
        EditText etPrecio = dialogView.findViewById(R.id.etPrecio);
        EditText etPlaca = dialogView.findViewById(R.id.etPlaca);

        try {
            etMarca.setText(ultimoVehiculo.getString("marca"));
            etModelo.setText(ultimoVehiculo.getString("modelo"));
            etColor.setText(ultimoVehiculo.getString("color"));
            etPrecio.setText(ultimoVehiculo.getString("precio"));
            etPlaca.setText(ultimoVehiculo.getString("placa"));
        } catch (JSONException e) {
            e.printStackTrace();
        }

        new AlertDialog.Builder(this)
                .setTitle("Editar Vehículo")
                .setView(dialogView)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    try {
                        JSONObject datosActualizados = new JSONObject();
                        datosActualizados.put("marca", etMarca.getText().toString());
                        datosActualizados.put("modelo", etModelo.getText().toString());
                        datosActualizados.put("color", etColor.getText().toString());
                        datosActualizados.put("precio", etPrecio.getText().toString());
                        datosActualizados.put("placa", etPlaca.getText().toString());

                        actualizarVehiculo(datosActualizados);

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                })
                .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                .create()
                .show();
    }

    private void actualizarVehiculo(JSONObject datos) {
        if (vehiculoId.isEmpty()) {
            Toast.makeText(this, "Error: ID vacío", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = URL_BASE + vehiculoId;

        JsonObjectRequest putRequest = new JsonObjectRequest(
                Request.Method.PUT, url, datos,
                response -> {
                    Toast.makeText(this, "Vehículo actualizado", Toast.LENGTH_SHORT).show();
                    buscarVehiculo(); // refrescar datos en pantalla
                },
                error -> {
                    Log.e("Error Editar", error.toString());
                    Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show();
                }
        );

        requestQueue.add(putRequest);
    }

    private void eliminarVehiculo() {
        if (vehiculoId.isEmpty()) {
            Toast.makeText(this, "Primero busque un vehículo", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = URL_BASE + vehiculoId;

        StringRequest deleteRequest = new StringRequest(
                Request.Method.DELETE, url,
                response -> {
                    Toast.makeText(this, "Vehículo eliminado", Toast.LENGTH_SHORT).show();
                    txtResultado.setText("");
                    edtPlacaBuscar.setText("");
                    btnEditar.setEnabled(false);
                    btnEliminar.setEnabled(false);
                },
                error -> {
                    Log.e("Error Eliminar", error.toString());
                    Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show();
                }
        );

        requestQueue.add(deleteRequest);
    }
}
