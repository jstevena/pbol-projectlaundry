package projectlaundry;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * Pengatur tampilan: memasang style.css, mode terang/gelap, jendela dialog,
 * dan format rupiah (titik sebagai pemisah ribuan).
 */
public class Tema {

    public static boolean gelap = false;

    private static final DecimalFormat RP =
            new DecimalFormat("#,##0", new DecimalFormatSymbols(new Locale("id", "ID")));

    public static String angka(double v) {
        return RP.format(v);
    }

    public static String rp(double v) {
        return "Rp " + RP.format(v);
    }

    // pasang stylesheet dan mode terang/gelap pada root sebuah Scene
    public static void terapkan(Parent root) {
        String css = Tema.class.getResource("style.css").toExternalForm();
        if (!root.getStylesheets().contains(css)) {
            root.getStylesheets().add(css);
        }
        root.getStyleClass().remove("dark");
        if (gelap) {
            root.getStyleClass().add("dark");
        }
    }

    // Alert bertema; dipakai sebagai pengganti "new Alert(...)"
    public static Alert alert(Alert.AlertType tipe, String pesan, ButtonType... tombol) {
        Alert a = new Alert(tipe, pesan, tombol);
        a.setHeaderText(null);
        gaya(a);
        return a;
    }

    // pasang tema pada dialog bawaan JavaFX (Alert, TextInputDialog, dst.)
    public static void gaya(Dialog<?> d) {
        terapkan(d.getDialogPane());
    }

    public static void dialog(Parent root, Node pemilik) {
        dialog(root, pemilik, null);
    }

    // buka form sebagai dialog modal; jendela di belakangnya diredupkan.
    // root dengan styleClass "dialog" tampil bulat tanpa title bar.
    public static void dialog(Parent root, Node pemilik, String judul) {
        terapkan(root);
        Stage stg = new Stage();
        stg.initOwner(pemilik.getScene().getWindow());
        stg.initModality(Modality.APPLICATION_MODAL);
        stg.setResizable(false);
        if (judul != null) {
            stg.setTitle(judul);
        }
        Scene sc = new Scene(root);
        if (root.getStyleClass().contains("dialog")) {
            stg.initStyle(StageStyle.TRANSPARENT);
            sc.setFill(Color.TRANSPARENT);
        }
        stg.setScene(sc);
        Parent rootPemilik = pemilik.getScene().getRoot();
        rootPemilik.setEffect(new ColorAdjust(0, 0, -0.3, 0));
        try {
            stg.showAndWait();
        } finally {
            rootPemilik.setEffect(null);
        }
    }
}
