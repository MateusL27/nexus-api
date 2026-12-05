package nexus_api.repository;

import nexus_api.model.Categoria;
import nexus_api.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProdutoRepository extends JpaRepository<Produto, UUID> {

    boolean existsBySku (String sku);

    Optional<Produto> findBySku (String sku);

    List<Produto> findByAtivo (boolean ativo);

    List<Produto> findByNomeContainingIgnoreCase (String nome);

    List<Produto> findByCategoria (Categoria categoria);

    @Query("""
        SELECT p FROM Produto p
        WHERE p.ativo = true
          AND (
               LOWER(p.nome) LIKE LOWER(CONCAT('%', :termo, '%'))
            OR LOWER(p.descricao) LIKE LOWER(CONCAT('%', :termo, '%'))
          )
        """)
    List<Produto> buscarPorTermo(@Param("termo") String termo);


}
