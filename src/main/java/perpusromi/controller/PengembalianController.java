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
import perpusromi.entity.Pengembalian;
import perpusromi.service.PengembalianService;

@RestController
@RequestMapping("/pengembalian")
public class PengembalianController {

    @Autowired
    private PengembalianService pengembalianService;

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<Pengembalian>> add(@RequestBody Pengembalian pengembalian) {
        Pengembalian hasil = pengembalianService.add(pengembalian);
        return ApiResponse.created("Data pengembalian berhasil ditambahkan", hasil);
    }

    @GetMapping("/getAll")
    public ResponseEntity<ApiResponse<List<Pengembalian>>> getAll() {
        List<Pengembalian> hasil = pengembalianService.getAll();
        return ApiResponse.ok("Data pengembalian berhasil diambil", hasil);
    }

    @GetMapping("/getById/{id}")
    public ResponseEntity<ApiResponse<Pengembalian>> getById(@PathVariable Long id) {
        Pengembalian hasil = pengembalianService.getById(id);
        return ApiResponse.ok("Data pengembalian ditemukan", hasil);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ApiResponse<Pengembalian>> update(@PathVariable Long id, @RequestBody Pengembalian pengembalian) {
        Pengembalian hasil = pengembalianService.update(id, pengembalian);
        return ApiResponse.ok("Data pengembalian berhasil diperbarui", hasil);
    }

    @DeleteMapping("/deleteById/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteById(@PathVariable Long id) {
        pengembalianService.deleteById(id);
        return ApiResponse.ok("Data pengembalian berhasil dihapus", null);
    }
}