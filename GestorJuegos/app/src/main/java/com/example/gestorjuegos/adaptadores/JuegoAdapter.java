package com.example.gestorjuegos.adaptadores;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.example.gestorjuegos.R;
import com.example.gestorjuegos.modelos.Juego;
import java.util.ArrayList;

/**
 * Clase JuegoAdapter - Adaptador personalizado para ListView
 * Extiende BaseAdapter para mostrar una lista de videojuegos
 */
public class JuegoAdapter extends BaseAdapter {

    private Context contexto;
    private ArrayList<Juego> listaJuegos;
    private LayoutInflater inflador;

    /**
     * Constructor del adaptador
     * @param contexto Contexto de la aplicación
     * @param listaJuegos Lista de juegos a mostrar
     */
    public JuegoAdapter(Context contexto, ArrayList<Juego> listaJuegos) {
        this.contexto = contexto;
        this.listaJuegos = listaJuegos;
        this.inflador = LayoutInflater.from(contexto);
    }

    /**
     * Retorna el número de elementos en la lista
     */
    @Override
    public int getCount() {
        return listaJuegos.size();
    }

    /**
     * Retorna el elemento en una posición específica
     */
    @Override
    public Object getItem(int posicion) {
        return listaJuegos.get(posicion);
    }

    /**
     * Retorna el ID del elemento en una posición
     */
    @Override
    public long getItemId(int posicion) {
        return listaJuegos.get(posicion).getId();
    }

    /**
     * Método principal que crea y configura cada fila del ListView
     * Usa el patrón ViewHolder para optimizar el rendimiento
     */
    @Override
    public View getView(int posicion, View vistaConvertida, ViewGroup padre) {
        ViewHolder holder;

        // Patrón ViewHolder: reutilizar vistas para mejorar rendimiento
        if (vistaConvertida == null) {
            vistaConvertida = inflador.inflate(R.layout.item_lista, padre, false);

            holder = new ViewHolder();
            holder.imagenJuego = vistaConvertida.findViewById(R.id.imagenJuego);
            holder.textoTitulo = vistaConvertida.findViewById(R.id.textoTitulo);
            holder.textoGenero = vistaConvertida.findViewById(R.id.textoGenero);
            holder.textoPlataforma = vistaConvertida.findViewById(R.id.textoPlataforma);
            holder.textoEstado = vistaConvertida.findViewById(R.id.textoEstado);

            vistaConvertida.setTag(holder);
        } else {
            holder = (ViewHolder) vistaConvertida.getTag();
        }

        // Obtener el juego actual
        Juego juegoActual = listaJuegos.get(posicion);

        // Configurar los datos en las vistas
        holder.textoTitulo.setText(juegoActual.getTitulo());
        holder.textoGenero.setText("Género: " + juegoActual.getGenero());
        holder.textoPlataforma.setText("Plataforma: " + juegoActual.getPlataforma());

        // Construir texto de estado
        String estado = "";
        if (juegoActual.isCompletado()) {
            estado += "✓ Completado";
        } else {
            estado += "○ No completado";
        }

        if (juegoActual.isDigital()) {
            estado += " | Digital";
        } else {
            estado += " | Físico";
        }

        holder.textoEstado.setText(estado);

        // Configurar imagen según el género
        int imagenResId = obtenerImagenPorGenero(juegoActual.getGenero());
        holder.imagenJuego.setImageResource(imagenResId);
        // AGREGAR ESTO: Detectar cuando el usuario deja presionado el elemento
        vistaConvertida.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                mostrarDialogoEliminar(juegoActual, posicion);
                return true;
            }
        });
        return vistaConvertida;
    }

    /**
     * Método para actualizar la lista de juegos y notificar cambios
     * @param nuevaLista Nueva lista de juegos
     */
    public void actualizarLista(ArrayList<Juego> nuevaLista) {
        this.listaJuegos = nuevaLista;
        notifyDataSetChanged();
    }

    /**
     * Método auxiliar para obtener una imagen según el género
     * Retorna el ID del recurso drawable
     */
    private int obtenerImagenPorGenero(String genero) {
        // Puedes reemplazar estos con tus propios drawables
        // Por ahora usamos iconos del sistema Android
        switch (genero) {
            case "Acción":
                return android.R.drawable.ic_menu_camera; // Placeholder
            case "RPG":
                return android.R.drawable.ic_menu_compass; // Placeholder
            case "Deportes":
                return android.R.drawable.ic_menu_gallery; // Placeholder
            case "Estrategia":
                return android.R.drawable.ic_menu_manage; // Placeholder
            case "Aventura":
                return android.R.drawable.ic_menu_mylocation; // Placeholder
            default:
                return android.R.drawable.ic_menu_help; // Placeholder
        }
    }

    /**
     * Clase interna ViewHolder
     * Almacena las referencias a las vistas para reutilizarlas
     * Esto mejora significativamente el rendimiento del ListView
     */

    private void mostrarDialogoEliminar(final Juego juego, final int posicion) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(contexto);
        builder.setTitle("Eliminar Juego");
        builder.setMessage("¿Deseas eliminar '" + juego.getTitulo() + "' del inventario?");

        builder.setPositiveButton("Eliminar", new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialog, int which) {
                // 1. Instanciar la base de datos
                com.example.gestorjuegos.database.AdminSQLite admin = new com.example.gestorjuegos.database.AdminSQLite(contexto);

                // 2. Eliminar de la base de datos física
                admin.eliminarJuego(juego.getId());

                // 3. Eliminar de la lista que tiene el adaptador en memoria
                listaJuegos.remove(posicion);

                // 4. Avisar a la lista que los datos cambiaron para que se refresque
                notifyDataSetChanged();

                android.widget.Toast.makeText(contexto, "Juego eliminado", android.widget.Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }


    static class ViewHolder {
        ImageView imagenJuego;
        TextView textoTitulo;
        TextView textoGenero;
        TextView textoPlataforma;
        TextView textoEstado;
    }
}