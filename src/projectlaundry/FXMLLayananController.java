package projectlaundry;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.shape.Circle;

/**
 * FXML Controller class
 *
 * @author LIKMI
 */
public class FXMLLayananController implements Initializable {

    @FXML
    private Button btndelete;
    @FXML
    private Button btnupdate;
    @FXML
    private Button btninsert;
    @FXML
    private Button btnlast;
    @FXML
    private Button btnfirst;
    @FXML
    private Button btnnext;
    @FXML
    private Button btnprev;
    @FXML
    private Button btnsearch;
    @FXML
    private TableView<LayananModel> tbvlayanan;
    @FXML
    private ImageView imglayanan;
    @FXML
    private TextField txtsearch;
    // kartu detail di sisi kanan
    @FXML
    private Label lbnama;
    @FXML
    private Label lbkode;
    @FXML
    private Label lbharga;
    @FXML
    private Label lbunit;
    @FXML
    private Label lbsatuan;
    @FXML
    private Label lbestimasi;
    @FXML
    private Label lbbadge;
    @FXML
    private Circle ring1;
    @FXML
    private Circle ring2;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        showdata();
        tbvlayanan.getSelectionModel().selectFirst();
        // detail dan gambar ikut berganti saat baris dipilih lewat mouse, tombol, maupun keyboard
        tbvlayanan.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> showgambar());
        showgambar();
    }

    public void showdata() {
        ObservableList<LayananModel> data = FXMLDocumentController.dtlayanan.Load();
        tampilkanData(data);
    }

    // kolom dibuat satu kali di sini, dipakai bareng oleh showdata() dan cari()
    private void tampilkanData(ObservableList<LayananModel> data) {
        if (data != null) {
            tbvlayanan.getColumns().clear();
            tbvlayanan.getItems().clear();

            TableColumn<LayananModel, String> col = new TableColumn<LayananModel, String>("KODE");
            col.setPrefWidth(90);
            col.getStyleClass().add("kolom-kode");
            col.setCellValueFactory(new PropertyValueFactory<LayananModel, String>("kodelayanan"));
            tbvlayanan.getColumns().add(col);

            col = new TableColumn<LayananModel, String>("NAMA LAYANAN");
            col.setPrefWidth(260);
            col.getStyleClass().add("kolom-tebal");
            col.setCellValueFactory(new PropertyValueFactory<LayananModel, String>("namalayanan"));
            tbvlayanan.getColumns().add(col);

            col = new TableColumn<LayananModel, String>("SATUAN");
            col.setPrefWidth(100);
            col.setCellValueFactory(new PropertyValueFactory<LayananModel, String>("satuan"));
            tbvlayanan.getColumns().add(col);

            col = new TableColumn<LayananModel, String>("TARIF");
            col.setPrefWidth(130);
            col.getStyleClass().add("kolom-kanan");
            col.setStyle("-fx-alignment: CENTER-RIGHT;");
            col.setCellValueFactory(c -> new SimpleStringProperty(Tema.rp(c.getValue().getTarif())));
            tbvlayanan.getColumns().add(col);

            col = new TableColumn<LayananModel, String>("ESTIMASI");
            col.setPrefWidth(114);
            col.getStyleClass().add("kolom-kanan");
            col.setStyle("-fx-alignment: CENTER-RIGHT;");
            col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstimasi() + " jam"));
            tbvlayanan.getColumns().add(col);

            tbvlayanan.setItems(data);
        } else {
            // halaman ini tertanam di jendela utama, jadi jangan menyembunyikan jendelanya
            Tema.alert(Alert.AlertType.ERROR, "Data kosong / database tidak bisa dibuka", ButtonType.OK).showAndWait();
        }
    }

    // Search Data: cari berdasarkan kodelayanan atau namalayanan
    private void cari() {
        String key = txtsearch.getText();
        if (!key.isEmpty()) {
            ObservableList<LayananModel> data = FXMLDocumentController.dtlayanan.CariLayanan(key, key);
            tampilkanData(data);
        } else {
            showdata();
        }
        tbvlayanan.getSelectionModel().selectFirst();
        showgambar();
    }

    @FXML
    private void cariData(KeyEvent event) {
        cari();
    }

    @FXML
    private void btnsearchclick(ActionEvent event) {
        cari();
    }

    // mengisi kartu detail dan gambar sesuai baris yang dipilih
    @FXML
    public void showgambar() {
        LayananModel s = tbvlayanan.getSelectionModel().getSelectedItem();
        if (s == null) {
            lbnama.setText("-");
            lbkode.setText("Kode -");
            lbharga.setText("Rp 0");
            lbunit.setText("/ -");
            lbsatuan.setText("-");
            lbestimasi.setText("-");
            lbbadge.setVisible(false);
            imglayanan.setImage(null);
            ring1.setVisible(true);
            ring2.setVisible(true);
            return;
        }
        lbnama.setText(s.getNamalayanan());
        lbkode.setText("Kode " + s.getKodelayanan());
        lbharga.setText(Tema.rp(s.getTarif()));
        lbunit.setText("/ " + s.getSatuan());
        lbsatuan.setText(s.getSatuan());
        lbestimasi.setText(s.getEstimasi() + " jam");
        lbbadge.setVisible(s.getEstimasi() <= 12);   // layanan <= 12 jam dianggap Express

        Image gambar = null;
        if (s.getGambar() != null && !s.getGambar().isEmpty()) {
            File f = new File(s.getGambar());
            if (f.exists()) {
                gambar = new Image(f.toURI().toString());
            }
        }
        imglayanan.setImage(gambar);
        // lingkaran hiasan hanya tampil kalau layanan belum punya gambar
        ring1.setVisible(gambar == null);
        ring2.setVisible(gambar == null);
    }

    @FXML
    private void btndeleteclick(ActionEvent event) {
        LayananModel s = tbvlayanan.getSelectionModel().getSelectedItem();
        if (s == null) {
            Tema.alert(Alert.AlertType.WARNING, "Pilih dulu data yang ingin dihapus", ButtonType.OK).showAndWait();
            return;
        }
        Alert a = Tema.alert(Alert.AlertType.CONFIRMATION, "Mau dihapus?", ButtonType.YES, ButtonType.NO);
        a.showAndWait();
        if (a.getResult() == ButtonType.YES) {
            if (FXMLDocumentController.dtlayanan.delete(s.getKodelayanan())) {
                Alert b = Tema.alert(Alert.AlertType.INFORMATION, "Data berhasil dihapus", ButtonType.OK);
                b.showAndWait();
            } else {
                Alert b = Tema.alert(Alert.AlertType.ERROR, "Data gagal dihapus", ButtonType.OK);
                b.showAndWait();
            }
            showdata();
            btnfirstclick(event);
        }
    }

    @FXML
    private void btnupdateclick(ActionEvent event) {
        LayananModel s = tbvlayanan.getSelectionModel().getSelectedItem();
        if (s == null) {
            Tema.alert(Alert.AlertType.WARNING, "Pilih dulu data yang ingin diubah", ButtonType.OK).showAndWait();
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("FXMLInputLayanan.fxml"));
            Parent root = (Parent) loader.load();
            FXMLInputLayananController isidt = (FXMLInputLayananController) loader.getController();
            isidt.execute(s);
            Tema.dialog(root, tbvlayanan);
        } catch (IOException e) {
            e.printStackTrace();
        }
        showdata();
        btnfirstclick(event);
    }

    @FXML
    private void btninsertclick(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("FXMLInputLayanan.fxml"));
            Parent root = (Parent) loader.load();
            Tema.dialog(root, tbvlayanan);
        } catch (IOException e) {
            e.printStackTrace();
        }
        showdata();
        btnfirstclick(event);
    }

    // dipanggil dari menu utama (tab "Input Layanan")
    public void tambahBaru() {
        btninsertclick(null);
    }

    @FXML
    private void btnprevclick(ActionEvent event) {
        tbvlayanan.getSelectionModel().selectAboveCell();
        showgambar();
        tbvlayanan.requestFocus();
    }

    @FXML
    private void btnnextclick(ActionEvent event) {
        tbvlayanan.getSelectionModel().selectBelowCell();
        showgambar();
        tbvlayanan.requestFocus();
    }

    @FXML
    private void btnfirstclick(ActionEvent event) {
        tbvlayanan.getSelectionModel().selectFirst();
        showgambar();
        tbvlayanan.requestFocus();
    }

    @FXML
    private void btnlastclick(ActionEvent event) {
        tbvlayanan.getSelectionModel().selectLast();
        showgambar();
        tbvlayanan.requestFocus();
    }

}
