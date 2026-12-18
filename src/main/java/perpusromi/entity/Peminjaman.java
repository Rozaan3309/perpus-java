package perpusromi.entity;

import java.time.LocalDate;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "peminjaman")
public class Peminjaman {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String nomorPeminjaman;

    @ManyToOne(optional = false)
    @JoinColumn(name = "anggota_id", nullable = false)
    private Anggota anggota;

    @ManyToOne(optional = false)
    @JoinColumn(name = "buku_id", nullable = false)
    private Buku buku;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pustakawan_id", nullable = false)
    private Pustakawan pustakawan;

    private LocalDate tanggalPinjam;
    private LocalDate tanggalJatuhTempo;

    @Column(nullable = false, length = 20)
    private String status;

    public Long getId() {
        return id;
    }

    public String getNomorPeminjaman() {
        return nomorPeminjaman;
    }

    public Anggota getAnggota() {
        return anggota;
    }

    public Buku getBuku() {
        return buku;
    }

    public Pustakawan getPustakawan() {
        return pustakawan;
    }

    public LocalDate getTanggalPinjam() {
        return tanggalPinjam;
    }

    public LocalDate getTanggalJatuhTempo() {
        return tanggalJatuhTempo;
    }

    public String getStatus() {
        return status;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNomorPeminjaman(String nomorPeminjaman) {
        this.nomorPeminjaman = nomorPeminjaman;
    }

    public void setAnggota(Anggota anggota) {
        this.anggota = anggota;
    }

    public void setBuku(Buku buku) {
        this.buku = buku;
    }

    public void setPustakawan(Pustakawan pustakawan) {
        this.pustakawan = pustakawan;
    }

    public void setTanggalPinjam(LocalDate tanggalPinjam) {
        this.tanggalPinjam = tanggalPinjam;
    }

    public void setTanggalJatuhTempo(LocalDate tanggalJatuhTempo) {
        this.tanggalJatuhTempo = tanggalJatuhTempo;
    }

    public void setStatus(String status) {
        this.status = status;
    }

}
