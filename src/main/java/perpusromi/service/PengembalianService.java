package perpusromi.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import perpusromi.entity.Buku;
import perpusromi.entity.Peminjaman;
import perpusromi.entity.Pengembalian;
import perpusromi.entity.Pustakawan;
import perpusromi.exception.ServiceException;
import perpusromi.repository.BukuRepository;
import perpusromi.repository.PeminjamanRepository;
import perpusromi.repository.PengembalianRepository;

@Service
public class PengembalianService {

    private static final int DENDA_PER_HARI = 1000;

    @Autowired
    private PengembalianRepository pengembalianRepository;
    @Autowired
    private PeminjamanRepository peminjamanRepository;
    @Autowired
    private BukuRepository bukuRepository;
    @Autowired
    private PeminjamanService peminjamanService;
    @Autowired
    private PustakawanService pustakawanService;

    public List<Pengembalian> getAll() {
        return pengembalianRepository.findAll();
    }

    public Pengembalian getById(Long id) {
        return pengembalianRepository.findById(id)
                .orElseThrow(() -> new ServiceException("Pengembalian dengan id " + id + " tidak ditemukan"));
    }

    private String buatNomor() {
        String prefix = "KMB-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        int urut = pengembalianRepository
                .findTopByNomorPengembalianStartingWithOrderByNomorPengembalianDesc(prefix)
                .map(p -> Integer.parseInt(p.getNomorPengembalian().substring(prefix.length())) + 1)
                .orElse(1);
        return prefix + String.format("%04d", urut);
    }

    @Transactional
    public Pengembalian add(Pengembalian req) {
        if (req == null || req.getPeminjaman() == null || req.getPeminjaman().getId() == null)
            throw new ServiceException("Peminjaman wajib dipilih");
        if (req.getPustakawan() == null || req.getPustakawan().getId() == null)
            throw new ServiceException("Pustakawan wajib dipilih");

        Peminjaman pinjam = peminjamanService.getById(req.getPeminjaman().getId());
        Pustakawan pustakawan = pustakawanService.getById(req.getPustakawan().getId());

        if (!"DIPINJAM".equals(pinjam.getStatus()))
            throw new ServiceException("Peminjaman " + pinjam.getNomorPeminjaman() + " sudah dikembalikan");

        LocalDate hariIni = LocalDate.now();
        long telat = ChronoUnit.DAYS.between(pinjam.getTanggalJatuhTempo(), hariIni);
        int denda = telat > 0 ? (int) (telat * DENDA_PER_HARI) : 0;

        Pengembalian k = new Pengembalian();
        k.setNomorPengembalian(buatNomor());
        k.setPeminjaman(pinjam);
        k.setPustakawan(pustakawan);
        k.setAnggota(pinjam.getAnggota());
        k.setBuku(pinjam.getBuku());
        k.setTanggalJatuhTempo(pinjam.getTanggalJatuhTempo());
        k.setTanggalPengembalian(hariIni);
        k.setStatus(telat > 0 ? "TERLAMBAT" : "TEPAT_WAKTU");
        k.setDenda(denda);

        pinjam.setStatus("DIKEMBALIKAN");
        peminjamanRepository.save(pinjam);

        Buku buku = pinjam.getBuku();
        buku.setStok(buku.getStok() + 1);
        bukuRepository.save(buku);

        return pengembalianRepository.save(k);
    }

    @Transactional
    public Pengembalian update(Long id, Pengembalian req) {
        Pengembalian lama = getById(id);
        if (req == null || req.getPustakawan() == null || req.getPustakawan().getId() == null)
            throw new ServiceException("Pustakawan wajib dipilih");

        lama.setPustakawan(pustakawanService.getById(req.getPustakawan().getId()));
        return pengembalianRepository.save(lama);
    }

    @Transactional
    public void deleteById(Long id) {
        Pengembalian k = getById(id);

        Peminjaman pinjam = k.getPeminjaman();
        Buku buku = pinjam.getBuku();
        if (buku.getStok() == null || buku.getStok() <= 0)
            throw new ServiceException("Pengembalian tidak dapat dibatalkan karena stok buku '"
                    + buku.getJudul() + "' sedang kosong");

        pengembalianRepository.delete(k);

        pinjam.setStatus("DIPINJAM");
        peminjamanRepository.save(pinjam);

        buku.setStok(buku.getStok() - 1);
        bukuRepository.save(buku);
    }
}