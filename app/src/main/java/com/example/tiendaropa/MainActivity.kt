package com.example.tiendaropa

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : ComponentActivity() {

    private lateinit var dao: PrendaDao
    private lateinit var ivFoto: ImageView
    private lateinit var tvUbicacion: TextView
    private lateinit var clienteUbicacion: FusedLocationProviderClient

    // Firebase Authentication y Firestore
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    // Variables para guardar la foto y las coordenadas antes de darle a Guardar
    private var fotoPath: String? = null
    private var archivoFotoActual: File? = null
    private var latitud: Double? = null
    private var longitud: Double? = null

    // Pide permiso para usar la cámara
    private val pedirPermisoCamara = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) lanzarCamara()
        else Toast.makeText(this, "Sin permiso no puedo hacer la foto", Toast.LENGTH_SHORT).show()
    }

    // Recibe el resultado cuando haces la foto con la cámara
    private val hacerFoto = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { exito: Boolean ->
        val archivo = archivoFotoActual
        if (exito && archivo != null) {
            fotoPath = archivo.absolutePath
            ivFoto.setImageBitmap(Fotos.cargar(fotoPath))
            ivFoto.visibility = View.VISIBLE
        } else {
            // Si cancelas la cámara, borra el archivo vacío
            archivo?.delete()
        }
    }

    // Abre la galería y copia la foto elegida a nuestra app
    private val elegirDeGaleria = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val ruta = Fotos.copiarDesdeUri(this, uri)
            if (ruta != null) {
                fotoPath = ruta
                ivFoto.setImageBitmap(Fotos.cargar(ruta))
                ivFoto.visibility = View.VISIBLE
            }
        }
    }

    // Pide permisos para usar el GPS
    private val pedirPermisosUbicacion = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado ->
        val fina = resultado[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val aproximada = resultado[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fina || aproximada) obtenerUbicacion()
        else Toast.makeText(this, "Sin permiso no puedo saber dónde estás", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializa Firebase y comprueba si hay sesión activa
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
        val usuarioActual = auth.currentUser

        if (usuarioActual == null) {
            irALogin()
            return
        }

        setContentView(R.layout.main_activity)

        // Enlaza el saludo y el botón de cerrar sesión
        val tvSaludoUsuario = findViewById<TextView>(R.id.tvSaludoUsuario)
        val btnCerrarSesion = findViewById<Button>(R.id.btnCerrarSesion)

        // Lee el perfil del usuario en Firestore usando su uid
        db.collection("usuarios").document(usuarioActual.uid)
            .get()
            .addOnSuccessListener { documento ->
                if (documento != null && documento.exists()) {
                    val nombre = documento.getString("nombre") ?: "Usuario"
                    tvSaludoUsuario.text = "Hola, $nombre"
                } else {
                    tvSaludoUsuario.text = "Hola, ${usuarioActual.email}"
                }
            }
            .addOnFailureListener {
                tvSaludoUsuario.text = "Hola, usuario"
            }

        // Cierra sesión en Firebase y vuelve a Login limpiando el historial
        btnCerrarSesion.setOnClickListener {
            auth.signOut()
            irALogin()
        }

        // Prepara la base de datos Room y el GPS
        dao = AppDatabase.obtener(this).prendaDao()
        clienteUbicacion = LocationServices.getFusedLocationProviderClient(this)

        // Enlaza los campos de texto y botones del diseño
        val editPrenda = findViewById<EditText>(R.id.textPrenda)
        val editTalla = findViewById<EditText>(R.id.textTalla)
        val editPrecio = findViewById<EditText>(R.id.textPrecio)
        ivFoto = findViewById(R.id.ivFotoPrenda)
        tvUbicacion = findViewById(R.id.tvUbicacion)

        val btnCamara = findViewById<Button>(R.id.btnCamara)
        val btnGaleria = findViewById<Button>(R.id.btnGaleria)
        val btnUbicacion = findViewById<Button>(R.id.btnUbicacion)
        val botonGuardar = findViewById<Button>(R.id.botonGuardar)
        val botonHistorial = findViewById<Button>(R.id.botonHistorial)
        val botonCatalogoOnline = findViewById<Button>(R.id.botonCatalogoOnline)
        val botonLimpiar = findViewById<Button>(R.id.botonBorrar)

        btnCamara.setOnClickListener {
            pulsarBotonFoto()
        }

        btnGaleria.setOnClickListener {
            elegirDeGaleria.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }

        btnUbicacion.setOnClickListener {
            pulsarBotonUbicacion()
        }

        // Comprueba los datos, guarda la prenda en Room y pasa a la pantalla de resumen
        botonGuardar.setOnClickListener {
            val prendaTexto = editPrenda.text.toString().trim()
            val tallaTexto = editTalla.text.toString().trim()
            val precioTexto = editPrecio.text.toString().trim().replace(',', '.')
            val precioDouble = precioTexto.toDoubleOrNull()

            when {
                prendaTexto.isEmpty() || tallaTexto.isEmpty() || precioTexto.isEmpty() -> {
                    Toast.makeText(this, "Rellena todos los campos", Toast.LENGTH_SHORT).show()
                }
                precioDouble == null -> {
                    Toast.makeText(this, "El precio no es válido (usa números)", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    val nuevaPrenda = Prenda(
                        userId = usuarioActual.uid,
                        nombre = prendaTexto,
                        talla = tallaTexto,
                        precio = precioDouble,
                        latitud = latitud,
                        longitud = longitud,
                        fotoPath = fotoPath
                    )

                    lifecycleScope.launch {
                        dao.insertar(nuevaPrenda)

                        // Limpiamos foto y ubicación para la siguiente prenda
                        fotoPath = null
                        latitud = null
                        longitud = null
                        ivFoto.setImageDrawable(null)
                        ivFoto.visibility = View.GONE
                        tvUbicacion.text = "Ubicación: sin registrar"

                        val intent = Intent(this@MainActivity, MainActivity2::class.java)
                        intent.putExtra("PRENDA_EXTRA", prendaTexto)
                        intent.putExtra("TALLA_EXTRA", tallaTexto)
                        intent.putExtra("PRECIO_EXTRA", precioTexto)
                        startActivity(intent)
                    }
                }
            }
        }

        // Abre la pantalla con el historial guardado
        botonHistorial.setOnClickListener {
            startActivity(Intent(this, HistorialActivity::class.java))
        }

        // Abre la pantalla del catálogo de Internet
        botonCatalogoOnline.setOnClickListener {
            startActivity(Intent(this, CatalogoOnlineActivity::class.java))
        }

        // Borra todo lo escrito en la pantalla
        botonLimpiar.setOnClickListener {
            editPrenda.text.clear()
            editTalla.text.clear()
            editPrecio.text.clear()
            fotoPath = null
            latitud = null
            longitud = null
            ivFoto.setImageDrawable(null)
            ivFoto.visibility = View.GONE
            tvUbicacion.text = "Ubicación: sin registrar"
            Toast.makeText(this, "Campos borrados", Toast.LENGTH_SHORT).show()
        }
    }

    // Abre LoginActivity y borra el historial para no poder volver atrás
    private fun irALogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    // Mira si hay permiso de cámara y si no lo pide
    private fun pulsarBotonFoto() {
        val permiso = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
        if (permiso == PackageManager.PERMISSION_GRANTED) lanzarCamara()
        else pedirPermisoCamara.launch(Manifest.permission.CAMERA)
    }

    // Crea un archivo vacío y abre la cámara para guardar ahí la foto
    private fun lanzarCamara() {
        val archivo = Fotos.crearArchivo(this)
        archivoFotoActual = archivo
        hacerFoto.launch(Fotos.uriDe(this, archivo))
    }

    // Comprueba si ya tenemos permiso de ubicación
    private fun tienePermisoUbicacion(): Boolean {
        val fina = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        val aprox = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
        return fina == PackageManager.PERMISSION_GRANTED || aprox == PackageManager.PERMISSION_GRANTED
    }

    // Si hay permiso saca el GPS, si no lo pide
    private fun pulsarBotonUbicacion() {
        if (tienePermisoUbicacion()) obtenerUbicacion()
        else pedirPermisosUbicacion.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    // Pide las coordenadas actuales al móvil y las muestra en pantalla
    @SuppressLint("MissingPermission")
    private fun obtenerUbicacion() {
        clienteUbicacion
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { ubicacion: Location? ->
                if (ubicacion != null) {
                    latitud = ubicacion.latitude
                    longitud = ubicacion.longitude
                    tvUbicacion.text = "Ubicación: %.4f, %.4f".format(ubicacion.latitude, ubicacion.longitude)
                } else {
                    Toast.makeText(this, "No se ha podido obtener la ubicación", Toast.LENGTH_SHORT).show()
                }
            }
    }
}