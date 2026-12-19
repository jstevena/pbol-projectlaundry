package projectlaundry;

import java.sql.Timestamp;

public class OrderModel {
    private String noorder, idpelanggan, nama, status;
    private Timestamp waktu, selesai;
    private double total;

    public String getNoorder() { return noorder; }
    public void setNoorder(String noorder) { this.noorder = noorder; }

    public String getIdpelanggan() { return idpelanggan; }
    public void setIdpelanggan(String idpelanggan) { this.idpelanggan = idpelanggan; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    // Proses / Selesai / Diambil
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getWaktu() { return waktu; }
    public void setWaktu(Timestamp waktu) { this.waktu = waktu; }

    // estimasi selesai = waktu order + estimasi terlama dari layanan yang dipilih
    public Timestamp getSelesai() { return selesai; }
    public void setSelesai(Timestamp selesai) { this.selesai = selesai; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
}
