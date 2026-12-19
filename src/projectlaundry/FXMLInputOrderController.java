package projectlaundry;

import java.io.IOException;
import java.net.URL;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author LIKMI
 */
public class FXMLInputOrderController implements Initializable {

    @FXML
    private TextField txtnoorder;
    @FXML
    private TextField txtwaktu;
    @FXML
    private TableView<PelangganModel> tbvpelanggan;
    @FXML
    private TableView<LayananModel> tbvlayanan;
    @FXML
    private TextField txtidpelanggan;
    @FXML
    private Button btnpelangganbaru;
    @FXML
    private TextField txtkodelayanan;
    @FXML
    private TextField txtqty;
    @FXML
    private Label lbsatuan;
    @FXML
    private Button btntambah;
    @FXML
    private Button btnhapus;
    @FXML
    private TableView<OrderdetilModel> tbvdetil;
    @FXML
    private TextField txtselesai;
    @FXML
    private TextField txttotal;
    @FXML
    private Button btnsimpan;
    @FXML
    private Button btnbatal;

    // keranjang: layanan yang dipilih disimpan di memori dulu, baru ke database saat "Simpan Order"
    private final ObservableList<OrderdetilModel> keranjang = FXCollections.observableArrayList();
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm");
    private final DecimalFormat rp = new DecimalFormat("#,###,##0");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        showdatapelanggan();
        showdatalayanan();
        buatKolomDetil();

