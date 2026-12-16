package PRAK701.model;

import java.time.LocalDate;

public class Penjualan {
    private int penjualanId;
    private int jumlah;
    private double totalHarga;
    private LocalDate tanggal;
    private Pelanggan pelanggan; // relasi ke class Pelanggan (pelanggan_id)
    private Buku buku;           // relasi ke class Buku (buku_id)

    public Penjualan(int penjualanId, int jumlah, double totalHarga, LocalDate tanggal,
                     Pelanggan pelanggan, Buku buku) {
        this.penjualanId = penjualanId;
        this.jumlah = jumlah;
        this.totalHarga = totalHarga;
        this.tanggal = tanggal;
        this.pelanggan = pelanggan;
        this.buku = buku;
    }

    public Penjualan(int jumlah, double totalHarga, LocalDate tanggal,
                     Pelanggan pelanggan, Buku buku) {
        this(0, jumlah, totalHarga, tanggal, pelanggan, buku);
    }

    public int getPenjualanId() { return penjualanId; }
    public void setPenjualanId(int penjualanId) { this.penjualanId = penjualanId; }

    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }

    public double getTotalHarga() { return totalHarga; }
    public void setTotalHarga(double totalHarga) { this.totalHarga = totalHarga; }

    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate tanggal) { this.tanggal = tanggal; }

    public Pelanggan getPelanggan() { return pelanggan; }
    public void setPelanggan(Pelanggan pelanggan) { this.pelanggan = pelanggan; }

    public Buku getBuku() { return buku; }
    public void setBuku(Buku buku) { this.buku = buku; }

    // Dipakai oleh kolom tabel
    public String getNamaPelanggan() {
        return pelanggan != null ? pelanggan.getNama() : "";
    }

    public String getJudulBuku() {
        return buku != null ? buku.getJudul() : "";
    }
}
