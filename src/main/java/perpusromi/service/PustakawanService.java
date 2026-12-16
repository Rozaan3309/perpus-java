package perpusromi.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import perpusromi.entity.Pustakawan;
import perpusromi.exception.ServiceException;
import perpusromi.repository.PustakawanRepository;

@Service
public class PustakawanService {

    @Autowired
    private PustakawanRepository pustakawanRepository;

    public Pustakawan add(Pustakawan pustakawan) {
        validasi(pustakawan);
        pustakawan.setId(null);
        return pustakawanRepository.save(pustakawan);
    }

    public List<Pustakawan> getAll() {
        return pustakawanRepository.findAll();
    }

    public Pustakawan getById(Long id) {
        return pustakawanRepository.findById(id)
                .orElseThrow(() -> new ServiceException("Pustakawan dengan id " + id + " tidak ditemukan"));
    }

    public Pustakawan update(Long id, Pustakawan data) {
        Pustakawan lama = getById(id);
        validasi(data);
        lama.setNik(data.getNik());
        lama.setNama(data.getNama());
        lama.setBagian(data.getBagian());
        lama.setSubBagian(data.getSubBagian());
        lama.setNoTelepon(data.getNoTelepon());
        lama.setEmail(data.getEmail());
        return pustakawanRepository.save(lama);
    }

    public void deleteById(Long id) {
        Pustakawan pustakawan = getById(id);
        pustakawanRepository.delete(pustakawan);
    }

    private void validasi(Pustakawan p) {
        if (p == null) {
            throw new ServiceException("Data pustakawan tidak boleh kosong");
        }
        if (kosong(p.getNik())) {
            throw new ServiceException("NIK pustakawan wajib diisi");
        }
        if (kosong(p.getNama())) {
            throw new ServiceException("Nama pustakawan wajib diisi");
        }
        if (kosong(p.getBagian())) {
            throw new ServiceException("Bagian pustakawan wajib diisi");
        }
    }

    private boolean kosong(String s) {
        return s == null || s.isBlank();
    }
}
