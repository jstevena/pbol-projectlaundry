package projectlaundry;

import java.sql.ResultSet;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class DBOrderdetil {

    // detail satu order; tarif diambil dari orderdetil (tarif saat order dibuat), bukan dari katalog
    public ObservableList<OrderdetilModel> Load(String noorder) {
        Koneksi con = new Koneksi();
        try {
            ObservableList<OrderdetilModel> tableData = FXCollections.observableArrayList();
            con.bukaKoneksi();
            con.preparedStatement = con.dbKoneksi.prepareStatement(
                "select d.noorder, d.kodelayanan, l.namalayanan, l.satuan, d.jumlah, d.tarif "
              + "from orderdetil d join layanan l on l.kodelayanan = d.kodelayanan "
              + "where d.noorder = ? order by d.kodelayanan");
            con.preparedStatement.setString(1, noorder);
            ResultSet rs = con.preparedStatement.executeQuery();
            while (rs.next()) {
                OrderdetilModel d = new OrderdetilModel();
                d.setNoorder(rs.getString("noorder"));
                d.setKodelayanan(rs.getString("kodelayanan"));
                d.setNamalayanan(rs.getString("namalayanan"));
                d.setSatuan(rs.getString("satuan"));
                d.setJumlah(rs.getDouble("jumlah"));
                d.setTarif(rs.getDouble("tarif"));
                tableData.add(d);
            }
            return tableData;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            con.tutupKoneksi();
        }
    }
}
