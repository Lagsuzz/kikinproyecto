package com.example.gestorjuegos.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import com.example.gestorjuegos.MainActivity;
import com.example.gestorjuegos.R;
import com.example.gestorjuegos.database.AdminSQLite;
import com.example.gestorjuegos.modelos.Juego;

/**
 * Fragment para agregar o editar un videojuego
 * Contiene el formulario completo con todos los componentes requeridos
 */
public class RegistroFragment extends Fragment {

    // Declaración de componentes del formulario
    private EditText editTitulo;
    private EditText editDescripcion;
    private Spinner spinnerGenero;
    private RadioGroup radioGroupPlataforma;
    private RadioButton radioPC, radioPlayStation, radioXbox, radioNintendo;
    private CheckBox checkCompletado;
    private CheckBox checkDigital;
    private Button btnGuardar;
    private Button btnCancelar;
    private TextView tituloFormulario;

    // Base de datos
    private AdminSQLite adminDB;

    // Variables para modo edición
    private boolean modoEdicion = false;
    private int idJuegoEditar = -1;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflar el layout del fragment
        View vista = inflater.inflate(R.layout.fragment_registro, container, false);

        // Aplicar animación fade-in al fragment
        AlphaAnimation animacion = new AlphaAnimation(0.0f, 1.0f);
        animacion.setDuration(500);
        vista.startAnimation(animacion);

        // Inicializar base de datos
        adminDB = new AdminSQLite(getActivity());

        // Vincular componentes con sus IDs del layout
        inicializarComponentes(vista);

        // Configurar el Spinner de géneros
        configurarSpinner();

        // Verificar si se está editando un juego existente
        verificarModoEdicion();

        // Configurar listeners de los botones
        configurarBotones();

