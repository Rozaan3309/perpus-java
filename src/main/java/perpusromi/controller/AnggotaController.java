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
import perpusromi.entity.Anggota;
import perpusromi.service.AnggotaService;

@Controller
@RequestMapping("/anggota")
public class AnggotaController {

    @Autowired
    private AnggotaService anggotaService;

    @GetMapping
    public String daftarAnggota(Model model) {
        model.addAttribute("anggotaList", anggotaService.getAll());
        return "anggota/list";
    }

    @GetMapping("/tambah")
    public String tambahAnggota(Model model) {
        model.addAttribute("anggota", new Anggota());
        model.addAttribute("formAction", "/anggota/simpan");
        return "anggota/form";
    }

    @GetMapping("/{id}/edit")
    public String editAnggota(@PathVariable Long id, Model model) {
        model.addAttribute("anggota", anggotaService.getById(id));
        model.addAttribute("formAction", "/anggota/" + id + "/simpan");
        return "anggota/form";
    }

    @PostMapping("/simpan")
    public String simpanAnggota(@ModelAttribute Anggota anggota, Model model, RedirectAttributes redirect) {
        try {
            anggotaService.add(anggota);
            redirect.addFlashAttribute("success", "Anggota berhasil ditambahkan.");
            return "redirect:/anggota";
        } catch (RuntimeException e) {
            model.addAttribute("anggota", anggota);
            model.addAttribute("formAction", "/anggota/simpan");
            model.addAttribute("error", pesanError(e));
            return "anggota/form";
        }
    }

    @PostMapping("/{id}/simpan")
    public String perbaruiAnggota(@PathVariable Long id, @ModelAttribute Anggota anggota, Model model,
            RedirectAttributes redirect) {
        try {
            anggotaService.update(id, anggota);
            redirect.addFlashAttribute("success", "Data anggota berhasil diperbarui.");
            return "redirect:/anggota";
        } catch (RuntimeException e) {
            anggota.setId(id);
            model.addAttribute("anggota", anggota);
            model.addAttribute("formAction", "/anggota/" + id + "/simpan");
            model.addAttribute("error", pesanError(e));
            return "anggota/form";
        }
    }

    @PostMapping("/{id}/hapus")
    public String hapusAnggota(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            anggotaService.deleteById(id);
            redirect.addFlashAttribute("success", "Anggota berhasil dihapus.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("error", pesanError(e));
        }
        return "redirect:/anggota";
    }

    @PostMapping("/add")
    @ResponseBody
    public ResponseEntity<ApiResponse<Anggota>> add(@RequestBody Anggota anggota) {
        Anggota hasil = anggotaService.add(anggota);
        return ApiResponse.created("Data anggota berhasil ditambahkan", hasil);
    }

    @GetMapping("/getAll")
    @ResponseBody
    public ResponseEntity<ApiResponse<List<Anggota>>> getAll() {
        List<Anggota> hasil = anggotaService.getAll();
        return ApiResponse.ok("Data anggota berhasil diambil", hasil);
    }

    @GetMapping("/getById/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<Anggota>> getById(@PathVariable Long id) {
        Anggota hasil = anggotaService.getById(id);
        return ApiResponse.ok("Data anggota ditemukan", hasil);
    }

    @PutMapping("/update/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<Anggota>> update(@PathVariable Long id, @RequestBody Anggota anggota) {
        Anggota hasil = anggotaService.update(id, anggota);
        return ApiResponse.ok("Data anggota berhasil diperbarui", hasil);
    }

    @DeleteMapping("/deleteById/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<Void>> deleteById(@PathVariable Long id) {
        anggotaService.deleteById(id);
        return ApiResponse.ok("Data anggota berhasil dihapus", null);
    }

    private String pesanError(RuntimeException e) {
        if (e instanceof DataIntegrityViolationException) {
            return "Data duplikat atau tidak valid. Periksa kembali isian Anda.";
        }
        return e.getMessage() == null ? "Terjadi kesalahan. Silakan coba kembali." : e.getMessage();
    }
}
