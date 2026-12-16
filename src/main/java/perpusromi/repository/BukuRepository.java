package perpusromi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import perpusromi.entity.Buku;

@Repository
public interface BukuRepository extends JpaRepository<Buku, Long> {
}
