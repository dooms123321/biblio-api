package com.biblio.libro;

public class LibroDto {
  public Long idLibro;
  public String titulo;
  public String autor;           // obtenido por join
  public Integer anioPublicacion;
  public String genero;
  public Integer copiasDisponibles;
  public String fechaRegistro;   // YYYY-MM-DD
}
