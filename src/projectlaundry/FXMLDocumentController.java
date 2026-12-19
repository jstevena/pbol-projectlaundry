package projectlaundry;

import java.io.IOException;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ResourceBundle;
import java.util.Timer;
import java.util.TimerTask;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 *
 * @author LIKMI
 */
public class FXMLDocumentController implements Initializable {

    public static DBLayanan dtlayanan = new DBLayanan();
    public static DBPelanggan dtpelanggan = new DBPelanggan();
    public static DBOrder dtorder = new DBOrder();
    public static DBOrderdetil dtorderdetil = new DBOrderdetil();

    @FXML
    private AnchorPane pnlutama;
    @FXML
    private StackPane pnlkonten;
    @FXML
    private AnchorPane pnlberanda;
    @FXML
    private AnchorPane kartukatalog;
    @FXML
    private AnchorPane kartuinput;
    @FXML
    private Button tabberanda;
    @FXML
    private Button tabkatalog;
    @FXML
    private Button tabinputlayanan;
    @FXML
    private Button tabpelanggan;
    @FXML
    private Button taborder;
    @FXML
    private Button taborderbaru;
    @FXML
    private Button tablaporan;
    @FXML
    private Button btnbukakatalog;
    @FXML
    private Button btnberandainput;
    @FXML
    private Button btntema;
    @FXML
    private MenuButton mnuuser;
    @FXML
    private Label lbtotal;
    @FXML
    private Label lbtarif;
    @FXML
    private Label lbestimasi;
    @FXML
    private Label lbwaktu;

    private FXMLLayananController katalogCtrl;
    private Button tabAktif;

    // timer daemon supaya aplikasi bisa tertutup normal saat jendela ditutup
    Timer t = new Timer(true);
    SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy, HH:mm:ss");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        String user = FXMLLoginController.login;
        String nama = user == null ? "-" : user.substring(0, 1).toUpperCase() + user.substring(1);
        mnuuser.setText(nama);
        Label avatar = new Label(nama.substring(0, 1));
        avatar.getStyleClass().add("avatar");
        mnuuser.setGraphic(avatar);
        btntema.setText(Tema.gelap ? "☀" : "☾");

        LoadMenu();
        aktifkan(tabberanda);
        hitungStatistik();

        t.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> {
                    lbwaktu.setText(sdf.format(new java.util.Date()));
                });
            }
        }, 0, 1000);
    }

    // hak akses berdasarkan user yang login (sama seperti project penjualan)
    public void LoadMenu() {
        String user = FXMLLoginController.login;
        boolean admin = "admin".equals(user);
        boolean kasir = "kasir".equals(user);
        boolean manager = "manager".equals(user);

        boolean layanan = admin;
        tabkatalog.setDisable(!layanan);
        tabinputlayanan.setDisable(!layanan);
        tabpelanggan.setDisable(!admin);
        taborder.setDisable(!(admin || kasir));
        taborderbaru.setDisable(!(admin || kasir));
        tablaporan.setDisable(!manager);

        btnbukakatalog.setDisable(!layanan);
        btnberandainput.setDisable(!layanan);
        kartukatalog.setDisable(!layanan);
        kartuinput.setDisable(!layanan);
    }

    // sorot tab yang sedang aktif
    private void aktifkan(Button tab) {
        Button[] semua = {tabberanda, tabkatalog, tabinputlayanan, tabpelanggan, taborder, taborderbaru, tablaporan};
        for (Button b : semua) {
            b.getStyleClass().remove("nav-tab-active");
        }
        tab.getStyleClass().add("nav-tab-active");
        tabAktif = tab;
    }

    private void hitungStatistik() {
        ObservableList<LayananModel> d = dtlayanan.Load();
        if (d == null || d.isEmpty()) {
            lbtotal.setText("0");
            lbtarif.setText("-");
            lbestimasi.setText("-");
            return;
        }
        double minTarif = Double.MAX_VALUE;
        int minJam = Integer.MAX_VALUE;
        for (LayananModel l : d) {
            minTarif = Math.min(minTarif, l.getTarif());
            minJam = Math.min(minJam, l.getEstimasi());
        }
        lbtotal.setText(String.valueOf(d.size()));
        lbtarif.setText(Tema.rp(minTarif));
        lbestimasi.setText(minJam + " jam");
    }

    private void bukaKatalog() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("FXMLLayanan.fxml"));
            Parent halaman = (Parent) loader.load();
            katalogCtrl = (FXMLLayananController) loader.getController();
            pnlkonten.getChildren().setAll(halaman);
            aktifkan(tabkatalog);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // form lain dibuka sebagai dialog di atas halaman yang sedang tampil
    private void bukaDialog(String fxml, String judul, Button tab) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Parent root = (Parent) loader.load();
            Button sebelumnya = tabAktif;
            aktifkan(tab);
            Tema.dialog(root, pnlutama, judul);
            aktifkan(sebelumnya);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void tabberandaKlik(ActionEvent event) {
        pnlkonten.getChildren().setAll(pnlberanda);
        aktifkan(tabberanda);
        hitungStatistik();
    }

    @FXML
    private void tabkatalogKlik(ActionEvent event) {
        bukaKatalog();
    }

    @FXML
    private void tabinputlayananKlik(ActionEvent event) {
        bukaKatalog();                  // katalog tampil di belakang dialog
        aktifkan(tabinputlayanan);
        if (katalogCtrl != null) {
            katalogCtrl.tambahBaru();
        }
        aktifkan(tabkatalog);
    }

    @FXML
    private void tabpelangganKlik(ActionEvent event) {
        bukaDialog("FXMLPelanggan.fxml", "Data Pelanggan", tabpelanggan);
    }

    @FXML
    private void taborderKlik(ActionEvent event) {
        bukaDialog("FXMLOrder.fxml", "Data Order", taborder);
    }

    @FXML
    private void taborderbaruKlik(ActionEvent event) {
        bukaDialog("FXMLInputOrder.fxml", "Input Order", taborderbaru);
    }

    @FXML
    private void tablaporanKlik(ActionEvent event) {
        dtorder.print();
    }

    // kartu "Display Data" / "Input Data" di Beranda
    @FXML
    private void kartukatalogKlik(MouseEvent event) {
        bukaKatalog();
    }

    @FXML
    private void kartuinputKlik(MouseEvent event) {
        tabinputlayananKlik(null);
    }

    @FXML
    private void temaKlik(ActionEvent event) {
        Tema.gelap = !Tema.gelap;
        Tema.terapkan(pnlutama);
        btntema.setText(Tema.gelap ? "☀" : "☾");
    }

    @FXML
    private void Logoutklik(ActionEvent event) {
        FXMLLoginController.login = null;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("FXMLLogin.fxml"));
            Parent root = (Parent) loader.load();
            Tema.terapkan(root);
            Stage stg = new Stage();
            stg.setTitle("Login - Laundry");
            stg.setResizable(false);
            stg.setScene(new Scene(root));
            stg.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
        ((Stage) pnlutama.getScene().getWindow()).close();
    }

}
