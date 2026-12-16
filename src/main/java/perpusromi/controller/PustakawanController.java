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
import perpusromi.entity.Pustakawan;
import perpusromi.service.PustakawanService;

@RestController
@RequestMapping("/pustakawan")
public class PustakawanController {

    @Autowired
    private PustakawanService pustakawanService;

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<Pustakawan>> add(@RequestBody Pustakawan pustakawan) {
        Pustakawan hasil = pustakawanService.add(pustakawan);
        return ApiResponse.created("Data pustakawan berhasil ditambahkan", hasil);
    }

    @GetMapping("/getAll")
    public ResponseEntity<ApiResponse<List<Pustakawan>>> getAll() {
        List<Pustakawan> hasil = pustakawanService.getAll();
        return ApiResponse.ok("Data pustakawan berhasil diambil", hasil);
    }

    @GetMapping("/getById/{id}")
    public ResponseEntity<ApiResponse<Pustakawan>> getById(@PathVariable Long id) {
        Pustakawan hasil = pustakawanService.getById(id);
        return ApiResponse.ok("Data pustakawan ditemukan", hasil);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ApiResponse<Pustakawan>> update(@PathVariable Long id, @RequestBody Pustakawan pustakawan) {
        Pustakawan hasil = pustakawanService.update(id, pustakawan);
        return ApiResponse.ok("Data pustakawan berhasil diperbarui", hasil);
    }

    @DeleteMapping("/deleteById/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteById(@PathVariable Long id) {
        pustakawanService.deleteById(id);
        return ApiResponse.ok("Data pustakawan berhasil dihapus", null);
    }
}