        return vista;
    }

    /**
     * Método para inicializar todos los componentes del formulario
     */
    private void inicializarComponentes(View vista) {
        tituloFormulario = vista.findViewById(R.id.tituloFormulario);
        editTitulo = vista.findViewById(R.id.editTitulo);
        editDescripcion = vista.findViewById(R.id.editDescripcion);
        spinnerGenero = vista.findViewById(R.id.spinnerGenero);
        radioGroupPlataforma = vista.findViewById(R.id.radioGroupPlataforma);
        radioPC = vista.findViewById(R.id.radioPC);
        radioPlayStation = vista.findViewById(R.id.radioPlayStation);
        radioXbox = vista.findViewById(R.id.radioXbox);
        radioNintendo = vista.findViewById(R.id.radioNintendo);
        checkCompletado = vista.findViewById(R.id.checkCompletado);
        checkDigital = vista.findViewById(R.id.checkDigital);
        btnGuardar = vista.findViewById(R.id.btnGuardar);
        btnCancelar = vista.findViewById(R.id.btnCancelar);
    }

    /**
     * Configura el Spinner con las opciones de género
     */
    private void configurarSpinner() {
        // Array con los géneros de videojuegos
        String[] generos = {
                "Seleccionar género...",
                "Acción",
                "RPG",
                "Deportes",
                "Estrategia",
                "Aventura",
                "Simulación",
                "Carreras",
                "Puzzle"
        };

        // Crear adaptador para el Spinner
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(
                getActivity(),
                android.R.layout.simple_spinner_item,
                generos
        );

        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGenero.setAdapter(adaptador);
    }

    /**
     * Verifica si se está en modo edición y carga los datos del juego
     */
    private void verificarModoEdicion() {
        // Obtener argumentos del Bundle
        if (getArguments() != null) {
            idJuegoEditar = getArguments().getInt("id_juego", -1);

            if (idJuegoEditar != -1) {
                modoEdicion = true;
                tituloFormulario.setText("Editar Juego");
                btnGuardar.setText("Actualizar");

                // Cargar datos del juego
                cargarDatosJuego(idJuegoEditar);
            }
        }
    }

    /**
     * Carga los datos de un juego existente en el formulario
     */
    private void cargarDatosJuego(int idJuego) {
        Juego juego = adminDB.obtenerJuegoPorId(idJuego);

        if (juego != null) {
            // Llenar campos con los datos del juego
            editTitulo.setText(juego.getTitulo());
            editDescripcion.setText(juego.getDescripcion());

            // Seleccionar género en el Spinner
            ArrayAdapter adaptador = (ArrayAdapter) spinnerGenero.getAdapter();
            int posicionGenero = adaptador.getPosition(juego.getGenero());
            spinnerGenero.setSelection(posicionGenero);

            // Seleccionar plataforma en RadioGroup
            switch (juego.getPlataforma()) {
                case "PC":
                    radioPC.setChecked(true);
                    break;
                case "PlayStation":
                    radioPlayStation.setChecked(true);
                    break;
                case "Xbox":
                    radioXbox.setChecked(true);
                    break;
                case "Nintendo Switch":
                    radioNintendo.setChecked(true);
                    break;
            }

            // Marcar checkboxes
            checkCompletado.setChecked(juego.isCompletado());
            checkDigital.setChecked(juego.isDigital());
        }
    }

    /**
     * Configura los listeners de los botones
     */
    private void configurarBotones() {
        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarJuego();
            }
        });

        btnCancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Regresar a la lista de juegos
                MainActivity activity = (MainActivity) getActivity();
                if (activity != null) {
                    activity.navegarAFragment(new ListaFragment());
                }
            }
        });
    }

    /**
     * Método principal para guardar o actualizar un juego
     */
    private void guardarJuego() {
        // Validar que los campos obligatorios estén llenos
        if (!validarCampos()) {
            return;
        }

        // Obtener valores del formulario
        String titulo = editTitulo.getText().toString().trim();
        String descripcion = editDescripcion.getText().toString().trim();
        String genero = spinnerGenero.getSelectedItem().toString();
        String plataforma = obtenerPlataformaSeleccionada();
        boolean completado = checkCompletado.isChecked();
        boolean digital = checkDigital.isChecked();

        // Crear objeto Juego
        Juego juego = new Juego();
        juego.setTitulo(titulo);
        juego.setDescripcion(descripcion);
        juego.setGenero(genero);
        juego.setPlataforma(plataforma);
        juego.setCompletado(completado);
        juego.setDigital(digital);

        // Guardar o actualizar en la base de datos
        if (modoEdicion) {
            juego.setId(idJuegoEditar);
            int resultado = adminDB.actualizarJuego(juego);

            if (resultado > 0) {
                Toast.makeText(getActivity(),
                        "Juego actualizado correctamente",
                        Toast.LENGTH_SHORT).show();

                // Navegar a la lista
                MainActivity activity = (MainActivity) getActivity();
                if (activity != null) {
                    activity.navegarAFragment(new ListaFragment());
                }
            } else {
                Toast.makeText(getActivity(),
                        "Error al actualizar el juego",
                        Toast.LENGTH_SHORT).show();
            }
        } else {
            long resultado = adminDB.insertarJuego(juego);

            if (resultado != -1) {
                Toast.makeText(getActivity(),
                        "Juego guardado correctamente",
                        Toast.LENGTH_SHORT).show();
                limpiarFormulario();
            } else {
                Toast.makeText(getActivity(),
                        "Error al guardar el juego",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Valida que los campos obligatorios estén completos
     */
    private boolean validarCampos() {
        if (editTitulo.getText().toString().trim().isEmpty()) {
            editTitulo.setError("El título es obligatorio");
            editTitulo.requestFocus();
            return false;
        }

        if (spinnerGenero.getSelectedItemPosition() == 0) {
            Toast.makeText(getActivity(),
                    "Selecciona un género",
                    Toast.LENGTH_SHORT).show();
            return false;
        }

        if (radioGroupPlataforma.getCheckedRadioButtonId() == -1) {
            Toast.makeText(getActivity(),
                    "Selecciona una plataforma",
                    Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    /**
     * Obtiene la plataforma seleccionada del RadioGroup
     */
    private String obtenerPlataformaSeleccionada() {
        int radioSeleccionadoId = radioGroupPlataforma.getCheckedRadioButtonId();
        RadioButton radioSeleccionado = getView().findViewById(radioSeleccionadoId);
        return radioSeleccionado.getText().toString();
    }

    /**
     * Limpia todos los campos del formulario
     */
    private void limpiarFormulario() {
        editTitulo.setText("");
        editDescripcion.setText("");
        spinnerGenero.setSelection(0);
        radioGroupPlataforma.clearCheck();
        checkCompletado.setChecked(false);
        checkDigital.setChecked(false);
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