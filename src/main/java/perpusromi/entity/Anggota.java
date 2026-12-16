package perpusromi.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "anggota")
public class Anggota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String nomorAnggota;

    @Column(nullable = false, length = 100)
    private String nama;

    @Column(nullable = false, length = 100)
    private String email;

    @Column(length = 20)
    private String noTelepon;

    @Column(length = 255)
    private String alamat;

    private LocalDate tanggalDaftar;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNomorAnggota() { return nomorAnggota; }
    public void setNomorAnggota(String nomorAnggota) { this.nomorAnggota = nomorAnggota; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) { this.noTelepon = noTelepon; }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    public LocalDate getTanggalDaftar() { return tanggalDaftar; }
    public void setTanggalDaftar(LocalDate tanggalDaftar) { this.tanggalDaftar = tanggalDaftar; }
}
