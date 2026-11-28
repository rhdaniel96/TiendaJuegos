package cl.duoc.tiendajuegos.controller;

import cl.duoc.tiendajuegos.Main;
import cl.duoc.tiendajuegos.SesionUsuario;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;

import java.io.IOException;

public class SelectorController {

    @FXML
    private Button btnAdd;

    @FXML
    private Button btnInventario;

    @FXML
    private Button btnAdministrar;

    @FXML
    private Button btnBackLog;


    @FXML
    private void initialize() {

        // CONFIGURAR ACCESO A ADMINISTRACION

        boolean esAdministrador = SesionUsuario.esAdmin();
        btnAdministrar.setDisable(!esAdministrador);


        // INGRESAR PRODUCTO

        btnAdd.setOnAction(event ->
                abrirPantalla(event, "mantenedorTienda.fxml")
        );


        // VER INVENTARIO

        btnInventario.setOnAction(event ->
                abrirPantalla(event, "inventario.fxml")
        );


        // ADMINISTRACION - SOLO ADMIN

        btnAdministrar.setOnAction(event -> {
            if (!SesionUsuario.esAdmin()) {
                mostrarAlerta(
                        "No tiene permisos para acceder a Administracion"
                );
                return;
            }
            abrirPantalla(event, "administracion.fxml");
        });


        // VOLVER AL LOGIN Y CERRAR SESION

        btnBackLog.setOnAction(event -> {
            SesionUsuario.cerrarSesion();
            abrirPantalla(event, "pantallaInicio.fxml");
        });
    }


    // METODO QUE CAMBIA DE PANTALLA

    private void abrirPantalla(ActionEvent event, String archivo) {

        try {
            Main.cambiarVista(event, archivo);
        } catch (IOException e) {
            mostrarAlerta("Error al Cargar la Pantalla");
            e.printStackTrace();
        }

    }

    // ALERTA DE ERROR

    private void mostrarAlerta(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.setTitle("Error");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }




}
