package tn.esprit.autoloc.autolocapi.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.autolocapi.domain.Employe;
import tn.esprit.autoloc.autolocapi.domain.RoleEmploye;
import tn.esprit.autoloc.autolocapi.repository.IEmployeRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeServiceImplTest {

    @Mock
    private IEmployeRepository repository;

    @InjectMocks
    private EmployeServiceImpl service;

    @Test
    void create_ok() {
        Employe e = Employe.builder().nom("Sami").build();
        when(repository.save(e)).thenReturn(e);

        assertSame(e, service.create(e));
    }

    @Test
    void create_invalide_leveException() {
        assertThrows(IllegalArgumentException.class, () -> service.create(new Employe()));
    }

    @Test
    void update_ok() {
        Employe existing = Employe.builder().id(1L).nom("Old").build();
        Employe input = Employe.builder().nom("New").prenom("P").role(RoleEmploye.MANAGER).build();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Employe result = service.update(1L, input);

        assertEquals("New", result.getNom());
        assertEquals(RoleEmploye.MANAGER, result.getRole());
    }
}