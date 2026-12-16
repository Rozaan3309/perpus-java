package perpusromi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "pustakawan")
public class Pustakawan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String nik;

    @Column(nullable = false, length = 100)
    private String nama;

    @Column(nullable = false, length = 100)
    private String bagian;

    @Column(length = 100)
    private String subBagian;

    @Column(length = 20)
    private String noTelepon;

    @Column(length = 100)
    private String email;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNik() { return nik; }
    public void setNik(String nik) { this.nik = nik; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getBagian() { return bagian; }
    public void setBagian(String bagian) { this.bagian = bagian; }

    public String getSubBagian() { return subBagian; }
    public void setSubBagian(String subBagian) { this.subBagian = subBagian; }

    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) { this.noTelepon = noTelepon; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
