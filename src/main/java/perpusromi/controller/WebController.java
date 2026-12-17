package perpusromi.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import perpusromi.entity.Anggota;
import perpusromi.entity.Buku;
import perpusromi.entity.Pustakawan;
import perpusromi.exception.ServiceException;
import perpusromi.service.AnggotaService;
import perpusromi.service.BukuService;
import perpusromi.service.PustakawanService;

@Controller
public class WebController {

    @Autowired
    private AnggotaService anggotaService;
    @Autowired
    private BukuService bukuService;
    @Autowired
    private PustakawanService pustakawanService;

    @GetMapping("/")
    public String dashboard(Model model) {
        List<Buku> buku = bukuService.getAll();
        model.addAttribute("jumlahBuku", buku.size());
        model.addAttribute("jumlahAnggota", anggotaService.getAll().size());
        model.addAttribute("jumlahPustakawan", pustakawanService.getAll().size());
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
    public String tambahBuku(Model model) { model.addAttribute("buku", new Buku()); return "buku/form"; }
    @GetMapping("/buku/{id}/edit")
    public String editBuku(@PathVariable Long id, Model model) { model.addAttribute("buku", bukuService.getById(id)); return "buku/form"; }
    @PostMapping("/buku/simpan")
    public String simpanBuku(@ModelAttribute Buku buku, Model model, RedirectAttributes redirect) {
        try { bukuService.add(buku); redirect.addFlashAttribute("success", "Buku berhasil ditambahkan."); return "redirect:/buku"; }
        catch (RuntimeException e) { model.addAttribute("buku", buku); model.addAttribute("error", pesanError(e)); return "buku/form"; }
    }
    @PostMapping("/buku/{id}/simpan")
    public String perbaruiBuku(@PathVariable Long id, @ModelAttribute Buku buku, Model model, RedirectAttributes redirect) {
        try { bukuService.update(id, buku); redirect.addFlashAttribute("success", "Data buku berhasil diperbarui."); return "redirect:/buku"; }
        catch (RuntimeException e) { buku.setId(id); model.addAttribute("buku", buku); model.addAttribute("error", pesanError(e)); return "buku/form"; }
    }
    @PostMapping("/buku/{id}/hapus")
    public String hapusBuku(@PathVariable Long id, RedirectAttributes redirect) {
        try { bukuService.deleteById(id); redirect.addFlashAttribute("success", "Buku berhasil dihapus."); }
        catch (RuntimeException e) { redirect.addFlashAttribute("error", pesanError(e)); }
        return "redirect:/buku";
    }

    @GetMapping("/anggota")
    public String daftarAnggota(Model model) { model.addAttribute("anggotaList", anggotaService.getAll()); return "anggota/list"; }
    @GetMapping("/anggota/tambah")
    public String tambahAnggota(Model model) { model.addAttribute("anggota", new Anggota()); return "anggota/form"; }
    @GetMapping("/anggota/{id}/edit")
    public String editAnggota(@PathVariable Long id, Model model) { model.addAttribute("anggota", anggotaService.getById(id)); return "anggota/form"; }
    @PostMapping("/anggota/simpan")
    public String simpanAnggota(@ModelAttribute Anggota anggota, Model model, RedirectAttributes redirect) {
        try { anggotaService.add(anggota); redirect.addFlashAttribute("success", "Anggota berhasil ditambahkan."); return "redirect:/anggota"; }
        catch (RuntimeException e) { model.addAttribute("anggota", anggota); model.addAttribute("error", pesanError(e)); return "anggota/form"; }
    }
    @PostMapping("/anggota/{id}/simpan")
    public String perbaruiAnggota(@PathVariable Long id, @ModelAttribute Anggota anggota, Model model, RedirectAttributes redirect) {
        try { anggotaService.update(id, anggota); redirect.addFlashAttribute("success", "Data anggota berhasil diperbarui."); return "redirect:/anggota"; }
        catch (RuntimeException e) { anggota.setId(id); model.addAttribute("anggota", anggota); model.addAttribute("error", pesanError(e)); return "anggota/form"; }
    }
    @PostMapping("/anggota/{id}/hapus")
    public String hapusAnggota(@PathVariable Long id, RedirectAttributes redirect) {
        try { anggotaService.deleteById(id); redirect.addFlashAttribute("success", "Anggota berhasil dihapus."); }
        catch (RuntimeException e) { redirect.addFlashAttribute("error", pesanError(e)); }
        return "redirect:/anggota";
    }

    @GetMapping("/pustakawan")
    public String daftarPustakawan(Model model) { model.addAttribute("pustakawanList", pustakawanService.getAll()); return "pustakawan/list"; }
    @GetMapping("/pustakawan/tambah")
    public String tambahPustakawan(Model model) { model.addAttribute("pustakawan", new Pustakawan()); return "pustakawan/form"; }
    @GetMapping("/pustakawan/{id}/edit")
    public String editPustakawan(@PathVariable Long id, Model model) { model.addAttribute("pustakawan", pustakawanService.getById(id)); return "pustakawan/form"; }
    @PostMapping("/pustakawan/simpan")
    public String simpanPustakawan(@ModelAttribute Pustakawan pustakawan, Model model, RedirectAttributes redirect) {
        try { pustakawanService.add(pustakawan); redirect.addFlashAttribute("success", "Pustakawan berhasil ditambahkan."); return "redirect:/pustakawan"; }
        catch (RuntimeException e) { model.addAttribute("pustakawan", pustakawan); model.addAttribute("error", pesanError(e)); return "pustakawan/form"; }
    }
    @PostMapping("/pustakawan/{id}/simpan")
    public String perbaruiPustakawan(@PathVariable Long id, @ModelAttribute Pustakawan pustakawan, Model model, RedirectAttributes redirect) {
        try { pustakawanService.update(id, pustakawan); redirect.addFlashAttribute("success", "Data pustakawan berhasil diperbarui."); return "redirect:/pustakawan"; }
        catch (RuntimeException e) { pustakawan.setId(id); model.addAttribute("pustakawan", pustakawan); model.addAttribute("error", pesanError(e)); return "pustakawan/form"; }
    }
    @PostMapping("/pustakawan/{id}/hapus")
    public String hapusPustakawan(@PathVariable Long id, RedirectAttributes redirect) {
        try { pustakawanService.deleteById(id); redirect.addFlashAttribute("success", "Pustakawan berhasil dihapus."); }
        catch (RuntimeException e) { redirect.addFlashAttribute("error", pesanError(e)); }
        return "redirect:/pustakawan";
    }

    private boolean cocok(String nilai, String kataKunci) { return nilai != null && nilai.toLowerCase().contains(kataKunci); }
    private String pesanError(RuntimeException e) {
        if (e instanceof ServiceException && e.getMessage() != null) return e.getMessage();
        if (e instanceof DataIntegrityViolationException) return "Data duplikat atau tidak valid. Periksa kembali isian Anda.";
        return "Terjadi kesalahan. Silakan coba kembali.";
    }
}
