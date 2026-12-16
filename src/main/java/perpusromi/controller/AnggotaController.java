package perpusromi.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import perpusromi.common.ApiResponse;
import perpusromi.entity.Anggota;
import perpusromi.service.AnggotaService;

@RestController
@RequestMapping("/anggota")
public class AnggotaController {

    @Autowired
    private AnggotaService anggotaService;

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<Anggota>> add(@RequestBody Anggota anggota) {
        Anggota hasil = anggotaService.add(anggota);
        return ApiResponse.created("Data anggota berhasil ditambahkan", hasil);
    }

    @GetMapping("/getAll")
    public ResponseEntity<ApiResponse<List<Anggota>>> getAll() {
        List<Anggota> hasil = anggotaService.getAll();
        return ApiResponse.ok("Data anggota berhasil diambil", hasil);
    }

    @GetMapping("/getById/{id}")
    public ResponseEntity<ApiResponse<Anggota>> getById(@PathVariable Long id) {
        Anggota hasil = anggotaService.getById(id);
        return ApiResponse.ok("Data anggota ditemukan", hasil);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ApiResponse<Anggota>> update(@PathVariable Long id, @RequestBody Anggota anggota) {
        Anggota hasil = anggotaService.update(id, anggota);
        return ApiResponse.ok("Data anggota berhasil diperbarui", hasil);
    }

    @DeleteMapping("/deleteById/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteById(@PathVariable Long id) {
        anggotaService.deleteById(id);
        return ApiResponse.ok("Data anggota berhasil dihapus", null);
    }
}
