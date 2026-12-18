package perpusromi.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import perpusromi.entity.Peminjaman;

public interface PeminjamanRepository extends JpaRepository<Peminjaman, Long> {
    Optional<Peminjaman> findTopByNomorPeminjamanStartingWithOrderByNomorPeminjamanDesc(String prefix);

    boolean existsByAnggotaId(Long anggotaId);
    boolean existsByBukuId(Long bukuId);
    boolean existsByPustakawanId(Long pustakawanId);
}
