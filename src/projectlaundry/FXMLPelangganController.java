package projectlaundry;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author LIKMI
 */
public class FXMLPelangganController implements Initializable {

    @FXML
    private TableView<PelangganModel> tbvpelanggan;
    @FXML
    private TextField txtsearch;
    @FXML
    private Button btnsearch;
    @FXML
    private Button btnfirst;
    @FXML
    private Button btnprev;
    @FXML
    private Button btnnext;
    @FXML
    private Button btnlast;
    @FXML
    private Button btninsert;
    @FXML
    private Button btnupdate;
    @FXML
    private Button btndelete;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        showdata();
        tbvpelanggan.getSelectionModel().selectFirst();
    }

    public void showdata() {
        tampilkanData(FXMLDocumentController.dtpelanggan.Load());
    }

    // dipakai bareng oleh showdata() dan cari()
    private void tampilkanData(ObservableList<PelangganModel> data) {
        if (data != null) {
            tbvpelanggan.getColumns().clear();
            tbvpelanggan.getItems().clear();

            TableColumn col = new TableColumn("id");
            col.setPrefWidth(60);
            col.setCellValueFactory(new PropertyValueFactory<PelangganModel, String>("idpelanggan"));
            tbvpelanggan.getColumns().addAll(col);
            col = new TableColumn("nama");
            col.setPrefWidth(130);
            col.setCellValueFactory(new PropertyValueFactory<PelangganModel, String>("nama"));
            tbvpelanggan.getColumns().addAll(col);
            col = new TableColumn("alamat");
            col.setPrefWidth(140);
            col.setCellValueFactory(new PropertyValueFactory<PelangganModel, String>("alamat"));
            tbvpelanggan.getColumns().addAll(col);
            col = new TableColumn("telp");
            col.setPrefWidth(90);
            col.setCellValueFactory(new PropertyValueFactory<PelangganModel, String>("telp"));
            tbvpelanggan.getColumns().addAll(col);
            col = new TableColumn("total belanja");
            col.setPrefWidth(110);
            col.setCellValueFactory(new FormattedDouble<PelangganModel>("total", "#,###,##0"));
            tbvpelanggan.getColumns().addAll(col);
            col = new TableColumn("status");
            col.setPrefWidth(70);
            col.setCellValueFactory(new PropertyValueFactory<PelangganModel, String>("status"));
            tbvpelanggan.getColumns().addAll(col);
            tbvpelanggan.setItems(data);
        } else {
            Alert a = Tema.alert(Alert.AlertType.ERROR, "Data kosong", ButtonType.OK);
            a.showAndWait();
            tbvpelanggan.getScene().getWindow().hide();
        }
    }

    private void cari() {
        String key = txtsearch.getText();
        if (!key.isEmpty()) {
            tampilkanData(FXMLDocumentController.dtpelanggan.CariPelanggan(key, key));
        } else {
            showdata();
        }
        tbvpelanggan.getSelectionModel().selectFirst();
    }

    @FXML
    private void cariData(KeyEvent event) {
        cari();
    }

    @FXML
    private void btnsearchclick(ActionEvent event) {
        cari();
    }

    private void bukaFormInput(PelangganModel s) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("FXMLInputPelanggan.fxml"));
            Parent root = (Parent) loader.load();
            if (s != null) {
                FXMLInputPelangganController isidt = (FXMLInputPelangganController) loader.getController();
                isidt.execute(s);
            }
            Tema.dialog(root, tbvpelanggan, "Input Pelanggan");
        } catch (IOException e) {
            e.printStackTrace();
        }
        showdata();
        tbvpelanggan.getSelectionModel().selectFirst();
    }

    @FXML
    private void btninsertclick(ActionEvent event) {
        bukaFormInput(null);
    }

    @FXML
    private void btnupdateclick(ActionEvent event) {
        PelangganModel s = tbvpelanggan.getSelectionModel().getSelectedItem();
        if (s == null) {
            Tema.alert(Alert.AlertType.WARNING, "Pilih dulu data yang ingin diubah", ButtonType.OK).showAndWait();
            return;
        }
        bukaFormInput(s);
    }

    @FXML
    private void btndeleteclick(ActionEvent event) {
        PelangganModel s = tbvpelanggan.getSelectionModel().getSelectedItem();
        if (s == null) {
            Tema.alert(Alert.AlertType.WARNING, "Pilih dulu data yang ingin dihapus", ButtonType.OK).showAndWait();
            return;
        }
        Alert a = Tema.alert(Alert.AlertType.CONFIRMATION, "Mau dihapus?", ButtonType.YES, ButtonType.NO);
        a.showAndWait();
        if (a.getResult() == ButtonType.YES) {
            if (FXMLDocumentController.dtpelanggan.delete(s.getIdpelanggan())) {
                Tema.alert(Alert.AlertType.INFORMATION, "Data berhasil dihapus", ButtonType.OK).showAndWait();
            } else {
                Tema.alert(Alert.AlertType.ERROR, "Data gagal dihapus (pelanggan yang sudah punya order tidak bisa dihapus)", ButtonType.OK).showAndWait();
            }
            showdata();
            btnfirstclick(event);
        }
    }

    @FXML
    private void btnprevclick(ActionEvent event) {
        tbvpelanggan.getSelectionModel().selectAboveCell();
        tbvpelanggan.requestFocus();
    }

    @FXML
    private void btnnextclick(ActionEvent event) {
        tbvpelanggan.getSelectionModel().selectBelowCell();
        tbvpelanggan.requestFocus();
    }

    @FXML
    private void btnfirstclick(ActionEvent event) {
        tbvpelanggan.getSelectionModel().selectFirst();
        tbvpelanggan.requestFocus();
    }

    @FXML
    private void btnlastclick(ActionEvent event) {
        tbvpelanggan.getSelectionModel().selectLast();
        tbvpelanggan.requestFocus();
    }

}
