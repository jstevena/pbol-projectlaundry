package projectlaundry;

public class PelangganModel {
    private String idpelanggan, nama, alamat, telp, status;
    private double total;   // total belanja, dihitung dari tabel order (bukan diketik manual)

    public String getIdpelanggan() { return idpelanggan; }
    public void setIdpelanggan(String idpelanggan) { this.idpelanggan = idpelanggan; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    public String getTelp() { return telp; }
    public void setTelp(String telp) { this.telp = telp; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    // gold / silver / reguler, ditentukan dari total belanja
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
