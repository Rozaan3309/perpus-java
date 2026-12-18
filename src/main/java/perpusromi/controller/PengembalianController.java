package perpusromi.controller;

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
import perpusromi.entity.Peminjaman;
import perpusromi.entity.Pengembalian;
import perpusromi.entity.Pustakawan;
import perpusromi.service.PeminjamanService;
import perpusromi.service.PengembalianService;
import perpusromi.service.PustakawanService;

@Controller
@RequestMapping("/pengembalian")
public class PengembalianController {

    @Autowired
    private PengembalianService pengembalianService;
    @Autowired
    private PeminjamanService peminjamanService;
    @Autowired
    private PustakawanService pustakawanService;

    @GetMapping
    public String daftarPengembalian(Model model) {
        model.addAttribute("pengembalianList", pengembalianService.getAll());
        return "pengembalian/list";
    }

    @GetMapping("/tambah")
    public String tambahPengembalian(Model model) {
        Pengembalian pengembalian = new Pengembalian();
        pengembalian.setPeminjaman(new Peminjaman());
        pengembalian.setPustakawan(new Pustakawan());
        model.addAttribute("pengembalian", pengembalian);
        model.addAttribute("formAction", "/pengembalian/simpan");
        tambahPilihanForm(model);
        return "pengembalian/form";
    }

    @GetMapping("/{id}/edit")
    public String editPengembalian(@PathVariable Long id, Model model) {
        model.addAttribute("pengembalian", pengembalianService.getById(id));
        model.addAttribute("formAction", "/pengembalian/" + id + "/simpan");
        tambahPilihanForm(model);
        return "pengembalian/form";
    }

    @PostMapping("/simpan")
    public String simpanPengembalian(@ModelAttribute Pengembalian pengembalian, Model model,
            RedirectAttributes redirect) {
        try {
            pengembalianService.add(pengembalian);
            redirect.addFlashAttribute("success", "Pengembalian berhasil dicatat.");
            return "redirect:/pengembalian";
        } catch (RuntimeException e) {
            siapkanRelasi(pengembalian);
            model.addAttribute("pengembalian", pengembalian);
            model.addAttribute("formAction", "/pengembalian/simpan");
            model.addAttribute("error", pesanError(e));
            tambahPilihanForm(model);
            return "pengembalian/form";
        }
    }

    @PostMapping("/{id}/simpan")
    public String perbaruiPengembalian(@PathVariable Long id, @ModelAttribute Pengembalian pengembalian,
            Model model, RedirectAttributes redirect) {
        try {
            pengembalianService.update(id, pengembalian);
            redirect.addFlashAttribute("success", "Data pengembalian berhasil diperbarui.");
            return "redirect:/pengembalian";
        } catch (RuntimeException e) {
            pengembalian.setId(id);
            siapkanRelasi(pengembalian);
            model.addAttribute("pengembalian", pengembalian);
            model.addAttribute("formAction", "/pengembalian/" + id + "/simpan");
            model.addAttribute("error", pesanError(e));
            tambahPilihanForm(model);
            return "pengembalian/form";
        }
    }

    @PostMapping("/{id}/hapus")
    public String hapusPengembalian(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            pengembalianService.deleteById(id);
            redirect.addFlashAttribute("success", "Pengembalian berhasil dibatalkan.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("error", pesanError(e));
        }
        return "redirect:/pengembalian";
    }

    @PostMapping("/add")
    @ResponseBody
    public ResponseEntity<ApiResponse<Pengembalian>> add(@RequestBody Pengembalian pengembalian) {
        Pengembalian hasil = pengembalianService.add(pengembalian);
        return ApiResponse.created("Data pengembalian berhasil ditambahkan", hasil);
    }

    @GetMapping("/getAll")
    @ResponseBody
    public ResponseEntity<ApiResponse<List<Pengembalian>>> getAll() {
        List<Pengembalian> hasil = pengembalianService.getAll();
        return ApiResponse.ok("Data pengembalian berhasil diambil", hasil);
    }

    @GetMapping("/getById/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<Pengembalian>> getById(@PathVariable Long id) {
        Pengembalian hasil = pengembalianService.getById(id);
        return ApiResponse.ok("Data pengembalian ditemukan", hasil);
    }

    @PutMapping("/update/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<Pengembalian>> update(@PathVariable Long id,
            @RequestBody Pengembalian pengembalian) {
        Pengembalian hasil = pengembalianService.update(id, pengembalian);
        return ApiResponse.ok("Data pengembalian berhasil diperbarui", hasil);
    }

    @DeleteMapping("/deleteById/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<Void>> deleteById(@PathVariable Long id) {
        pengembalianService.deleteById(id);
        return ApiResponse.ok("Data pengembalian berhasil dihapus", null);
    }

    private void tambahPilihanForm(Model model) {
        model.addAttribute("peminjamanList", peminjamanService.getAll().stream()
                .filter(peminjaman -> "DIPINJAM".equals(peminjaman.getStatus())).toList());
        model.addAttribute("pustakawanList", pustakawanService.getAll());
    }

    private void siapkanRelasi(Pengembalian pengembalian) {
        if (pengembalian.getPeminjaman() == null) {
            pengembalian.setPeminjaman(new Peminjaman());
        }
        if (pengembalian.getPustakawan() == null) {
            pengembalian.setPustakawan(new Pustakawan());
        }
    }

    private String pesanError(RuntimeException e) {
        if (e instanceof DataIntegrityViolationException) {
            return "Data duplikat atau tidak valid. Periksa kembali isian Anda.";
        }
        return e.getMessage() == null ? "Terjadi kesalahan. Silakan coba kembali." : e.getMessage();
    }
}
