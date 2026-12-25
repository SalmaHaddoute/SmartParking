
package smartparking.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

// Interface générique pour les opérations CRUD
public interface Repository<T, ID> {

    // Ajouter un élément
    void save(T entity) throws SQLException;

    // Chercher un élément par son ID
    Optional<T> findById(ID id) throws SQLException;

    // Récupérer tous les éléments
    List<T> findAll() throws SQLException;

    // Modifier un élément
    void update(T entity) throws SQLException;

    // Supprimer un élément
    void delete(ID id) throws SQLException;
}
