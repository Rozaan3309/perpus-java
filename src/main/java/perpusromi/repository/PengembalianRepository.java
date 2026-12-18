package perpusromi.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import perpusromi.entity.Pengembalian;

public interface PengembalianRepository extends JpaRepository<Pengembalian, Long> {
    Optional<Pengembalian> findTopByNomorPengembalianStartingWithOrderByNomorPengembalianDesc(String prefix);

    boolean existsByPeminjamanId(Long peminjamanId);
    boolean existsByPustakawanId(Long pustakawanId);
}
