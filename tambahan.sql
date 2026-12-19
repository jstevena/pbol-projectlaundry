-- Jalankan di database dblaundry (tabel layanan sudah ada dari tahap sebelumnya)
USE dblaundry;

CREATE TABLE IF NOT EXISTS pelanggan (
    idpelanggan VARCHAR(10)  NOT NULL,
    nama        VARCHAR(50)  NOT NULL,
    alamat      VARCHAR(100),
    telp        VARCHAR(20),
    PRIMARY KEY (idpelanggan)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS orderlaundry (
    noorder     VARCHAR(10)  NOT NULL,            -- contoh: 2026001
    waktu       DATETIME     NOT NULL,            -- waktu order masuk
    selesai     DATETIME     NOT NULL,            -- estimasi selesai
    idpelanggan VARCHAR(10)  NOT NULL,
    status      VARCHAR(10)  NOT NULL DEFAULT 'Proses',   -- Proses / Selesai / Diambil
    PRIMARY KEY (noorder),
    CONSTRAINT fk_order_pelanggan FOREIGN KEY (idpelanggan) REFERENCES pelanggan (idpelanggan)
) ENGINE=InnoDB;

-- tarif disimpan per transaksi, supaya perubahan tarif di katalog tidak mengubah order lama
CREATE TABLE IF NOT EXISTS orderdetil (
    noorder     VARCHAR(10)  NOT NULL,
    kodelayanan VARCHAR(10)  NOT NULL,
    jumlah      DOUBLE       NOT NULL,            -- kg / pcs / pasang (boleh desimal)
    tarif       DOUBLE       NOT NULL,
    PRIMARY KEY (noorder, kodelayanan),
    CONSTRAINT fk_detil_order FOREIGN KEY (noorder) REFERENCES orderlaundry (noorder) ON DELETE CASCADE
) ENGINE=InnoDB;

-- OPSIONAL: cegah layanan yang sudah dipakai order ikut terhapus.
-- Hanya berhasil jika tipe kolom layanan.kodelayanan sama (VARCHAR) dengan orderdetil.kodelayanan,
-- dan tabel layanan memakai InnoDB. Sesuaikan panjang VARCHAR di atas bila perlu.
-- ALTER TABLE orderdetil ADD CONSTRAINT fk_detil_layanan
--     FOREIGN KEY (kodelayanan) REFERENCES layanan (kodelayanan);
