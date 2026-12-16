package perpusromi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import perpusromi.entity.Pustakawan;

@Repository
public interface PustakawanRepository extends JpaRepository<Pustakawan, Long> {
}
