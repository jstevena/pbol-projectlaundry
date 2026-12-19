package projectlaundry;

public class OrderdetilModel {
    private String noorder, kodelayanan, namalayanan, satuan;
    private double jumlah, tarif;
    private int estimasi;   // jam, hanya dipakai di form input untuk menghitung estimasi selesai

    public String getNoorder() { return noorder; }
    public void setNoorder(String noorder) { this.noorder = noorder; }

    public String getKodelayanan() { return kodelayanan; }
    public void setKodelayanan(String kodelayanan) { this.kodelayanan = kodelayanan; }

    public String getNamalayanan() { return namalayanan; }
    public void setNamalayanan(String namalayanan) { this.namalayanan = namalayanan; }

    public String getSatuan() { return satuan; }
    public void setSatuan(String satuan) { this.satuan = satuan; }

    public double getJumlah() { return jumlah; }
    public void setJumlah(double jumlah) { this.jumlah = jumlah; }

    public double getTarif() { return tarif; }
    public void setTarif(double tarif) { this.tarif = tarif; }

    public int getEstimasi() { return estimasi; }
    public void setEstimasi(int estimasi) { this.estimasi = estimasi; }

    public double getSubtotal() { return jumlah * tarif; }
}
