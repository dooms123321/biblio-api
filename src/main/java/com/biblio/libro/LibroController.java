package com.biblio.libro;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/libros")
@CrossOrigin
public class LibroController {
  private final LibroRepository repo;
  public LibroController(LibroRepository repo){ this.repo = repo; }

  @PostMapping
  public void crear(@RequestParam String titulo, @RequestParam(required=false) String sinopsis){
    repo.crearLibro(titulo, sinopsis);
  }

  @GetMapping("/buscar")
  public List<LibroDto> buscar(@RequestParam String q){
    return repo.buscar(q);
  }

  @PutMapping("/{idEdicion}/copias")
  public void actualizarCopias(@PathVariable long idEdicion, @RequestParam int copias){
    repo.actualizarCopias(idEdicion, copias);
  }

  @DeleteMapping("/{idLibro}")
  public void eliminar(@PathVariable long idLibro){
    repo.eliminarLibro(idLibro);
  }

  @GetMapping("/low-stock")
  public List<LibroDto> lowStock(@RequestParam(defaultValue="3") int umbral){
    return repo.lowStock(umbral);
  }
}
