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
import perpusromi.entity.Pustakawan;
import perpusromi.exception.ServiceException;
import perpusromi.service.PustakawanService;

@ExtendWith(MockitoExtension.class)
class PustakawanControllerTest {

    @Mock
    private PustakawanService pustakawanService;

    @InjectMocks
    private PustakawanController pustakawanController;

    private Pustakawan contoh() {
        Pustakawan data = new Pustakawan();
        data.setId(1L);
        data.setNik("87654321");
        data.setNama("Siti Rahma");
        data.setBagian("Layanan");
        data.setSubBagian("Sirkulasi");
        data.setNoTelepon("081298765432");
        data.setEmail("siti@perpus.id");
        return data;
    }

    @Test
    void getAll_berhasil() {
        when(pustakawanService.getAll()).thenReturn(List.of(contoh()));

        ResponseEntity<ApiResponse<List<Pustakawan>>> response = pustakawanController.getAll();

        assertEquals(200, response.getStatusCode().value());
        assertEquals(200, response.getBody().getStatus().getResponseCode());
        assertEquals(1, response.getBody().getData().size());
        verify(pustakawanService).getAll();
    }

    @Test
    void add_berhasil() {
        Pustakawan input = contoh();
        when(pustakawanService.add(input)).thenReturn(input);

        ResponseEntity<ApiResponse<Pustakawan>> response = pustakawanController.add(input);

        assertEquals(201, response.getStatusCode().value());
        assertEquals(201, response.getBody().getStatus().getResponseCode());
        assertEquals("Siti Rahma", response.getBody().getData().getNama());
        verify(pustakawanService).add(input);
    }

    @Test
    void getById_tidakDitemukan_melemparServiceException() {
        when(pustakawanService.getById(99L))
                .thenThrow(new ServiceException("Pustakawan dengan id 99 tidak ditemukan"));

        ServiceException ex = assertThrows(ServiceException.class,
                () -> pustakawanController.getById(99L));
        assertEquals("Pustakawan dengan id 99 tidak ditemukan", ex.getMessage());
        verify(pustakawanService).getById(99L);
    }
}
