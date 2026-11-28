package cl.duoc.tiendajuegos.controller;

import cl.duoc.tiendajuegos.Main;
import cl.duoc.tiendajuegos.repository.CatalogoRepository;
import cl.duoc.tiendajuegos.repository.UsuarioRepository;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class AdministracionController {

    // CAMPOS USUARIO

    @FXML
    private TextField txtNewUser;

    @FXML
    private PasswordField pswNewPassword;

    @FXML
    private Button btnNewUser;


    // CAMPOS FRANQUICIA

    @FXML
    private TextField txtNewFranquicia;

    @FXML
    private Button btnNewFranquicia;


    // CAMPOS EDICION

    @FXML
    private ComboBox<String> cmbFranquiciaEdicion;

    @FXML
    private TextField txtNewEdicion;

    @FXML
    private Button btnNewEdicion;


    // CAMPOS TIPO PRODUCTO TCG

    @FXML
    private TextField txtTipoProducto;

    @FXML
    private Button btnTipoProducto;


    // CAMPOS TIPO ACCESORIO

    @FXML
    private TextField txtNewAccesorio;

    @FXML
    private Button btnNewAccesorio;


    // CAMPOS MARCA

    @FXML
    private TextField txtNewMarca;

    @FXML
    private Button btnNewMarca;


    // BOTONES GENERALES

    @FXML
    private Button btnLimpiarAdmin;

    @FXML
    private Button btnBackMenu;


    // REPOSITORIOS

    private final CatalogoRepository catalogoRepository =
            new CatalogoRepository();

    private final UsuarioRepository usuarioRepository =
            new UsuarioRepository();


    // INICIALIZAR PANTALLA

    @FXML
    private void initialize() {

        // CARGAR FRANQUICIAS EXISTENTES

        cargarFranquicias();

        // CONFIGURAR BOTONES

        btnNewUser.setOnAction(
                event -> agregarUsuario()
        );

        btnNewFranquicia.setOnAction(
                event -> agregarFranquicia()
        );

        btnNewEdicion.setOnAction(
                event -> agregarEdicion()
        );

        btnTipoProducto.setOnAction(
                event -> agregarTipoTCG()
        );

        btnNewAccesorio.setOnAction(
                event -> agregarTipoAccesorio()
        );

        btnNewMarca.setOnAction(
                event -> agregarMarca()
        );

        btnLimpiarAdmin.setOnAction(
                event -> limpiarCampos()
        );

        btnBackMenu.setOnAction(
                event -> volverMenu(event)
        );
    }


    // CARGAR FRANQUICIAS EN COMBOBOX

    private void cargarFranquicias() {

        try {

            String seleccionActual =
                    cmbFranquiciaEdicion.getValue();

            List<String> franquicias =
                    catalogoRepository.listarFranquicias();

            cmbFranquiciaEdicion.getItems().setAll(
                    franquicias
            );

            if (seleccionActual != null &&
                    franquicias.contains(seleccionActual)) {

                cmbFranquiciaEdicion.setValue(
                        seleccionActual
                );
            }

        } catch (SQLException e) {

            mostrarError(
                    "Error al cargar las franquicias"
            );

            e.printStackTrace();
        }
    }


    // AGREGAR USUARIO

    private void agregarUsuario() {

        String usuario = txtNewUser.getText().trim();
        String password = pswNewPassword.getText();

        if (!validarTexto(usuario, "Usuario")) {
            return;
        }

        if (password.isBlank()) {

            mostrarAdvertencia(
                    "Debe ingresar una contraseña"
            );

            return;
        }

        if (password.length() > 60) {

            mostrarAdvertencia(
                    "La contraseña no puede superar 60 caracteres"
            );

            return;
        }

        try {

            boolean agregado =
                    usuarioRepository.agregarUsuario(
                            usuario,
                            password
                    );

            if (!agregado) {

                mostrarAdvertencia(
                        "Ya existe un usuario con ese nombre"
                );

                return;
            }

            txtNewUser.clear();
            pswNewPassword.clear();

            mostrarExito(
                    "Usuario agregado correctamente"
            );

        } catch (SQLException e) {

            manejarErrorSQL(
                    e,
                    "Error al registrar el usuario"
            );
        }
    }


    // AGREGAR FRANQUICIA

    private void agregarFranquicia() {

        boolean agregado = registrarCatalogo(
                txtNewFranquicia,
                "Franquicia",
                catalogoRepository::agregarFranquicia
        );

        // ACTUALIZAR COMBOBOX AUTOMATICAMENTE

        if (agregado) {
            cargarFranquicias();
        }
    }


    // AGREGAR EDICION TCG

    private void agregarEdicion() {

        String franquicia =
                cmbFranquiciaEdicion.getValue();

        String edicion =
                txtNewEdicion.getText().trim();

        if (franquicia == null ||
                franquicia.isBlank()) {

            mostrarAdvertencia(
                    "Debe seleccionar una franquicia"
            );

            return;
        }

        if (!validarTexto(edicion, "Edicion")) {
            return;
        }

        try {

            boolean agregado =
                    catalogoRepository.agregarEdicion(
                            franquicia,
                            edicion
                    );

            if (!agregado) {

                mostrarAdvertencia(
                        "La edicion ya existe o la franquicia "
                                + "no esta disponible"
                );

                return;
            }

            txtNewEdicion.clear();

            mostrarExito(
                    "Edicion agregada correctamente "
                            + "a la franquicia " + franquicia
            );

        } catch (SQLException e) {

            manejarErrorSQL(
                    e,
                    "Error al registrar la edicion"
            );
        }
    }


    // AGREGAR TIPO PRODUCTO TCG

    private void agregarTipoTCG() {

        registrarCatalogo(
                txtTipoProducto,
                "Tipo de producto TCG",
                catalogoRepository::agregarTipoTCG
        );
    }


    // AGREGAR TIPO DE ACCESORIO

    private void agregarTipoAccesorio() {

        registrarCatalogo(
                txtNewAccesorio,
                "Tipo de accesorio",
                catalogoRepository::agregarTipoAccesorio
        );
    }


    // AGREGAR MARCA

    private void agregarMarca() {

        registrarCatalogo(
                txtNewMarca,
                "Marca",
                catalogoRepository::agregarMarca
        );
    }


    // INTERFAZ PARA REGISTRAR CATALOGOS

    @FunctionalInterface
    private interface OperacionCatalogo {

        boolean ejecutar(String valor)
                throws SQLException;
    }


    // METODO GENERAL PARA REGISTRAR CATALOGOS

    private boolean registrarCatalogo(
            TextField campo,
            String nombreCatalogo,
            OperacionCatalogo operacion) {

        String valor = campo.getText().trim();

        // VALIDAR CONTENIDO

        if (!validarTexto(valor, nombreCatalogo)) {
            return false;
        }

        try {

            // INSERTAR REGISTRO EN MARIA DB

            boolean agregado =
                    operacion.ejecutar(valor);

            if (!agregado) {

                mostrarAdvertencia(
                        "Ya existe un registro de "
                                + nombreCatalogo
                                + " con ese nombre"
                );

                return false;
            }

            campo.clear();

            mostrarExito(
                    nombreCatalogo
                            + " agregado correctamente"
            );

            return true;

        } catch (SQLException e) {

            manejarErrorSQL(
                    e,
                    "Error al registrar " + nombreCatalogo
            );

            return false;
        }
    }


    // VALIDAR CAMPOS DE TEXTO

    private boolean validarTexto(
            String texto,
            String nombreCampo) {

        if (texto.isBlank()) {

            mostrarAdvertencia(
                    "Debe completar el campo "
                            + nombreCampo
            );

            return false;
        }

        if (texto.length() > 60) {

            mostrarAdvertencia(
                    nombreCampo
                            + " no puede superar 60 caracteres"
            );

            return false;
        }

        return true;
    }


    // LIMPIAR TODOS LOS CAMPOS

    private void limpiarCampos() {

        txtNewUser.clear();
        pswNewPassword.clear();

        txtNewFranquicia.clear();

        cmbFranquiciaEdicion
                .getSelectionModel()
                .clearSelection();

        txtNewEdicion.clear();

        txtTipoProducto.clear();

        txtNewAccesorio.clear();

        txtNewMarca.clear();
    }


    // VOLVER AL SELECTOR

    private void volverMenu(ActionEvent event) {

        try {

            Main.cambiarVista(
                    event,
                    "selector.fxml"
            );

        } catch (IOException e) {

            mostrarError(
                    "Error al volver al menu"
            );

            e.printStackTrace();
        }
    }


    // MANEJAR ERRORES SQL

    private void manejarErrorSQL(
            SQLException e,
            String mensaje) {

        // CODIGO 1062 = REGISTRO DUPLICADO

        if (e.getErrorCode() == 1062) {

            mostrarAdvertencia(
                    "El registro ya existe en MariaDB"
            );

        } else {

            mostrarError(mensaje);
        }

        e.printStackTrace();
    }


    // ALERTA DE ADVERTENCIA

    private void mostrarAdvertencia(String mensaje) {

        Alert alerta = new Alert(
                Alert.AlertType.WARNING
        );

        alerta.setTitle("Advertencia");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }


    // ALERTA DE ERROR

    private void mostrarError(String mensaje) {

        Alert alerta = new Alert(
                Alert.AlertType.ERROR
        );

        alerta.setTitle("Error");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }


    // ALERTA DE EXITO

    private void mostrarExito(String mensaje) {

        Alert alerta = new Alert(
                Alert.AlertType.INFORMATION
        );

        alerta.setTitle("Operacion correcta");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }
}
