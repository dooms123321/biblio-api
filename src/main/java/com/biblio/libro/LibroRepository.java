package com.biblio.libro;

import org.springframework.jdbc.core.*;
import org.springframework.stereotype.Repository;
import java.sql.ResultSet;
import java.util.List;

@Repository
public class LibroRepository {
  private final JdbcTemplate jdbc;
  public LibroRepository(JdbcTemplate jdbc){ this.jdbc = jdbc; }

  private RowMapper<LibroDto> map = (ResultSet rs, int i) -> {
    var l = new LibroDto();
    l.idLibro = rs.getLong("id_libro");
    l.titulo = rs.getString("titulo");
    l.autor  = rs.getString("autor");
    l.anioPublicacion = (Integer)rs.getObject("anio_publicacion");
    l.genero = rs.getString("genero");
    l.copiasDisponibles = (Integer)rs.getObject("copias_disponibles");
    l.fechaRegistro = rs.getString("fecha_registro");
    return l;
  };

  public int crearLibro(String titulo, String sinopsis){
    return jdbc.update("INSERT INTO libro (titulo, sinopsis) VALUES (?, ?)", titulo, sinopsis);
  }

  public List<LibroDto> buscar(String q){
    String sql = """
      SELECT l.id_libro,
             l.titulo,
             (SELECT a.nombre FROM libro_autor la JOIN autor a ON a.id_autor=la.id_autor
               WHERE la.id_libro=l.id_libro FETCH FIRST 1 ROWS ONLY) AS autor,
             (SELECT e.anio_publicacion FROM edicion e WHERE e.id_libro=l.id_libro
               FETCH FIRST 1 ROWS ONLY) AS anio_publicacion,
             (SELECT g.nombre FROM libro_genero lg JOIN genero g ON g.id_genero=lg.id_genero
               WHERE lg.id_libro=l.id_libro FETCH FIRST 1 ROWS ONLY) AS genero,
             (SELECT MIN(e.copias_disponibles) FROM edicion e WHERE e.id_libro=l.id_libro) AS copias_disponibles,
             TO_CHAR(l.fecha_registro,'YYYY-MM-DD') AS fecha_registro
      FROM libro l
      WHERE UPPER(l.titulo) LIKE UPPER(?) OR EXISTS (
         SELECT 1 FROM libro_autor la JOIN autor a ON a.id_autor=la.id_autor
          WHERE la.id_libro=l.id_libro AND UPPER(a.nombre) LIKE UPPER(?))
      ORDER BY l.titulo
    """;
    String like = "%" + q + "%";
    return jdbc.query(sql, map, like, like);
  }

  public int actualizarCopias(long idEdicion, int copias){
    return jdbc.update("UPDATE edicion SET copias_disponibles=? WHERE id_edicion=?", copias, idEdicion);
  }

  public int eliminarLibro(long idLibro){
    return jdbc.update("DELETE FROM libro WHERE id_libro=?", idLibro);
  }

  public List<LibroDto> lowStock(int umbral){
    String sql = """
      SELECT l.id_libro,
             l.titulo,
             (SELECT a.nombre FROM libro_autor la JOIN autor a ON a.id_autor=la.id_autor
               WHERE la.id_libro=l.id_libro FETCH FIRST 1 ROWS ONLY) AS autor,
             (SELECT e.anio_publicacion FROM edicion e WHERE e.id_libro=l.id_libro FETCH FIRST 1 ROWS ONLY) AS anio_publicacion,
             (SELECT g.nombre FROM libro_genero lg JOIN genero g ON g.id_genero=lg.id_genero
               WHERE lg.id_libro=l.id_libro FETCH FIRST 1 ROWS ONLY) AS genero,
             (SELECT MIN(e.copias_disponibles) FROM edicion e WHERE e.id_libro=l.id_libro) AS copias_disponibles,
             TO_CHAR(l.fecha_registro,'YYYY-MM-DD') AS fecha_registro
      FROM libro l
      WHERE EXISTS (SELECT 1 FROM edicion e WHERE e.id_libro=l.id_libro AND e.copias_disponibles <= ?)
      ORDER BY 6 ASC NULLS LAST
    """;
    return jdbc.query(sql, map, umbral);
  }
}
