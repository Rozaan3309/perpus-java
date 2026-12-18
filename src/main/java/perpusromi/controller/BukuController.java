package perpusromi.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import perpusromi.common.ApiResponse;
import perpusromi.entity.Buku;
import perpusromi.service.AnggotaService;
import perpusromi.service.BukuService;
import perpusromi.service.PeminjamanService;
import perpusromi.service.PustakawanService;

@Controller
public class BukuController {

    @Autowired
    private BukuService bukuService;
    @Autowired
    private AnggotaService anggotaService;
    @Autowired
    private PustakawanService pustakawanService;
    @Autowired
    private PeminjamanService peminjamanService;

    @GetMapping("/")
    public String dashboard(Model model) {
        List<Buku> buku = bukuService.getAll();
        model.addAttribute("jumlahBuku", buku.size());
        model.addAttribute("jumlahAnggota", anggotaService.getAll().size());
        model.addAttribute("jumlahPustakawan", pustakawanService.getAll().size());
        model.addAttribute("jumlahPeminjaman", peminjamanService.getAll().stream()
                .filter(p -> "DIPINJAM".equals(p.getStatus())).count());
        model.addAttribute("totalStok", buku.stream().mapToInt(b -> b.getStok() == null ? 0 : b.getStok()).sum());
        model.addAttribute("bukuTerbaru", buku.stream().limit(5).toList());
        return "dashboard";
    }

    @GetMapping("/buku")
    public String daftarBuku(Model model, @RequestParam(required = false) String q) {
        List<Buku> daftar = bukuService.getAll();
        if (q != null && !q.isBlank()) {
            String kataKunci = q.toLowerCase();
            daftar = daftar.stream().filter(b -> cocok(b.getJudul(), kataKunci)
                    || cocok(b.getPenulis(), kataKunci) || cocok(b.getIsbn(), kataKunci)).toList();
        }
        model.addAttribute("bukuList", daftar);
        model.addAttribute("q", q == null ? "" : q);
        return "buku/list";
    }

    @GetMapping("/buku/tambah")
    public String tambahBuku(Model model) {
        model.addAttribute("buku", new Buku());
        model.addAttribute("formAction", "/buku/simpan");
        return "buku/form";
    }

    @GetMapping("/buku/{id}/edit")
    public String editBuku(@PathVariable Long id, Model model) {
        model.addAttribute("buku", bukuService.getById(id));
        model.addAttribute("formAction", "/buku/" + id + "/simpan");
        return "buku/form";
    }

    @PostMapping("/buku/simpan")
    public String simpanBuku(@ModelAttribute Buku buku, Model model, RedirectAttributes redirect) {
        try {
            bukuService.add(buku);
            redirect.addFlashAttribute("success", "Buku berhasil ditambahkan.");
            return "redirect:/buku";
        } catch (RuntimeException e) {
            model.addAttribute("buku", buku);
            model.addAttribute("formAction", "/buku/simpan");
            model.addAttribute("error", pesanError(e));
            return "buku/form";
        }
    }

    @PostMapping("/buku/{id}/simpan")
    public String perbaruiBuku(@PathVariable Long id, @ModelAttribute Buku buku, Model model,
            RedirectAttributes redirect) {
        try {
            bukuService.update(id, buku);
            redirect.addFlashAttribute("success", "Data buku berhasil diperbarui.");
            return "redirect:/buku";
        } catch (RuntimeException e) {
            buku.setId(id);
            model.addAttribute("buku", buku);
            model.addAttribute("formAction", "/buku/" + id + "/simpan");
            model.addAttribute("error", pesanError(e));
            return "buku/form";
        }
    }

    @PostMapping("/buku/{id}/hapus")
    public String hapusBuku(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            bukuService.deleteById(id);
            redirect.addFlashAttribute("success", "Buku berhasil dihapus.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("error", pesanError(e));
        }
        return "redirect:/buku";
    }

    @PostMapping("/buku/add")
    @ResponseBody
    public ResponseEntity<ApiResponse<Buku>> add(@RequestBody Buku buku) {
        Buku hasil = bukuService.add(buku);
        return ApiResponse.created("Data buku berhasil ditambahkan", hasil);
    }

    @GetMapping("/buku/getAll")
    @ResponseBody
    public ResponseEntity<ApiResponse<List<Buku>>> getAll() {
        List<Buku> hasil = bukuService.getAll();
        return ApiResponse.ok("Data buku berhasil diambil", hasil);
    }

    @GetMapping("/buku/getById/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<Buku>> getById(@PathVariable Long id) {
        Buku hasil = bukuService.getById(id);
        return ApiResponse.ok("Data buku ditemukan", hasil);
    }

    @PutMapping("/buku/update/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<Buku>> update(@PathVariable Long id, @RequestBody Buku buku) {
        Buku hasil = bukuService.update(id, buku);
        return ApiResponse.ok("Data buku berhasil diperbarui", hasil);
    }

    @DeleteMapping("/buku/deleteById/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<Void>> deleteById(@PathVariable Long id) {
        bukuService.deleteById(id);
        return ApiResponse.ok("Data buku berhasil dihapus", null);
    }

    private boolean cocok(String nilai, String kataKunci) {
        return nilai != null && nilai.toLowerCase().contains(kataKunci);
    }

    private String pesanError(RuntimeException e) {
        if (e instanceof DataIntegrityViolationException) {
            return "Data duplikat atau tidak valid. Periksa kembali isian Anda.";
        }
        return e.getMessage() == null ? "Terjadi kesalahan. Silakan coba kembali." : e.getMessage();
    }
}
