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
import perpusromi.entity.Peminjaman;
import perpusromi.service.PeminjamanService;

@RestController
@RequestMapping("/peminjaman")
public class PeminjamanController {

    @Autowired
    private PeminjamanService peminjamanService;

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<Peminjaman>> add(@RequestBody Peminjaman peminjaman) {
        Peminjaman hasil = peminjamanService.add(peminjaman);
        return ApiResponse.created("Data peminjaman berhasil ditambahkan", hasil);
    }

    @GetMapping("/getAll")
    public ResponseEntity<ApiResponse<List<Peminjaman>>> getAll() {
        List<Peminjaman> hasil = peminjamanService.getAll();
        return ApiResponse.ok("Data peminjaman berhasil diambil", hasil);
    }

    @GetMapping("/getById/{id}")
    public ResponseEntity<ApiResponse<Peminjaman>> getById(@PathVariable Long id) {
        Peminjaman hasil = peminjamanService.getById(id);
        return ApiResponse.ok("Data peminjaman ditemukan", hasil);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ApiResponse<Peminjaman>> update(@PathVariable Long id, @RequestBody Peminjaman peminjaman) {
        Peminjaman hasil = peminjamanService.update(id, peminjaman);
        return ApiResponse.ok("Data peminjaman berhasil diperbarui", hasil);
    }

    @DeleteMapping("/deleteById/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteById(@PathVariable Long id) {
        peminjamanService.deleteById(id);
        return ApiResponse.ok("Data peminjaman berhasil dihapus", null);
    }
}