        // isian ikut berubah saat baris dipilih lewat mouse maupun keyboard
        tbvpelanggan.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> {
            if (baru != null) {
                txtidpelanggan.setText(baru.getIdpelanggan());
            }
        });
        tbvlayanan.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> {
            if (baru != null) {
                txtkodelayanan.setText(baru.getKodelayanan());
                lbsatuan.setText(baru.getSatuan());
            }
        });
        siapkanOrderBaru();
    }

    public void showdatapelanggan() {
        ObservableList<PelangganModel> data = FXMLDocumentController.dtpelanggan.Load();
        if (data != null) {
            tbvpelanggan.getColumns().clear();
            tbvpelanggan.getItems().clear();
            TableColumn col = new TableColumn("id");
            col.setPrefWidth(70);
            col.setCellValueFactory(new PropertyValueFactory<PelangganModel, String>("idpelanggan"));
            tbvpelanggan.getColumns().addAll(col);
            col = new TableColumn("nama");
            col.setPrefWidth(150);
            col.setCellValueFactory(new PropertyValueFactory<PelangganModel, String>("nama"));
            tbvpelanggan.getColumns().addAll(col);
            col = new TableColumn("status");
            col.setPrefWidth(70);
            col.setCellValueFactory(new PropertyValueFactory<PelangganModel, String>("status"));
            tbvpelanggan.getColumns().addAll(col);
            tbvpelanggan.setItems(data);
        } else {
            Tema.alert(Alert.AlertType.ERROR, "Data pelanggan kosong", ButtonType.OK).showAndWait();
            tbvpelanggan.getScene().getWindow().hide();
        }
    }

    public void showdatalayanan() {
        ObservableList<LayananModel> data = FXMLDocumentController.dtlayanan.Load();
        if (data != null) {
            tbvlayanan.getColumns().clear();
            tbvlayanan.getItems().clear();
            TableColumn col = new TableColumn("kode");
            col.setPrefWidth(55);
            col.setCellValueFactory(new PropertyValueFactory<LayananModel, String>("kodelayanan"));
            tbvlayanan.getColumns().addAll(col);
            col = new TableColumn("layanan");
            col.setPrefWidth(125);
            col.setCellValueFactory(new PropertyValueFactory<LayananModel, String>("namalayanan"));
            tbvlayanan.getColumns().addAll(col);
            col = new TableColumn("satuan");
            col.setPrefWidth(62);
            col.setCellValueFactory(new PropertyValueFactory<LayananModel, String>("satuan"));
            tbvlayanan.getColumns().addAll(col);
            col = new TableColumn("tarif");
            col.setPrefWidth(80);
            col.setCellValueFactory(new FormattedDouble<LayananModel>("tarif", "#,###,##0"));
            tbvlayanan.getColumns().addAll(col);
            col = new TableColumn("jam");
            col.setPrefWidth(45);
            col.setCellValueFactory(new PropertyValueFactory<LayananModel, String>("estimasi"));
            tbvlayanan.getColumns().addAll(col);
            tbvlayanan.setItems(data);
        } else {
            Tema.alert(Alert.AlertType.ERROR, "Data layanan kosong", ButtonType.OK).showAndWait();
            tbvlayanan.getScene().getWindow().hide();
        }
    }

    private void buatKolomDetil() {
        tbvdetil.getColumns().clear();   // buang kolom contoh C1/C2 bawaan FXML
        TableColumn col = new TableColumn("kode");
        col.setPrefWidth(60);
        col.setCellValueFactory(new PropertyValueFactory<OrderdetilModel, String>("kodelayanan"));
        tbvdetil.getColumns().addAll(col);
        col = new TableColumn("layanan");
        col.setPrefWidth(190);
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
        col.setPrefWidth(100);
        col.setCellValueFactory(new FormattedDouble<OrderdetilModel>("tarif", "#,###,##0"));
        tbvdetil.getColumns().addAll(col);
        col = new TableColumn("subtotal");
        col.setPrefWidth(120);
        col.setCellValueFactory(new FormattedDouble<OrderdetilModel>("subtotal", "#,###,##0"));
        tbvdetil.getColumns().addAll(col);
        tbvdetil.setItems(keranjang);
    }

    // nomor order baru + form bersih
    private void siapkanOrderBaru() {
        keranjang.clear();
        txtnoorder.setText(FXMLDocumentController.dtorder.autonum(new SimpleDateFormat("yyyy").format(new java.util.Date())));
        txtwaktu.setText(sdf.format(new java.util.Date()));
        txtidpelanggan.setText("");
        txtkodelayanan.setText("");
        txtqty.setText("");
        lbsatuan.setText("");
        tbvpelanggan.getSelectionModel().clearSelection();
        tbvlayanan.getSelectionModel().clearSelection();
        hitung();
    }

    // total dan estimasi selesai (waktu sekarang + estimasi layanan terlama di keranjang)
    private void hitung() {
        double total = 0;
        int maksJam = 0;
        for (OrderdetilModel d : keranjang) {
            total += d.getSubtotal();
            if (d.getEstimasi() > maksJam) {
                maksJam = d.getEstimasi();
            }
        }
        txttotal.setText(rp.format(total));
        if (keranjang.isEmpty()) {
            txtselesai.setText("-");
        } else {
            txtselesai.setText(sdf.format(new Timestamp(System.currentTimeMillis() + maksJam * 3600000L)));
        }
    }

    @FXML
    private void pelangganbaruklik(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("FXMLInputPelanggan.fxml"));
            Parent root = (Parent) loader.load();
            Tema.dialog(root, btnpelangganbaru, "Input Pelanggan");
        } catch (IOException e) {
            e.printStackTrace();
        }
        showdatapelanggan();
    }

    @FXML
    private void tambahklik(ActionEvent event) {
        LayananModel l = tbvlayanan.getSelectionModel().getSelectedItem();
        if (l == null) {
            Tema.alert(Alert.AlertType.WARNING, "Pilih layanan dulu", ButtonType.OK).showAndWait();
            return;
        }
        double qty;
        try {
            qty = Double.parseDouble(txtqty.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            Tema.alert(Alert.AlertType.WARNING, "Jumlah harus berupa angka", ButtonType.OK).showAndWait();
            txtqty.requestFocus();
            return;
        }
        if (qty <= 0) {
            Tema.alert(Alert.AlertType.WARNING, "Jumlah harus lebih dari 0", ButtonType.OK).showAndWait();
            txtqty.requestFocus();
            return;
        }

        // layanan yang sama dijumlahkan, bukan dibuat baris baru (kode layanan adalah kunci detail)
        for (int i = 0; i < keranjang.size(); i++) {
            OrderdetilModel d = keranjang.get(i);
            if (d.getKodelayanan().equals(l.getKodelayanan())) {
                d.setJumlah(d.getJumlah() + qty);
                keranjang.set(i, d);
                txtqty.setText("");
                hitung();
                return;
            }
        }
        OrderdetilModel d = new OrderdetilModel();
        d.setKodelayanan(l.getKodelayanan());
        d.setNamalayanan(l.getNamalayanan());
        d.setSatuan(l.getSatuan());
        d.setTarif(l.getTarif());          // tarif dikunci saat order dibuat
        d.setEstimasi(l.getEstimasi());
        d.setJumlah(qty);
        keranjang.add(d);
        txtqty.setText("");
        hitung();
    }

    @FXML
    private void hapusklik(ActionEvent event) {
        OrderdetilModel d = tbvdetil.getSelectionModel().getSelectedItem();
        if (d == null) {
            Tema.alert(Alert.AlertType.WARNING, "Pilih dulu baris yang ingin dihapus", ButtonType.OK).showAndWait();
            return;
        }
        keranjang.remove(d);
        hitung();
    }

    @FXML
    private void simpanklik(ActionEvent event) {
        if (txtidpelanggan.getText().isEmpty()) {
            Tema.alert(Alert.AlertType.WARNING, "Pilih pelanggan dulu", ButtonType.OK).showAndWait();
            return;
        }
        if (keranjang.isEmpty()) {
            Tema.alert(Alert.AlertType.WARNING, "Belum ada layanan yang dipilih", ButtonType.OK).showAndWait();
            return;
        }
        int maksJam = 0;
        for (OrderdetilModel d : keranjang) {
            maksJam = Math.max(maksJam, d.getEstimasi());
        }
        long sekarang = System.currentTimeMillis();

        OrderModel n = new OrderModel();
        n.setNoorder(txtnoorder.getText());
        n.setWaktu(new Timestamp(sekarang));
        n.setSelesai(new Timestamp(sekarang + maksJam * 3600000L));
        n.setIdpelanggan(txtidpelanggan.getText());
        n.setStatus("Proses");

        FXMLDocumentController.dtorder.setOrderModel(n);
        FXMLDocumentController.dtorder.setOrderdetilModel(new ArrayList<OrderdetilModel>(keranjang));
        if (FXMLDocumentController.dtorder.saveall()) {
            Tema.alert(Alert.AlertType.INFORMATION,
                    "Order " + n.getNoorder() + " berhasil disimpan\nTotal: Rp " + txttotal.getText()
                    + "\nEstimasi selesai: " + sdf.format(n.getSelesai()), ButtonType.OK).showAndWait();
            siapkanOrderBaru();
            showdatapelanggan();   // status/total belanja pelanggan ikut diperbarui
        } else {
            Tema.alert(Alert.AlertType.ERROR, "Order gagal disimpan", ButtonType.OK).showAndWait();
            txtnoorder.setText(FXMLDocumentController.dtorder.autonum(new SimpleDateFormat("yyyy").format(new java.util.Date())));
        }
    }

    @FXML
    private void batalklik(ActionEvent event) {
        siapkanOrderBaru();
    }

}
