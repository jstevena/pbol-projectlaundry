package projectlaundry;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

public class DBOrder {
    private OrderModel dt = new OrderModel();
    private List<OrderdetilModel> dt2 = new ArrayList<OrderdetilModel>();

    public OrderModel getOrderModel() { return dt; }
    public void setOrderModel(OrderModel s) { dt = s; }

    public List<OrderdetilModel> getOrderdetilModel() { return dt2; }
    public void setOrderdetilModel(List<OrderdetilModel> d) { dt2 = d; }

    private static final String SELECT_DASAR =
        "select o.noorder, o.waktu, o.selesai, o.idpelanggan, p.nama, o.status, "
      + "coalesce(sum(d.jumlah*d.tarif),0) as total "
      + "from orderlaundry o join pelanggan p on p.idpelanggan = o.idpelanggan "
      + "left join orderdetil d on d.noorder = o.noorder ";
    private static final String GROUP_ORDER =
        "group by o.noorder, o.waktu, o.selesai, o.idpelanggan, p.nama, o.status order by o.noorder desc";

    private OrderModel baca(ResultSet rs) throws Exception {
        OrderModel d = new OrderModel();
        d.setNoorder(rs.getString("noorder"));
        d.setWaktu(rs.getTimestamp("waktu"));
        d.setSelesai(rs.getTimestamp("selesai"));
        d.setIdpelanggan(rs.getString("idpelanggan"));
        d.setNama(rs.getString("nama"));
        d.setStatus(rs.getString("status"));
        d.setTotal(rs.getDouble("total"));
        return d;
    }

    public ObservableList<OrderModel> Load() {
        Koneksi con = new Koneksi();
        try {
            ObservableList<OrderModel> tableData = FXCollections.observableArrayList();
            con.bukaKoneksi();
            con.preparedStatement = con.dbKoneksi.prepareStatement(SELECT_DASAR + GROUP_ORDER);
            ResultSet rs = con.preparedStatement.executeQuery();
            while (rs.next()) tableData.add(baca(rs));
            return tableData;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            con.tutupKoneksi();
        }
    }

    // cari berdasarkan no order atau nama pelanggan
    public ObservableList<OrderModel> CariOrder(String key) {
        Koneksi con = new Koneksi();
        try {
            ObservableList<OrderModel> tableData = FXCollections.observableArrayList();
            con.bukaKoneksi();
            con.preparedStatement = con.dbKoneksi.prepareStatement(
                SELECT_DASAR + "where o.noorder like ? or p.nama like ? " + GROUP_ORDER);
            con.preparedStatement.setString(1, key + "%");
            con.preparedStatement.setString(2, "%" + key + "%");
            ResultSet rs = con.preparedStatement.executeQuery();
            while (rs.next()) tableData.add(baca(rs));
            return tableData;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            con.tutupKoneksi();
        }
    }

    // nomor order otomatis: tahun + 3 digit urut, mis. 2026001
    public String autonum(String tahun) {
        String hasil = tahun + "001";
        Koneksi con = new Koneksi();
        try {
            con.bukaKoneksi();
            con.preparedStatement = con.dbKoneksi.prepareStatement(
                "select max(noorder) as n from orderlaundry where noorder like ?");
            con.preparedStatement.setString(1, tahun + "%");
            ResultSet rs = con.preparedStatement.executeQuery();
            if (rs.next() && rs.getString("n") != null) {
                int urut = Integer.parseInt(rs.getString("n").substring(tahun.length())) + 1;
                hasil = tahun + String.format("%03d", urut);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            con.tutupKoneksi();
        }
        return hasil;
    }

    // simpan header + semua detail dalam satu transaksi: kalau satu gagal, semuanya dibatalkan
    public boolean saveall() {
        boolean berhasil = false;
        Koneksi con = new Koneksi();
        try {
            con.bukaKoneksi();
            con.dbKoneksi.setAutoCommit(false);
            con.preparedStatement = con.dbKoneksi.prepareStatement(
                "insert into orderlaundry (noorder, waktu, selesai, idpelanggan, status) values (?,?,?,?,?)");
            con.preparedStatement.setString(1, getOrderModel().getNoorder());
            con.preparedStatement.setTimestamp(2, getOrderModel().getWaktu());
            con.preparedStatement.setTimestamp(3, getOrderModel().getSelesai());
            con.preparedStatement.setString(4, getOrderModel().getIdpelanggan());
            con.preparedStatement.setString(5, getOrderModel().getStatus());
            con.preparedStatement.executeUpdate();
            con.preparedStatement.close();

            con.preparedStatement = con.dbKoneksi.prepareStatement(
                "insert into orderdetil (noorder, kodelayanan, jumlah, tarif) values (?,?,?,?)");
            for (OrderdetilModel sm : dt2) {
                con.preparedStatement.setString(1, getOrderModel().getNoorder());
                con.preparedStatement.setString(2, sm.getKodelayanan());
                con.preparedStatement.setDouble(3, sm.getJumlah());
                con.preparedStatement.setDouble(4, sm.getTarif());
                con.preparedStatement.executeUpdate();
            }
            con.dbKoneksi.commit();
            berhasil = true;
        } catch (Exception e) {
            e.printStackTrace();
            try { if (con.dbKoneksi != null) con.dbKoneksi.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
        } finally {
            con.tutupKoneksi();
        }
        return berhasil;
    }

    // Proses -> Selesai -> Diambil
    public boolean updateStatus(String noorder, String status) {
        boolean berhasil = false;
        Koneksi con = new Koneksi();
        try {
            con.bukaKoneksi();
            con.preparedStatement = con.dbKoneksi.prepareStatement(
                "update orderlaundry set status = ? where noorder = ?");
            con.preparedStatement.setString(1, status);
            con.preparedStatement.setString(2, noorder);
            con.preparedStatement.executeUpdate();
            berhasil = true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            con.tutupKoneksi();
        }
        return berhasil;
    }

    // hapus detail dulu lalu header, dalam satu transaksi
    public boolean delete(String noorder) {
        boolean berhasil = false;
        Koneksi con = new Koneksi();
        try {
            con.bukaKoneksi();
            con.dbKoneksi.setAutoCommit(false);
            con.preparedStatement = con.dbKoneksi.prepareStatement("delete from orderdetil where noorder = ?");
            con.preparedStatement.setString(1, noorder);
            con.preparedStatement.executeUpdate();
            con.preparedStatement.close();
            con.preparedStatement = con.dbKoneksi.prepareStatement("delete from orderlaundry where noorder = ?");
            con.preparedStatement.setString(1, noorder);
            con.preparedStatement.executeUpdate();
            con.dbKoneksi.commit();
            berhasil = true;
        } catch (Exception e) {
            e.printStackTrace();
            try { if (con.dbKoneksi != null) con.dbKoneksi.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
        } finally {
            con.tutupKoneksi();
        }
        return berhasil;
    }

    // laporan JasperReports; file .jrxml dikompilasi saat dijalankan, jadi tidak perlu file .jasper
    public void print() {
        Koneksi con = new Koneksi();
        try {
            con.bukaKoneksi();
            JasperReport report = JasperCompileManager.compileReport("./src/projectlaundry/reportOrder.jrxml");
            Map<String, Object> map = new HashMap<String, Object>();
            JasperPrint jasperPrint = JasperFillManager.fillReport(report, map, con.dbKoneksi);
            JasperViewer.viewReport(jasperPrint, false);
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            con.tutupKoneksi();
        }
    }
}
