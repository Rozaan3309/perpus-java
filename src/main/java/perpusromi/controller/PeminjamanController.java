package perpusromi.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import perpusromi.common.ApiResponse;
import perpusromi.entity.Anggota;
import perpusromi.entity.Buku;
import perpusromi.entity.Peminjaman;
import perpusromi.entity.Pustakawan;
import perpusromi.service.AnggotaService;
import perpusromi.service.BukuService;
import perpusromi.service.PeminjamanService;
import perpusromi.service.PustakawanService;

@Controller
@RequestMapping("/peminjaman")
public class PeminjamanController {

    @Autowired
    private PeminjamanService peminjamanService;
    @Autowired
    private AnggotaService anggotaService;
    @Autowired
    private BukuService bukuService;
    @Autowired
    private PustakawanService pustakawanService;

    @GetMapping
    public String daftarPeminjaman(Model model) {
        model.addAttribute("peminjamanList", peminjamanService.getAll());
        return "peminjaman/list";
    }

    @GetMapping("/tambah")
    public String tambahPeminjaman(Model model) {
        Peminjaman peminjaman = new Peminjaman();
        peminjaman.setAnggota(new Anggota());
        peminjaman.setBuku(new Buku());
        peminjaman.setPustakawan(new Pustakawan());
        peminjaman.setTanggalJatuhTempo(LocalDate.now().plusDays(7));
        model.addAttribute("peminjaman", peminjaman);
        model.addAttribute("formAction", "/peminjaman/simpan");
        tambahPilihanForm(model);
        return "peminjaman/form";
    }

    @GetMapping("/{id}/edit")
    public String editPeminjaman(@PathVariable Long id, Model model) {
        model.addAttribute("peminjaman", peminjamanService.getById(id));
        model.addAttribute("formAction", "/peminjaman/" + id + "/simpan");
        tambahPilihanForm(model);
        return "peminjaman/form";
    }

    @PostMapping("/simpan")
    public String simpanPeminjaman(@ModelAttribute Peminjaman peminjaman, Model model,
            RedirectAttributes redirect) {
        try {
            peminjamanService.add(peminjaman);
            redirect.addFlashAttribute("success", "Peminjaman berhasil dicatat.");
            return "redirect:/peminjaman";
        } catch (RuntimeException e) {
            siapkanRelasi(peminjaman);
            model.addAttribute("peminjaman", peminjaman);
            model.addAttribute("formAction", "/peminjaman/simpan");
            model.addAttribute("error", pesanError(e));
            tambahPilihanForm(model);
            return "peminjaman/form";
        }
    }

    @PostMapping("/{id}/simpan")
    public String perbaruiPeminjaman(@PathVariable Long id, @ModelAttribute Peminjaman peminjaman,
            Model model, RedirectAttributes redirect) {
        try {
            peminjamanService.update(id, peminjaman);
            redirect.addFlashAttribute("success", "Data peminjaman berhasil diperbarui.");
            return "redirect:/peminjaman";
        } catch (RuntimeException e) {
            peminjaman.setId(id);
            siapkanRelasi(peminjaman);
            model.addAttribute("peminjaman", peminjaman);
            model.addAttribute("formAction", "/peminjaman/" + id + "/simpan");
            model.addAttribute("error", pesanError(e));
            tambahPilihanForm(model);
            return "peminjaman/form";
        }
    }

    @PostMapping("/{id}/hapus")
    public String hapusPeminjaman(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            peminjamanService.deleteById(id);
            redirect.addFlashAttribute("success", "Peminjaman berhasil dihapus.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("error", pesanError(e));
        }
        return "redirect:/peminjaman";
    }

    @PostMapping("/add")
    @ResponseBody
    public ResponseEntity<ApiResponse<Peminjaman>> add(@RequestBody Peminjaman peminjaman) {
        Peminjaman hasil = peminjamanService.add(peminjaman);
        return ApiResponse.created("Data peminjaman berhasil ditambahkan", hasil);
    }

    @GetMapping("/getAll")
    @ResponseBody
    public ResponseEntity<ApiResponse<List<Peminjaman>>> getAll() {
        List<Peminjaman> hasil = peminjamanService.getAll();
        return ApiResponse.ok("Data peminjaman berhasil diambil", hasil);
    }

    @GetMapping("/getById/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<Peminjaman>> getById(@PathVariable Long id) {
        Peminjaman hasil = peminjamanService.getById(id);
        return ApiResponse.ok("Data peminjaman ditemukan", hasil);
    }

    @PutMapping("/update/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<Peminjaman>> update(@PathVariable Long id,
            @RequestBody Peminjaman peminjaman) {
        Peminjaman hasil = peminjamanService.update(id, peminjaman);
        return ApiResponse.ok("Data peminjaman berhasil diperbarui", hasil);
    }

    @DeleteMapping("/deleteById/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<Void>> deleteById(@PathVariable Long id) {
        peminjamanService.deleteById(id);
        return ApiResponse.ok("Data peminjaman berhasil dihapus", null);
    }

    private void tambahPilihanForm(Model model) {
        model.addAttribute("anggotaList", anggotaService.getAll());
        model.addAttribute("bukuList", bukuService.getAll().stream()
                .filter(buku -> buku.getStok() != null && buku.getStok() > 0).toList());
        model.addAttribute("pustakawanList", pustakawanService.getAll());
    }

    private void siapkanRelasi(Peminjaman peminjaman) {
        if (peminjaman.getAnggota() == null) {
            peminjaman.setAnggota(new Anggota());
        }
        if (peminjaman.getBuku() == null) {
            peminjaman.setBuku(new Buku());
        }
        if (peminjaman.getPustakawan() == null) {
            peminjaman.setPustakawan(new Pustakawan());
        }
    }

    private String pesanError(RuntimeException e) {
        if (e instanceof DataIntegrityViolationException) {
            return "Data duplikat atau tidak valid. Periksa kembali isian Anda.";
        }
        return e.getMessage() == null ? "Terjadi kesalahan. Silakan coba kembali." : e.getMessage();
    }
}
