package perpusromi.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import perpusromi.entity.Anggota;
import perpusromi.exception.ServiceException;
import perpusromi.repository.AnggotaRepository;
import perpusromi.repository.PeminjamanRepository;

@Service
public class AnggotaService {

    @Autowired
    private AnggotaRepository anggotaRepository;
    @Autowired
    private PeminjamanRepository peminjamanRepository;

    public Anggota add(Anggota anggota) {
        validasi(anggota);
        anggota.setId(null);
        if (anggota.getTanggalDaftar() == null) {
            anggota.setTanggalDaftar(LocalDate.now());
        }
        return anggotaRepository.save(anggota);
    }

    public List<Anggota> getAll() {
        return anggotaRepository.findAll();
    }

    public Anggota getById(Long id) {
        return anggotaRepository.findById(id)
                .orElseThrow(() -> new ServiceException("Anggota dengan id " + id + " tidak ditemukan"));
    }

    public Anggota update(Long id, Anggota data) {
        Anggota lama = getById(id);
        validasi(data);
        lama.setNomorAnggota(data.getNomorAnggota());
        lama.setNama(data.getNama());
        lama.setEmail(data.getEmail());
        lama.setNoTelepon(data.getNoTelepon());
        lama.setAlamat(data.getAlamat());
        if (data.getTanggalDaftar() != null) {
            lama.setTanggalDaftar(data.getTanggalDaftar());
        }
        return anggotaRepository.save(lama);
    }

    public void deleteById(Long id) {
        Anggota anggota = getById(id);
        if (peminjamanRepository.existsByAnggotaId(id))
            throw new ServiceException("Anggota tidak dapat dihapus karena masih dipakai transaksi peminjaman");
        anggotaRepository.delete(anggota);
    }

    private void validasi(Anggota a) {
        if (a == null) {
            throw new ServiceException("Data anggota tidak boleh kosong");
        }
        if (kosong(a.getNomorAnggota())) {
            throw new ServiceException("Nomor anggota wajib diisi");
        }
        if (kosong(a.getNama())) {
            throw new ServiceException("Nama anggota wajib diisi");
        }
        if (kosong(a.getEmail()) || !a.getEmail().contains("@")) {
            throw new ServiceException("Email anggota wajib diisi dan harus valid");
        }
    }

    private boolean kosong(String s) {
        return s == null || s.isBlank();
    }
}
