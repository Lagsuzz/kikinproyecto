package com.example.gestorjuegos;

import android.os.Bundle;
import android.view.MenuItem;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.google.android.material.navigation.NavigationView;
import com.example.gestorjuegos.fragments.InicioFragment;
import com.example.gestorjuegos.fragments.ListaFragment;
import com.example.gestorjuegos.fragments.RegistroFragment;
import com.example.gestorjuegos.fragments.AcercaFragment;

/**
 * MainActivity - Actividad principal con Navigation Drawer
 * Usa FragmentManager tradicional para cambiar entre fragments
 */
public class MainActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    // Componentes del Navigation Drawer
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private FragmentManager fragmentManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar FragmentManager
        fragmentManager = getSupportFragmentManager();

        // Configurar toolbar
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Inicializar componentes del Navigation Drawer
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);

        // Configurar el ActionBarDrawerToggle (botón hamburguesa)
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );

        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Establecer listener para el NavigationView
        navigationView.setNavigationItemSelectedListener(this);

        // Cargar el fragment inicial solo si es la primera vez
        if (savedInstanceState == null) {
            cargarFragment(new InicioFragment());
            navigationView.setCheckedItem(R.id.nav_inicio);
            setTitle("Inicio");
        }
    }

    /**
     * Método para cargar un fragment en el contenedor
     * @param fragment Fragment a cargar
     */
    private void cargarFragment(Fragment fragment) {
        FragmentTransaction transaction = fragmentManager.beginTransaction();

        // Configurar animación de transición
        transaction.setCustomAnimations(
                android.R.anim.fade_in,
                android.R.anim.fade_out
        );

        // Reemplazar el fragment actual
        transaction.replace(R.id.fragment_container, fragment);

        // Agregar a la pila de retroceso
        transaction.addToBackStack(null);

        // Confirmar la transacción
        transaction.commit();
    }

    /**
     * Método público para cargar fragments desde otros lugares
     * Útil para navegación entre fragments
     */
    public void navegarAFragment(Fragment fragment) {
        cargarFragment(fragment);
    }

    /**
     * Maneja la selección de items del Navigation Drawer
     */
    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        int id = item.getItemId();
        Fragment fragmentSeleccionado = null;
        String titulo = "";

        // Determinar qué fragment cargar según el item seleccionado
        if (id == R.id.nav_inicio) {
            fragmentSeleccionado = new InicioFragment();
            titulo = "Inicio";
        } else if (id == R.id.nav_lista) {
            fragmentSeleccionado = new ListaFragment();
            titulo = "Mis Juegos";
        } else if (id == R.id.nav_agregar) {
            fragmentSeleccionado = new RegistroFragment();
            titulo = "Agregar Juego";
        } else if (id == R.id.nav_acerca) {
            fragmentSeleccionado = new AcercaFragment();
            titulo = "Acerca de";
        }

        // Cargar el fragment seleccionado
        if (fragmentSeleccionado != null) {
            // Limpiar la pila de retroceso
            fragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);

            // Cargar el nuevo fragment
            FragmentTransaction transaction = fragmentManager.beginTransaction();
            transaction.setCustomAnimations(
                    android.R.anim.fade_in,
                    android.R.anim.fade_out
            );
            transaction.replace(R.id.fragment_container, fragmentSeleccionado);
            transaction.commit();

            // Cambiar el título del toolbar
            setTitle(titulo);
        }

        // Cerrar el drawer después de la navegación
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    /**
     * Maneja el botón de retroceso
     * Si el drawer está abierto, lo cierra
     * Si hay fragments en la pila, retrocede
     */
    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else if (fragmentManager.getBackStackEntryCount() > 1) {
            fragmentManager.popBackStack();
        } else {
            super.onBackPressed();
        }
    }
}