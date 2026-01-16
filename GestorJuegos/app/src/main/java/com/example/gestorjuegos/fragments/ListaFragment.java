package com.example.gestorjuegos.fragments;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.widget.AdapterView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import com.example.gestorjuegos.MainActivity;
import com.example.gestorjuegos.R;
import com.example.gestorjuegos.adaptadores.JuegoAdapter;
import com.example.gestorjuegos.database.AdminSQLite;
import com.example.gestorjuegos.modelos.Juego;
import java.util.ArrayList;

/**
 * Fragment para mostrar la lista de videojuegos
 * Implementa ListView con menú contextual para editar y eliminar
 */
public class ListaFragment extends Fragment {

    // Componentes de la vista
    private ListView listViewJuegos;
    private LinearLayout layoutVacio;

    // Adaptador y datos
    private JuegoAdapter adaptador;
    private ArrayList<Juego> listaJuegos;

    // Base de datos
    private AdminSQLite adminDB;

    // IDs para el menú contextual
    private static final int MENU_EDITAR = 1;
    private static final int MENU_ELIMINAR = 2;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflar el layout del fragment
        View vista = inflater.inflate(R.layout.fragment_lista, container, false);

        // Aplicar animación fade-in
        AlphaAnimation animacion = new AlphaAnimation(0.0f, 1.0f);
        animacion.setDuration(500);
        vista.startAnimation(animacion);

        // Inicializar base de datos
        adminDB = new AdminSQLite(getActivity());

        // Vincular componentes
        listViewJuegos = vista.findViewById(R.id.listViewJuegos);
        layoutVacio = vista.findViewById(R.id.layoutVacio);

        // Registrar el ListView para menú contextual (clic largo)
        registerForContextMenu(listViewJuegos);

        // Cargar datos
        cargarJuegos();

        return vista;
    }

    /**
     * Carga la lista de juegos desde la base de datos
     */
    private void cargarJuegos() {
        // Obtener todos los juegos de la base de datos
        listaJuegos = adminDB.obtenerTodosLosJuegos();

        // Verificar si hay juegos
        if (listaJuegos.isEmpty()) {
            // Mostrar mensaje de lista vacía
            listViewJuegos.setVisibility(View.GONE);
            layoutVacio.setVisibility(View.VISIBLE);
        } else {
            // Mostrar ListView con los juegos
            listViewJuegos.setVisibility(View.VISIBLE);
            layoutVacio.setVisibility(View.GONE);

            // Crear y configurar el adaptador
            adaptador = new JuegoAdapter(getActivity(), listaJuegos);
            listViewJuegos.setAdapter(adaptador);
        }
    }

    /**
     * Crea el menú contextual al hacer clic largo en un elemento
     */
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v,
                                    ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);

        // Agregar opciones al menú contextual
        menu.setHeaderTitle("Opciones");
        menu.add(0, MENU_EDITAR, 0, "Editar");
        menu.add(0, MENU_ELIMINAR, 1, "Eliminar");
    }

    /**
     * Maneja la selección de opciones del menú contextual
     */
    @Override
    public boolean onContextItemSelected(MenuItem item) {
        // Obtener información del elemento seleccionado
        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();

        // Obtener el juego seleccionado
        Juego juegoSeleccionado = listaJuegos.get(info.position);

        // Manejar la opción seleccionada
        switch (item.getItemId()) {
            case MENU_EDITAR:
                editarJuego(juegoSeleccionado);
                return true;

            case MENU_ELIMINAR:
                mostrarDialogoEliminar(juegoSeleccionado);
                return true;

            default:
                return super.onContextItemSelected(item);
        }
    }

    /**
     * Navega al fragment de registro en modo edición
     */
    private void editarJuego(Juego juego) {
        // Crear Bundle con el ID del juego a editar
        Bundle args = new Bundle();
        args.putInt("id_juego", juego.getId());

        // Crear instancia del RegistroFragment
        RegistroFragment registroFragment = new RegistroFragment();
        registroFragment.setArguments(args);

        // Navegar al RegistroFragment
        MainActivity activity = (MainActivity) getActivity();
        if (activity != null) {
            activity.navegarAFragment(registroFragment);
        }
    }

    /**
     * Muestra un diálogo de confirmación antes de eliminar
     */
    private void mostrarDialogoEliminar(final Juego juego) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Eliminar juego");
        builder.setMessage("¿Estás seguro de eliminar \"" + juego.getTitulo() + "\"?");

        // Botón Eliminar
        builder.setPositiveButton("Eliminar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                eliminarJuego(juego.getId());
            }
        });

        // Botón Cancelar
        builder.setNegativeButton("Cancelar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        builder.create().show();
    }

    /**
     * Elimina un juego de la base de datos
     */
    private void eliminarJuego(int idJuego) {
        int resultado = adminDB.eliminarJuego(idJuego);

        if (resultado > 0) {
            Toast.makeText(getActivity(),
                    "Juego eliminado correctamente",
                    Toast.LENGTH_SHORT).show();

            // Recargar la lista
            cargarJuegos();
        } else {
            Toast.makeText(getActivity(),
                    "Error al eliminar el juego",
                    Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Método que se ejecuta cuando el fragment vuelve a ser visible
     * Útil para actualizar la lista después de agregar o editar
     */
    @Override
    public void onResume() {
        super.onResume();
        // Recargar la lista para reflejar cambios
        cargarJuegos();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // Cerrar la conexión a la base de datos
        if (adminDB != null) {
            adminDB.close();
        }
    }
}