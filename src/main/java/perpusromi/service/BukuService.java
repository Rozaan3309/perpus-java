package perpusromi.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import perpusromi.entity.Buku;
import perpusromi.exception.ServiceException;
import perpusromi.repository.BukuRepository;
import perpusromi.repository.PeminjamanRepository;

@Service
public class BukuService {

    @Autowired
    private BukuRepository bukuRepository;
    @Autowired
    private PeminjamanRepository peminjamanRepository;

    public Buku add(Buku buku) {
        validasi(buku);
        buku.setId(null);
        return bukuRepository.save(buku);
    }

    public List<Buku> getAll() {
        return bukuRepository.findAll();
    }

    public Buku getById(Long id) {
        return bukuRepository.findById(id)
                .orElseThrow(() -> new ServiceException("Buku dengan id " + id + " tidak ditemukan"));
    }

    public Buku update(Long id, Buku data) {
        Buku lama = getById(id);
        validasi(data);
        lama.setIsbn(data.getIsbn());
        lama.setJudul(data.getJudul());
        lama.setPenulis(data.getPenulis());
        lama.setPenerbit(data.getPenerbit());
        lama.setTahunTerbit(data.getTahunTerbit());
        lama.setStok(data.getStok());
        return bukuRepository.save(lama);
    }

    public void deleteById(Long id) {
        Buku buku = getById(id);
        if (peminjamanRepository.existsByBukuId(id))
            throw new ServiceException("Buku tidak dapat dihapus karena masih dipakai transaksi peminjaman");
        bukuRepository.delete(buku);
    }

    private void validasi(Buku b) {
        if (b == null) {
            throw new ServiceException("Data buku tidak boleh kosong");
        }
        if (kosong(b.getIsbn())) {
            throw new ServiceException("ISBN wajib diisi");
        }
        if (kosong(b.getJudul())) {
            throw new ServiceException("Judul buku wajib diisi");
        }
        if (kosong(b.getPenulis())) {
            throw new ServiceException("Penulis buku wajib diisi");
        }
        if (b.getTahunTerbit() == null || b.getTahunTerbit() <= 0) {
            throw new ServiceException("Tahun terbit wajib diisi dengan angka yang valid");
        }
        if (b.getStok() == null || b.getStok() < 0) {
            throw new ServiceException("Stok wajib diisi dan tidak boleh negatif");
        }
    }

    private boolean kosong(String s) {
        return s == null || s.isBlank();
    }
}
