package projectlaundry;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 *
 * @author LIKMI
 */
public class FXMLLoginController implements Initializable {

    // peran user yang sedang login: admin / kasir / manager (null = belum login)
    public static String login;

    @FXML
    private TextField txtusername;
    @FXML
    private PasswordField pfpassword;
    @FXML
    private Button btnOK;
    @FXML
    private Button btnCancel;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    private void PanggilFormMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("FXMLDocument.fxml"));
            Parent root = (Parent) loader.load();
            Tema.terapkan(root);
            Scene scene = new Scene(root);
            Stage stg = new Stage();
            stg.setTitle("Katalog Layanan Laundry");
            stg.setResizable(false);
            stg.setIconified(false);
            stg.setScene(scene);
            stg.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void Okklik(ActionEvent event) {
        String u = txtusername.getText().trim();
        String p = pfpassword.getText();
        String peran = null;
        if (u.equals("admin") && p.equals("123")) {
            peran = "admin";
        } else if (u.equals("manager") && p.equals("456")) {
            peran = "manager";
        } else if (u.equals("kasir") && p.equals("789")) {
            peran = "kasir";
        }

        if (peran == null) {
            // salah password: tetap di form login (di project penjualan jendela ikut tertutup)
            Tema.alert(Alert.AlertType.ERROR, "Username/Password Salah", ButtonType.OK).showAndWait();
            pfpassword.clear();
            pfpassword.requestFocus();
            return;
        }
        login = peran;
        PanggilFormMenu();
        Stage stage = (Stage) btnOK.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void Cancelklik(ActionEvent event) {
        txtusername.setText("");
        pfpassword.clear();
    }

}
