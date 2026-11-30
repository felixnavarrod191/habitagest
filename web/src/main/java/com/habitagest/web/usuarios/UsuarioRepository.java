package com.habitagest.web.usuarios;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UsuarioRepository extends MongoRepository<Usuario, String> {

    Optional<Usuario> findByUsuario(String usuario);

    boolean existsByUsuario(String usuario);

    boolean existsByDocumento(String documento);

    long countByRolAndActivo(com.habitagest.web.seguridad.Rol rol, boolean activo);
}
