package projectlaundry;

import java.net.URL;
import java.text.DecimalFormat;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;

/**
 * FXML Controller class
 *
 * @author LIKMI
 */
public class FXMLOrderController implements Initializable {

    @FXML
    private TextField txtsearch;
    @FXML
    private Button btnsearch;
    @FXML
    private TableView<OrderModel> tbvorder;
    @FXML
    private TableView<OrderdetilModel> tbvdetil;
    @FXML
    private TextField txttotal;
    @FXML
    private Button btnselesai;
    @FXML
    private Button btnambil;
    @FXML
    private Button btndelete;

    private final DecimalFormat rp = new DecimalFormat("#,###,##0");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        showdata();
        // rincian ikut berganti saat order dipilih lewat mouse maupun keyboard
        tbvorder.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> showdetil());
        tbvorder.getSelectionModel().selectFirst();
        showdetil();
    }

    public void showdata() {
        tampilkanData(FXMLDocumentController.dtorder.Load());
    }

    private void tampilkanData(ObservableList<OrderModel> data) {
        if (data != null) {
            tbvorder.getColumns().clear();
            tbvorder.getItems().clear();
            TableColumn col = new TableColumn("no order");
            col.setPrefWidth(80);
            col.setCellValueFactory(new PropertyValueFactory<OrderModel, String>("noorder"));
            tbvorder.getColumns().addAll(col);
            col = new TableColumn("waktu masuk");
            col.setPrefWidth(150);
            col.setCellValueFactory(new FormattedDateValueFactory<OrderModel>("waktu", "dd-MM-yyyy HH:mm"));
            tbvorder.getColumns().addAll(col);
            col = new TableColumn("estimasi selesai");
            col.setPrefWidth(150);
            col.setCellValueFactory(new FormattedDateValueFactory<OrderModel>("selesai", "dd-MM-yyyy HH:mm"));
            tbvorder.getColumns().addAll(col);
            col = new TableColumn("id");
            col.setPrefWidth(60);
            col.setCellValueFactory(new PropertyValueFactory<OrderModel, String>("idpelanggan"));
            tbvorder.getColumns().addAll(col);
            col = new TableColumn("pelanggan");
            col.setPrefWidth(120);
            col.setCellValueFactory(new PropertyValueFactory<OrderModel, String>("nama"));
            tbvorder.getColumns().addAll(col);
            col = new TableColumn("status");
            col.setPrefWidth(80);
            col.setCellValueFactory(new PropertyValueFactory<OrderModel, String>("status"));
            tbvorder.getColumns().addAll(col);
            col = new TableColumn("total");
            col.setPrefWidth(90);
            col.setCellValueFactory(new FormattedDouble<OrderModel>("total", "#,###,##0"));
            tbvorder.getColumns().addAll(col);
            tbvorder.setItems(data);
        } else {
            Tema.alert(Alert.AlertType.ERROR, "Data kosong", ButtonType.OK).showAndWait();
            tbvorder.getScene().getWindow().hide();
        }
    }

    public void showdetil() {
        OrderModel o = tbvorder.getSelectionModel().getSelectedItem();
        tbvdetil.getColumns().clear();
        TableColumn col = new TableColumn("kode");
        col.setPrefWidth(70);
        col.setCellValueFactory(new PropertyValueFactory<OrderdetilModel, String>("kodelayanan"));
        tbvdetil.getColumns().addAll(col);
        col = new TableColumn("layanan");
        col.setPrefWidth(210);
        col.setCellValueFactory(new PropertyValueFactory<OrderdetilModel, String>("namalayanan"));
        tbvdetil.getColumns().addAll(col);
        col = new TableColumn("jumlah");
        col.setPrefWidth(70);
        col.setCellValueFactory(new PropertyValueFactory<OrderdetilModel, String>("jumlah"));
        tbvdetil.getColumns().addAll(col);
        col = new TableColumn("satuan");
        col.setPrefWidth(70);
        col.setCellValueFactory(new PropertyValueFactory<OrderdetilModel, String>("satuan"));
        tbvdetil.getColumns().addAll(col);
        col = new TableColumn("tarif");
        col.setPrefWidth(110);
        col.setCellValueFactory(new FormattedDouble<OrderdetilModel>("tarif", "#,###,##0"));
        tbvdetil.getColumns().addAll(col);
        col = new TableColumn("subtotal");
        col.setPrefWidth(130);
        col.setCellValueFactory(new FormattedDouble<OrderdetilModel>("subtotal", "#,###,##0"));
        tbvdetil.getColumns().addAll(col);

        if (o == null) {
            tbvdetil.getItems().clear();
            txttotal.setText("");
            return;
        }
        ObservableList<OrderdetilModel> data = FXMLDocumentController.dtorderdetil.Load(o.getNoorder());
        if (data != null) {
            tbvdetil.setItems(data);
            txttotal.setText(rp.format(o.getTotal()));
        }
    }

    private void cari() {
        String key = txtsearch.getText();
        if (!key.isEmpty()) {
            tampilkanData(FXMLDocumentController.dtorder.CariOrder(key));
        } else {
            showdata();
        }
        tbvorder.getSelectionModel().selectFirst();
        showdetil();
    }

    @FXML
    private void cariData(KeyEvent event) {
        cari();
    }

    @FXML
    private void btnsearchclick(ActionEvent event) {
        cari();
    }

    // muat ulang tabel lalu pilih lagi order yang sama
    private void muatUlang(String noorder) {
        cari();
        for (OrderModel o : tbvorder.getItems()) {
            if (o.getNoorder().equals(noorder)) {
                tbvorder.getSelectionModel().select(o);
                break;
            }
        }
    }

    private void ubahStatus(String dari, String ke) {
        OrderModel o = tbvorder.getSelectionModel().getSelectedItem();
        if (o == null) {
            Tema.alert(Alert.AlertType.WARNING, "Pilih dulu ordernya", ButtonType.OK).showAndWait();
            return;
        }
        if (!o.getStatus().equals(dari)) {
            Tema.alert(Alert.AlertType.WARNING,
                    "Status order saat ini \"" + o.getStatus() + "\"; hanya order berstatus \"" + dari + "\" yang bisa ditandai " + ke,
                    ButtonType.OK).showAndWait();
            return;
        }
        if (FXMLDocumentController.dtorder.updateStatus(o.getNoorder(), ke)) {
            muatUlang(o.getNoorder());
        } else {
            Tema.alert(Alert.AlertType.ERROR, "Status gagal diubah", ButtonType.OK).showAndWait();
        }
    }

    @FXML
    private void btnselesaiclick(ActionEvent event) {
        ubahStatus("Proses", "Selesai");
    }

    @FXML
    private void btnambilclick(ActionEvent event) {
        ubahStatus("Selesai", "Diambil");
    }

    @FXML
    private void btndeleteclick(ActionEvent event) {
        OrderModel o = tbvorder.getSelectionModel().getSelectedItem();
        if (o == null) {
            Tema.alert(Alert.AlertType.WARNING, "Pilih dulu order yang ingin dihapus", ButtonType.OK).showAndWait();
            return;
        }
        // seperti pembatalan transaksi di project penjualan: perlu password manager
        TextInputDialog tx = new TextInputDialog();
        Tema.gaya(tx);
        tx.setHeaderText(null);
        tx.setGraphic(null);
        tx.setTitle("Input Password Manager");
        tx.setContentText("Masukkan Password Manager:");
        Optional<String> hasil = tx.showAndWait();
        if (!hasil.isPresent()) {
            return;
        }
        if (!hasil.get().equals("456")) {
            Tema.alert(Alert.AlertType.ERROR, "Password salah", ButtonType.OK).showAndWait();
            return;
        }
        Alert a = Tema.alert(Alert.AlertType.CONFIRMATION, "Order " + o.getNoorder() + " akan dihapus?", ButtonType.YES, ButtonType.NO);
        a.showAndWait();
        if (a.getResult() == ButtonType.YES) {
            if (FXMLDocumentController.dtorder.delete(o.getNoorder())) {
                Tema.alert(Alert.AlertType.INFORMATION, "Order berhasil dihapus", ButtonType.OK).showAndWait();
            } else {
                Tema.alert(Alert.AlertType.ERROR, "Order gagal dihapus", ButtonType.OK).showAndWait();
            }
            cari();
        }
    }

}
