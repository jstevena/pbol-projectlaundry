package projectlaundry;

import java.sql.ResultSet;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class DBPelanggan {
    private PelangganModel dt = new PelangganModel();
    public PelangganModel getPelangganModel() { return dt; }
    public void setPelangganModel(PelangganModel s) { dt = s; }

    // total belanja dihitung dari order, jadi selalu cocok dengan transaksi
    private static final String SELECT_DASAR =
        "select p.idpelanggan, p.nama, p.alamat, p.telp, coalesce(sum(d.jumlah*d.tarif),0) as total "
      + "from pelanggan p "
      + "left join orderlaundry o on o.idpelanggan = p.idpelanggan "
      + "left join orderdetil d on d.noorder = o.noorder ";
    private static final String GROUP_ORDER =
        "group by p.idpelanggan, p.nama, p.alamat, p.telp order by p.idpelanggan";

    private PelangganModel baca(ResultSet rs) throws Exception {
        PelangganModel d = new PelangganModel();
        d.setIdpelanggan(rs.getString("idpelanggan"));
        d.setNama(rs.getString("nama"));
        d.setAlamat(rs.getString("alamat"));
        d.setTelp(rs.getString("telp"));
        double total = rs.getDouble("total");
        d.setTotal(total);
        if (total >= 500000) d.setStatus("gold");
        else if (total >= 200000) d.setStatus("silver");
        else d.setStatus("reguler");
        return d;
    }

    public ObservableList<PelangganModel> Load() {
        Koneksi con = new Koneksi();
        try {
            ObservableList<PelangganModel> tableData = FXCollections.observableArrayList();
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

    // cari berdasarkan id atau nama
    public ObservableList<PelangganModel> CariPelanggan(String kode, String nama) {
        Koneksi con = new Koneksi();
        try {
            ObservableList<PelangganModel> tableData = FXCollections.observableArrayList();
            con.bukaKoneksi();
            con.preparedStatement = con.dbKoneksi.prepareStatement(
                SELECT_DASAR + "where p.idpelanggan like ? or p.nama like ? " + GROUP_ORDER);
            con.preparedStatement.setString(1, kode + "%");
            con.preparedStatement.setString(2, nama + "%");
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

    public int validasi(String nomor) {
        int val = 0;
        Koneksi con = new Koneksi();
        try {
            con.bukaKoneksi();
            con.preparedStatement = con.dbKoneksi.prepareStatement(
                "select count(*) as jml from pelanggan where idpelanggan = ?");
            con.preparedStatement.setString(1, nomor);
            ResultSet rs = con.preparedStatement.executeQuery();
            while (rs.next()) val = rs.getInt("jml");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            con.tutupKoneksi();
        }
        return val;
    }

    public boolean insert() {
        boolean berhasil = false;
        Koneksi con = new Koneksi();
        try {
            con.bukaKoneksi();
            con.preparedStatement = con.dbKoneksi.prepareStatement(
                "insert into pelanggan (idpelanggan, nama, alamat, telp) values (?,?,?,?)");
            con.preparedStatement.setString(1, getPelangganModel().getIdpelanggan());
            con.preparedStatement.setString(2, getPelangganModel().getNama());
            con.preparedStatement.setString(3, getPelangganModel().getAlamat());
            con.preparedStatement.setString(4, getPelangganModel().getTelp());
            con.preparedStatement.executeUpdate();
            berhasil = true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            con.tutupKoneksi();
        }
        return berhasil;
    }

    public boolean update() {
        boolean berhasil = false;
        Koneksi con = new Koneksi();
        try {
            con.bukaKoneksi();
            con.preparedStatement = con.dbKoneksi.prepareStatement(
                "update pelanggan set nama = ?, alamat = ?, telp = ? where idpelanggan = ?");
            con.preparedStatement.setString(1, getPelangganModel().getNama());
            con.preparedStatement.setString(2, getPelangganModel().getAlamat());
            con.preparedStatement.setString(3, getPelangganModel().getTelp());
            con.preparedStatement.setString(4, getPelangganModel().getIdpelanggan());
            con.preparedStatement.executeUpdate();
            berhasil = true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            con.tutupKoneksi();
        }
        return berhasil;
    }

    public boolean delete(String nomor) {
        boolean berhasil = false;
        Koneksi con = new Koneksi();
        try {
            con.bukaKoneksi();
            con.preparedStatement = con.dbKoneksi.prepareStatement(
                "delete from pelanggan where idpelanggan = ?");
            con.preparedStatement.setString(1, nomor);
            con.preparedStatement.executeUpdate();
            berhasil = true;   // gagal (false) kalau pelanggan sudah punya order, karena foreign key
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            con.tutupKoneksi();
        }
        return berhasil;
    }
}
