package perpusromi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import perpusromi.entity.Anggota;

@Repository
public interface AnggotaRepository extends JpaRepository<Anggota, Long> {
}
