package com.api.tresvetas.pedidos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.api.tresvetas.common.exception.base.ConflictException;
import com.api.tresvetas.common.exception.base.NotFoundException;
import com.api.tresvetas.pedidos.dto.patch.PedidoPatchDTO;
import com.api.tresvetas.pedidos.dto.response.PedidoResponseDTO;
import com.api.tresvetas.pedidos.entity.Pedido;
import com.api.tresvetas.pedidos.mapper.PedidoMapper;
import com.api.tresvetas.pedidos.repository.LineaPedidoRepository;
import com.api.tresvetas.pedidos.repository.PedidoRepository;
import com.api.tresvetas.proyectos.repository.ProyectoRepository;
import com.api.tresvetas.usuarios.entity.Usuario;
import com.api.tresvetas.usuarios.repository.DireccionRepository;
import com.api.tresvetas.usuarios.repository.PersonaRepository;
import com.api.tresvetas.usuarios.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PedidoServiceImplTest {

    @Mock private PedidoRepository pedidoRepository;
    @Mock private LineaPedidoRepository lineaPedidoRepository;
    @Mock private ProyectoRepository proyectoRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private PersonaRepository personaRepository;
    @Mock private DireccionRepository direccionRepository;
    @Mock private PedidoMapper pedidoMapper;
    @Mock private ValidadorPedido validadorPedido;
    @Mock private GestorStockPedido gestorStockPedido;
    @Mock private GestorEstadoPedido gestorEstadoPedido;
    @Mock private EntityManager entityManager;
    @InjectMocks private PedidoServiceImpl servicio;

    @Test
    @DisplayName("Devuelve falso si el pedido no existe")
    void isOwnerDevuelveFalsoSiNoExiste() {
        // Arrange
        when(pedidoRepository.findById(12)).thenReturn(Optional.empty());

        // Act
        boolean propietario = servicio.isOwner(12, "cliente@ejemplo.test");

        // Assert
        assertEquals(false, propietario);
    }

    @Test
    @DisplayName("Informa de que el pedido no existe al actualizarlo")
    void patchInformaPedidoInexistente() {
        // Arrange
        when(pedidoRepository.findById(12)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> servicio.patch(12, "cliente@ejemplo.test", new PedidoPatchDTO()));
        verify(usuarioRepository, never()).findByEmail(any());
    }

    @Test
    @DisplayName("Rechaza cambiar el estado y el contenido del pedido en una misma operación")
    void patchRechazaEstadoYContenidoSimultaneos() {
        // Arrange
        Pedido pedido = new Pedido();
        Usuario usuario = new Usuario();
        when(pedidoRepository.findById(12)).thenReturn(Optional.of(pedido));
        doNothing().when(entityManager).refresh(pedido, LockModeType.PESSIMISTIC_WRITE);
        when(usuarioRepository.findByEmail("cliente@ejemplo.test")).thenReturn(Optional.of(usuario));

        // Act & Assert
        PedidoPatchDTO dto = new PedidoPatchDTO(1, null, null, "aceptado", null);
        assertThrows(ConflictException.class, () -> servicio.patch(12, "cliente@ejemplo.test", dto));
        verify(gestorEstadoPedido, never()).cambiarEstado(any(), any(), any(), any());
    }

    @Test
    @DisplayName("Aplica el cambio de estado y devuelve el pedido actualizado")
    void patchCambiaEstado() {
        // Arrange
        Pedido pedido = new Pedido();
        Usuario usuario = new Usuario();
        PedidoResponseDTO respuesta = org.mockito.Mockito.mock(PedidoResponseDTO.class);
        when(pedidoRepository.findById(12)).thenReturn(Optional.of(pedido));
        doNothing().when(entityManager).refresh(pedido, LockModeType.PESSIMISTIC_WRITE);
        when(usuarioRepository.findByEmail("cliente@ejemplo.test")).thenReturn(Optional.of(usuario));
        when(pedidoRepository.saveAndFlush(pedido)).thenReturn(pedido);
        when(pedidoMapper.toResponseDTO(pedido)).thenReturn(respuesta);
        doNothing().when(entityManager).refresh(pedido);
        doNothing().when(gestorEstadoPedido).cambiarEstado(pedido, usuario, "aceptado", null);

        // Act
        PedidoResponseDTO resultado = servicio.patch(12, "cliente@ejemplo.test", new PedidoPatchDTO(null, null, null, "aceptado", null));

        // Assert
        assertEquals(respuesta, resultado);
        verify(gestorEstadoPedido).cambiarEstado(pedido, usuario, "aceptado", null);
    }
}