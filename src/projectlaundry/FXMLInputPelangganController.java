package projectlaundry;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;

/**
 * FXML Controller class
 *
 * @author LIKMI
 */
public class FXMLInputPelangganController implements Initializable {

    boolean editdata = false;

    @FXML
    private TextField txtid;
    @FXML
    private TextField txtnama;
    @FXML
    private TextField txtalamat;
    @FXML
    private TextField txttelp;
    @FXML
    private Button btnsave;
    @FXML
    private Button btncancel;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    // dipanggil dari FXMLPelangganController saat tombol Ubah diklik
    public void execute(PelangganModel d) {
        if (!d.getIdpelanggan().isEmpty()) {
            editdata = true;
            txtid.setText(d.getIdpelanggan());
            txtnama.setText(d.getNama());
            txtalamat.setText(d.getAlamat());
            txttelp.setText(d.getTelp());
            txtid.setEditable(false);
            txtnama.requestFocus();
        }
    }

    @FXML
    private void btnsaveclick(ActionEvent event) {
        PelangganModel n = new PelangganModel();
        n.setIdpelanggan(txtid.getText().trim());
        n.setNama(txtnama.getText().trim());
        n.setAlamat(txtalamat.getText().trim());
        n.setTelp(txttelp.getText().trim());
        if (n.getIdpelanggan().isEmpty() || n.getNama().isEmpty()) {
            Tema.alert(Alert.AlertType.WARNING, "ID dan nama pelanggan wajib diisi", ButtonType.OK).showAndWait();
            return;
        }

        FXMLDocumentController.dtpelanggan.setPelangganModel(n);
        if (editdata) {
            if (FXMLDocumentController.dtpelanggan.update()) {
                Tema.alert(Alert.AlertType.INFORMATION, "Data berhasil diubah", ButtonType.OK).showAndWait();
                btncancelclick(event);
            } else {
                Tema.alert(Alert.AlertType.ERROR, "Data gagal diubah", ButtonType.OK).showAndWait();
            }
        } else if (FXMLDocumentController.dtpelanggan.validasi(n.getIdpelanggan()) <= 0) {
            if (FXMLDocumentController.dtpelanggan.insert()) {
                Tema.alert(Alert.AlertType.INFORMATION, "Data berhasil disimpan", ButtonType.OK).showAndWait();
                btncancelclick(event);
            } else {
                Tema.alert(Alert.AlertType.ERROR, "Data gagal disimpan", ButtonType.OK).showAndWait();
            }
        } else {
            Tema.alert(Alert.AlertType.ERROR, "Data sudah ada", ButtonType.OK).showAndWait();
            txtid.requestFocus();
        }
    }

    @FXML
    private void btncancelclick(ActionEvent event) {
        editdata = false;
        txtid.setEditable(true);
        txtid.setText("");
        txtnama.setText("");
        txtalamat.setText("");
        txttelp.setText("");
        txtid.requestFocus();
    }

}
