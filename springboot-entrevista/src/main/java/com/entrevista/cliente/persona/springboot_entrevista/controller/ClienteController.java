package com.entrevista.cliente.persona.springboot_entrevista.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.entrevista.cliente.persona.springboot_entrevista.dto.ClienteDTO;
import com.entrevista.cliente.persona.springboot_entrevista.entity.Cliente;
import com.entrevista.cliente.persona.springboot_entrevista.entity.Persona;
import com.entrevista.cliente.persona.springboot_entrevista.exception.ResourceNotFoundException;
import com.entrevista.cliente.persona.springboot_entrevista.repository.PersonaRepository;
import com.entrevista.cliente.persona.springboot_entrevista.service.ClienteService;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {
     @Autowired
    private ClienteService clienteService;

     @Autowired
    private PersonaRepository personaRepository;

    @PostMapping
    public ResponseEntity<Cliente> crearCliente(@RequestBody Cliente cliente) {
        try {
            Cliente creado = clienteService.crearCliente(cliente);
            return ResponseEntity.ok(creado);
        } catch (Exception e) {
            throw new RuntimeException("Error al crear el cliente: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<Cliente>> listarClientes() {
        List<Cliente> clientes = clienteService.listarClientes();
        return ResponseEntity.ok(clientes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cliente> obtenerCliente(@PathVariable Long id) {
        Cliente cliente = clienteService.obtenerClientePorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id " + id));
        return ResponseEntity.ok(cliente);
    }

    @GetMapping("/{id}/dto")
    public ResponseEntity<ClienteDTO> obtenerClienteDTO(@PathVariable Long id) {
        Cliente cliente = clienteService.obtenerClientePorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id " + id));
        ClienteDTO clienteDTO = new ClienteDTO();
        clienteDTO.setClienteid(cliente.getClienteid());
        clienteDTO.setNombre(cliente.getPersona().getNombre());
        return ResponseEntity.ok(clienteDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Cliente> actualizarCliente(@PathVariable Long id, @RequestBody Cliente clienteDetalles) {
        Cliente cliente = clienteService.obtenerClientePorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id " + id));

        cliente.setContraseña(clienteDetalles.getContraseña());
        cliente.setEstado(clienteDetalles.getEstado());
        
        if (clienteDetalles.getPersona() != null) {
            Persona personaActual = cliente.getPersona();
            Persona personaNueva = clienteDetalles.getPersona();

            personaActual.setNombre(personaNueva.getNombre());
            personaActual.setGenero(personaNueva.getGenero());
            personaActual.setEdad(personaNueva.getEdad());
            personaActual.setDireccion(personaNueva.getDireccion());
            personaActual.setTelefono(personaNueva.getTelefono());

            // Validar si se intenta cambiar la identificacion
            if (!personaActual.getIdentificacion().equals(personaNueva.getIdentificacion())) {
                // verificar si ya existe otra personaa con esa identificacion DNI
                personaRepository.findByIdentificacion(personaNueva.getIdentificacion()).ifPresent(p -> {
                    throw new RuntimeException(
                            "Ya existe una persona con la identificación " + personaNueva.getIdentificacion());
                });
                personaActual.setIdentificacion(personaNueva.getIdentificacion());
            }
        }

        Cliente actualizado = clienteService.actualizarCliente(cliente);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCliente(@PathVariable Long id) {
        clienteService.eliminarCliente(id);
        return ResponseEntity.noContent().build();
    }
}
