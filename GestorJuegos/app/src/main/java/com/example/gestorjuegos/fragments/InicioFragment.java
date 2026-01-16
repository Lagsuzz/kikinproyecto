package com.example.gestorjuegos.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.widget.Button;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import com.example.gestorjuegos.MainActivity;
import com.example.gestorjuegos.R;
import com.example.gestorjuegos.database.AdminSQLite;

/**
 * Fragment de pantalla de inicio
 * Muestra un resumen de la aplicación y estadísticas básicas
 */
public class InicioFragment extends Fragment {

    private TextView textoContador;
    private Button btnVerJuegos;
    private Button btnAgregarJuego;
    private AdminSQLite adminDB;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflar el layout
        View vista = inflater.inflate(R.layout.fragment_inicio, container, false);

        // Aplicar animación fade-in
        AlphaAnimation animacion = new AlphaAnimation(0.0f, 1.0f);
        animacion.setDuration(500);
        vista.startAnimation(animacion);

        // Inicializar base de datos
        adminDB = new AdminSQLite(getActivity());

        // Vincular componentes
        textoContador = vista.findViewById(R.id.textoContador);
        btnVerJuegos = vista.findViewById(R.id.btnVerJuegos);
        btnAgregarJuego = vista.findViewById(R.id.btnAgregarJuego);

        // Mostrar cantidad de juegos
        actualizarContador();

        // Configurar botones para navegar a otros fragments
        btnVerJuegos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MainActivity activity = (MainActivity) getActivity();
                if (activity != null) {
                    activity.navegarAFragment(new ListaFragment());
                }
            }
        });

        btnAgregarJuego.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MainActivity activity = (MainActivity) getActivity();
                if (activity != null) {
                    activity.navegarAFragment(new RegistroFragment());
                }
            }
        });

        return vista;
    }

    /**
     * Actualiza el contador de juegos en la base de datos
     */
    private void actualizarContador() {
        int totalJuegos = adminDB.obtenerTodosLosJuegos().size();
        textoContador.setText("Tienes " + totalJuegos + " juegos en tu colección");
    }

    @Override
    public void onResume() {
        super.onResume();
        // Actualizar contador cada vez que se muestre el fragment
        actualizarContador();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (adminDB != null) {
            adminDB.close();
        }
    }
}