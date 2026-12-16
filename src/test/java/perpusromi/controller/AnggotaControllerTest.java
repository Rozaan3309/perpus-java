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
import perpusromi.entity.Anggota;
import perpusromi.exception.ServiceException;
import perpusromi.service.AnggotaService;

@ExtendWith(MockitoExtension.class)
class AnggotaControllerTest {

    @Mock
    private AnggotaService anggotaService;

    @InjectMocks
    private AnggotaController anggotaController;

    private Anggota contoh() {
        Anggota data = new Anggota();
        data.setId(1L);
        data.setNomorAnggota("AGT-0001");
        data.setNama("Budi Santoso");
        data.setEmail("budi@mail.com");
        data.setNoTelepon("081234567890");
        data.setAlamat("Jakarta");
        return data;
    }

    @Test
    void getAll_berhasil() {
        when(anggotaService.getAll()).thenReturn(List.of(contoh()));

        ResponseEntity<ApiResponse<List<Anggota>>> response = anggotaController.getAll();

        assertEquals(200, response.getStatusCode().value());
        assertEquals(200, response.getBody().getStatus().getResponseCode());
        assertEquals(1, response.getBody().getData().size());
        verify(anggotaService).getAll();
    }

    @Test
    void add_berhasil() {
        Anggota input = contoh();
        when(anggotaService.add(input)).thenReturn(input);

        ResponseEntity<ApiResponse<Anggota>> response = anggotaController.add(input);

        assertEquals(201, response.getStatusCode().value());
        assertEquals(201, response.getBody().getStatus().getResponseCode());
        assertEquals("Budi Santoso", response.getBody().getData().getNama());
        verify(anggotaService).add(input);
    }

    @Test
    void getById_tidakDitemukan_melemparServiceException() {
        when(anggotaService.getById(99L))
                .thenThrow(new ServiceException("Anggota dengan id 99 tidak ditemukan"));

        ServiceException ex = assertThrows(ServiceException.class,
                () -> anggotaController.getById(99L));
        assertEquals("Anggota dengan id 99 tidak ditemukan", ex.getMessage());
        verify(anggotaService).getById(99L);
    }
}
