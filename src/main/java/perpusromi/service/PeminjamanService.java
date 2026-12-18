package perpusromi.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import perpusromi.entity.Anggota;
import perpusromi.entity.Buku;
import perpusromi.entity.Peminjaman;
import perpusromi.entity.Pustakawan;
import perpusromi.exception.ServiceException;
import perpusromi.repository.BukuRepository;
import perpusromi.repository.PeminjamanRepository;
import perpusromi.repository.PengembalianRepository;

@Service
public class PeminjamanService {
    @Autowired
    private PeminjamanRepository peminjamanRepository;
    @Autowired
    private PengembalianRepository pengembalianRepository;
    @Autowired
    private BukuRepository bukuRepository;
    @Autowired
    private AnggotaService anggotaService;
    @Autowired
    private BukuService bukuService;
    @Autowired
    private PustakawanService pustakawanService;

    public List<Peminjaman> getAll() {
        return peminjamanRepository.findAll();
    }

    public Peminjaman getById(Long id) {
        return peminjamanRepository.findById(id)
                .orElseThrow(() -> new ServiceException("Peminjaman dengan id " + id + " tidak ditemukan"));
    }

    @Transactional
    public Peminjaman update(Long id, Peminjaman req) {
        Peminjaman lama = getById(id);
        if ("DIKEMBALIKAN".equals(lama.getStatus()))
            throw new ServiceException("Peminjaman yang sudah dikembalikan tidak dapat diubah");
        if (req == null || req.getPustakawan() == null || req.getPustakawan().getId() == null)
            throw new ServiceException("Pustakawan wajib dipilih");
        if (req.getTanggalJatuhTempo() == null || req.getTanggalJatuhTempo().isBefore(lama.getTanggalPinjam()))
            throw new ServiceException("Tanggal jatuh tempo tidak valid");

        lama.setPustakawan(pustakawanService.getById(req.getPustakawan().getId()));
        lama.setTanggalJatuhTempo(req.getTanggalJatuhTempo());
        return peminjamanRepository.save(lama);
    }

    @Transactional
    public void deleteById(Long id) {
        Peminjaman p = getById(id);
        if (pengembalianRepository.existsByPeminjamanId(id))
            throw new ServiceException("Peminjaman tidak dapat dihapus karena sudah memiliki data pengembalian");
        if ("DIPINJAM".equals(p.getStatus())) {
            Buku buku = p.getBuku();
            buku.setStok(buku.getStok() + 1);
            bukuRepository.save(buku);
        }
        peminjamanRepository.delete(p);
    }

    private String buatNomor() {
        String prefix = "PJM-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        int urut = peminjamanRepository
                .findTopByNomorPeminjamanStartingWithOrderByNomorPeminjamanDesc(prefix)
                .map(p -> Integer.parseInt(p.getNomorPeminjaman().substring(prefix.length())) + 1)
                .orElse(1);
        return prefix + String.format("%04d", urut);
    }

    @Transactional
    public Peminjaman add(Peminjaman req) {
        if (req == null || req.getAnggota() == null || req.getAnggota().getId() == null)
            throw new ServiceException("Anggota wajib dipilih");
        if (req.getBuku() == null || req.getBuku().getId() == null)
            throw new ServiceException("Buku wajib dipilih");
        if (req.getPustakawan() == null || req.getPustakawan().getId() == null)
            throw new ServiceException("Pustakawan wajib dipilih");

        Anggota anggota = anggotaService.getById(req.getAnggota().getId());
        Buku buku = bukuService.getById(req.getBuku().getId());
        Pustakawan pustakawan = pustakawanService.getById(req.getPustakawan().getId());

        if (buku.getStok() == null || buku.getStok() <= 0)
            throw new ServiceException("Stok buku '" + buku.getJudul() + "' habis");

        LocalDate hariIni = LocalDate.now();
        LocalDate jatuhTempo = req.getTanggalJatuhTempo() != null
                ? req.getTanggalJatuhTempo()
                : hariIni.plusDays(7);
        if (jatuhTempo.isBefore(hariIni))
            throw new ServiceException("Tanggal jatuh tempo tidak boleh sebelum hari ini");

        Peminjaman p = new Peminjaman();
        p.setNomorPeminjaman(buatNomor());
        p.setAnggota(anggota);
        p.setBuku(buku);
        p.setPustakawan(pustakawan);
        p.setTanggalPinjam(hariIni);
        p.setTanggalJatuhTempo(jatuhTempo);
        p.setStatus("DIPINJAM");

        buku.setStok(buku.getStok() - 1);
        bukuRepository.save(buku);
        return peminjamanRepository.save(p);
    }
}
