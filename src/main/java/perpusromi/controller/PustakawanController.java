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
import perpusromi.entity.Pustakawan;
import perpusromi.service.PustakawanService;

@Controller
@RequestMapping("/pustakawan")
public class PustakawanController {

    @Autowired
    private PustakawanService pustakawanService;

    @GetMapping
    public String daftarPustakawan(Model model) {
        model.addAttribute("pustakawanList", pustakawanService.getAll());
        return "pustakawan/list";
    }

    @GetMapping("/tambah")
    public String tambahPustakawan(Model model) {
        model.addAttribute("pustakawan", new Pustakawan());
        model.addAttribute("formAction", "/pustakawan/simpan");
        return "pustakawan/form";
    }

    @GetMapping("/{id}/edit")
    public String editPustakawan(@PathVariable Long id, Model model) {
        model.addAttribute("pustakawan", pustakawanService.getById(id));
        model.addAttribute("formAction", "/pustakawan/" + id + "/simpan");
        return "pustakawan/form";
    }

    @PostMapping("/simpan")
    public String simpanPustakawan(@ModelAttribute Pustakawan pustakawan, Model model,
            RedirectAttributes redirect) {
        try {
            pustakawanService.add(pustakawan);
            redirect.addFlashAttribute("success", "Pustakawan berhasil ditambahkan.");
            return "redirect:/pustakawan";
        } catch (RuntimeException e) {
            model.addAttribute("pustakawan", pustakawan);
            model.addAttribute("formAction", "/pustakawan/simpan");
            model.addAttribute("error", pesanError(e));
            return "pustakawan/form";
        }
    }

    @PostMapping("/{id}/simpan")
    public String perbaruiPustakawan(@PathVariable Long id, @ModelAttribute Pustakawan pustakawan,
            Model model, RedirectAttributes redirect) {
        try {
            pustakawanService.update(id, pustakawan);
            redirect.addFlashAttribute("success", "Data pustakawan berhasil diperbarui.");
            return "redirect:/pustakawan";
        } catch (RuntimeException e) {
            pustakawan.setId(id);
            model.addAttribute("pustakawan", pustakawan);
            model.addAttribute("formAction", "/pustakawan/" + id + "/simpan");
            model.addAttribute("error", pesanError(e));
            return "pustakawan/form";
        }
    }

    @PostMapping("/{id}/hapus")
    public String hapusPustakawan(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            pustakawanService.deleteById(id);
            redirect.addFlashAttribute("success", "Pustakawan berhasil dihapus.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("error", pesanError(e));
        }
        return "redirect:/pustakawan";
    }

    @PostMapping("/add")
    @ResponseBody
    public ResponseEntity<ApiResponse<Pustakawan>> add(@RequestBody Pustakawan pustakawan) {
        Pustakawan hasil = pustakawanService.add(pustakawan);
        return ApiResponse.created("Data pustakawan berhasil ditambahkan", hasil);
    }

    @GetMapping("/getAll")
    @ResponseBody
    public ResponseEntity<ApiResponse<List<Pustakawan>>> getAll() {
        List<Pustakawan> hasil = pustakawanService.getAll();
        return ApiResponse.ok("Data pustakawan berhasil diambil", hasil);
    }

    @GetMapping("/getById/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<Pustakawan>> getById(@PathVariable Long id) {
        Pustakawan hasil = pustakawanService.getById(id);
        return ApiResponse.ok("Data pustakawan ditemukan", hasil);
    }

    @PutMapping("/update/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<Pustakawan>> update(@PathVariable Long id,
            @RequestBody Pustakawan pustakawan) {
        Pustakawan hasil = pustakawanService.update(id, pustakawan);
        return ApiResponse.ok("Data pustakawan berhasil diperbarui", hasil);
    }

    @DeleteMapping("/deleteById/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<Void>> deleteById(@PathVariable Long id) {
        pustakawanService.deleteById(id);
        return ApiResponse.ok("Data pustakawan berhasil dihapus", null);
    }

    private String pesanError(RuntimeException e) {
        if (e instanceof DataIntegrityViolationException) {
            return "Data duplikat atau tidak valid. Periksa kembali isian Anda.";
        }
        return e.getMessage() == null ? "Terjadi kesalahan. Silakan coba kembali." : e.getMessage();
    }
}
