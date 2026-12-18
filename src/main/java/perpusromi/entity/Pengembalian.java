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
@Table(name = "pengembalian")
public class Pengembalian {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String nomorPengembalian;

    @ManyToOne(optional = false)
    @JoinColumn(name = "anggota_id", nullable = false)
    private Anggota anggota;

    @ManyToOne(optional = false)
    @JoinColumn(name = "buku_id", nullable = false)
    private Buku buku;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pustakawan_id", nullable = false)
    private Pustakawan pustakawan;

    @ManyToOne(optional = false)
    @JoinColumn(name = "peminjaman_id", nullable = false, unique = true)
    private Peminjaman peminjaman;

    private LocalDate tanggalPengembalian;
    private LocalDate tanggalJatuhTempo;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(nullable = true)
    private Integer denda;

    public Long getId() {
        return id;
    }

    public String getNomorPengembalian() {
        return nomorPengembalian;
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

    public LocalDate getTanggalPengembalian() {
        return tanggalPengembalian;
    }

    public LocalDate getTanggalJatuhTempo() {
        return tanggalJatuhTempo;
    }

    public String getStatus() {
        return status;
    }

    public Peminjaman getPeminjaman() {
        return peminjaman;
    }

    public Integer getDenda() {
        return denda;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNomorPengembalian(String nomorPengembalian) {
        this.nomorPengembalian = nomorPengembalian;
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

    public void setTanggalPengembalian(LocalDate tanggalPengembalian) {
        this.tanggalPengembalian = tanggalPengembalian;
    }

    public void setTanggalJatuhTempo(LocalDate tanggalJatuhTempo) {
        this.tanggalJatuhTempo = tanggalJatuhTempo;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setPeminjaman(Peminjaman peminjaman) {
        this.peminjaman = peminjaman;
    }

    public void setDenda(Integer denda) {
        this.denda = denda;
    }

}
