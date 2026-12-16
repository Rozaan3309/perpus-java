package perpusromi.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import perpusromi.common.ApiResponse;
import perpusromi.entity.Buku;
import perpusromi.exception.ServiceException;
import perpusromi.service.BukuService;

@ExtendWith(MockitoExtension.class)
class BukuControllerTest {

    @Mock
    private BukuService bukuService;

    @InjectMocks
    private BukuController bukuController;

    private Buku contoh() {
        Buku data = new Buku();
        data.setId(1L);
        data.setIsbn("978-602-0000-01");
        data.setJudul("Pemrograman Java");
        data.setPenulis("Andi Wijaya");
        data.setPenerbit("Elex Media");
        data.setTahunTerbit(2022);
        data.setStok(5);
        return data;
    }

    @Test
    void getAll_berhasil() {
        when(bukuService.getAll()).thenReturn(List.of(contoh()));

        ResponseEntity<ApiResponse<List<Buku>>> response = bukuController.getAll();

        assertEquals(200, response.getStatusCode().value());
        assertEquals(200, response.getBody().getStatus().getResponseCode());
        assertEquals(1, response.getBody().getData().size());
        verify(bukuService).getAll();
    }

    @Test
    void add_berhasil() {
        Buku input = contoh();
        when(bukuService.add(input)).thenReturn(input);

        ResponseEntity<ApiResponse<Buku>> response = bukuController.add(input);

        assertEquals(201, response.getStatusCode().value());
        assertEquals(201, response.getBody().getStatus().getResponseCode());
        assertEquals("Pemrograman Java", response.getBody().getData().getJudul());
        verify(bukuService).add(input);
    }

    @Test
    void getById_tidakDitemukan_melemparServiceException() {
        when(bukuService.getById(99L))
                .thenThrow(new ServiceException("Buku dengan id 99 tidak ditemukan"));

        ServiceException ex = assertThrows(ServiceException.class,
                () -> bukuController.getById(99L));
        assertEquals("Buku dengan id 99 tidak ditemukan", ex.getMessage());
        verify(bukuService).getById(99L);
    }
}
