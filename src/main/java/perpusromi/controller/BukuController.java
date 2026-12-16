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
import perpusromi.entity.Buku;
import perpusromi.service.BukuService;

@RestController
@RequestMapping("/buku")
public class BukuController {

    @Autowired
    private BukuService bukuService;

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<Buku>> add(@RequestBody Buku buku) {
        Buku hasil = bukuService.add(buku);
        return ApiResponse.created("Data buku berhasil ditambahkan", hasil);
    }

    @GetMapping("/getAll")
    public ResponseEntity<ApiResponse<List<Buku>>> getAll() {
        List<Buku> hasil = bukuService.getAll();
        return ApiResponse.ok("Data buku berhasil diambil", hasil);
    }

    @GetMapping("/getById/{id}")
    public ResponseEntity<ApiResponse<Buku>> getById(@PathVariable Long id) {
        Buku hasil = bukuService.getById(id);
        return ApiResponse.ok("Data buku ditemukan", hasil);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ApiResponse<Buku>> update(@PathVariable Long id, @RequestBody Buku buku) {
        Buku hasil = bukuService.update(id, buku);
        return ApiResponse.ok("Data buku berhasil diperbarui", hasil);
    }

    @DeleteMapping("/deleteById/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteById(@PathVariable Long id) {
        bukuService.deleteById(id);
        return ApiResponse.ok("Data buku berhasil dihapus", null);
    }
}
