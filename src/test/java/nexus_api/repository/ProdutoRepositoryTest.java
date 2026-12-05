package nexus_api.repository;

import nexus_api.model.Categoria;
import nexus_api.model.Produto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ProdutoRepositoryTest {

    private static final String SKU_PADRAO = "SKU-001";
    private static final String SKU_INEXISTENTE = "SKU-999";
    private static final String NOME_PADRAO = "Teclado Mecânico";
    private static final String DESCRICAO_PADRAO = "Switch red compacto para setup";
    private static final BigDecimal PRECO_PADRAO = new BigDecimal("299.90");
    private static final Categoria CATEGORIA_PADRAO = Categoria.ELETRODOMESTICOS;

    @Autowired
    ProdutoRepository produtoRepository;

    @Test
    @DisplayName("Deve retornar true quando existir produto com o SKU informado")
    void deveRetornarTrueQuandoSkuExistir() {
        produtoRepository.saveAndFlush(novoProduto());

        assertTrue(produtoRepository.existsBySku(SKU_PADRAO));
    }

    @Test
    @DisplayName("Deve retornar false quando não existir produto com o SKU informado")
    void deveRetornarFalseQuandoSkuNaoExistir() {
        assertFalse(produtoRepository.existsBySku(SKU_INEXISTENTE));
    }

    @Test
    @DisplayName("Deve retornar produto quando encontrado por SKU")
    void deveRetornarProdutoQuandoEncontradoPorSku() {
        produtoRepository.saveAndFlush(novoProduto());

        Optional<Produto> resultado = produtoRepository.findBySku(SKU_PADRAO);

        assertTrue(resultado.isPresent());
        assertEquals(SKU_PADRAO, resultado.get().getSku());
    }

    @Test
    @DisplayName("Deve retornar Optional vazio quando não encontrar produto por SKU")
    void deveRetornarVazioQuandoNaoEncontrarPorSku() {
        Optional<Produto> resultado = produtoRepository.findBySku(SKU_INEXISTENTE);

        assertTrue(resultado.isEmpty());
    }

    @Test
    @DisplayName("Deve retornar apenas produtos ativos quando buscar por ativo true")
    void deveRetornarApenasProdutosAtivos() {
        salvarProdutoAtivoEInativo();

        List<Produto> ativos = produtoRepository.findByAtivo(true);

        assertFalse(ativos.isEmpty());
        assertTrue(ativos.stream().allMatch(Produto::isAtivo));
    }

    @Test
    @DisplayName("Deve retornar apenas produtos inativos quando buscar por ativo false")
    void deveRetornarApenasProdutosInativos() {
        salvarProdutoAtivoEInativo();

        List<Produto> inativos = produtoRepository.findByAtivo(false);

        assertFalse(inativos.isEmpty());
        assertTrue(inativos.stream().noneMatch(Produto::isAtivo));
    }

    @Test
    @DisplayName("Deve retornar produtos ignorando maiúsculas e minúsculas no nome")
    void deveRetornarProdutosPorNomeIgnorandoCase() {
        produtoRepository.saveAndFlush(novoProduto());

        List<Produto> encontrados = produtoRepository.findByNomeContainingIgnoreCase("teclado");

        assertFalse(encontrados.isEmpty());
        assertTrue(encontrados.stream().anyMatch(p -> SKU_PADRAO.equals(p.getSku())));
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando nenhum nome corresponder ao filtro")
    void deveRetornarListaVaziaQuandoNomeNaoCorresponder() {
        List<Produto> encontrados = produtoRepository.findByNomeContainingIgnoreCase("ProdutoInexistenteXYZ");

        assertTrue(encontrados.isEmpty());
    }

    @Test
    @DisplayName("Deve retornar produtos pela categoria informada")
    void deveRetornarProdutosPorCategoria() {
        produtoRepository.saveAndFlush(novoProduto());

        Produto outraCategoria = novoProduto();
        outraCategoria.setSku("SKU-002");
        outraCategoria.setNome("Cadeira Gamer");
        outraCategoria.setCategoria(Categoria.GAMES);
        produtoRepository.saveAndFlush(outraCategoria);

        List<Produto> encontrados = produtoRepository.findByCategoria(CATEGORIA_PADRAO);

        assertFalse(encontrados.isEmpty());
        assertTrue(encontrados.stream().allMatch(p -> CATEGORIA_PADRAO.equals(p.getCategoria())));
    }

    @Test
    @DisplayName("Deve buscar por termo no nome ou descrição apenas em produtos ativos")
    void deveBuscarPorTermoApenasEmProdutosAtivos() {
        produtoRepository.saveAndFlush(novoProduto());

        Produto porDescricao = novoProduto();
        porDescricao.setSku("SKU-003");
        porDescricao.setNome("Mouse Sem Fio");
        porDescricao.setDescricao("Ideal para setup ergonômico");
        produtoRepository.saveAndFlush(porDescricao);

        Produto inativoComTermo = novoProduto();
        inativoComTermo.setSku("SKU-004");
        inativoComTermo.setNome("Teclado Antigo");
        inativoComTermo.setAtivo(false);
        produtoRepository.saveAndFlush(inativoComTermo);

        List<Produto> porNome = produtoRepository.buscarPorTermo("mecânico");
        List<Produto> porDesc = produtoRepository.buscarPorTermo("ergonômico");

        assertEquals(1, porNome.size());
        assertEquals(SKU_PADRAO, porNome.getFirst().getSku());

        assertEquals(1, porDesc.size());
        assertEquals("SKU-003", porDesc.getFirst().getSku());
    }

    @Test
    @DisplayName("Deve retornar lista vazia na busca por termo quando não houver correspondência")
    void deveRetornarVazioNaBuscaPorTermoSemCorrespondencia() {
        produtoRepository.saveAndFlush(novoProduto());

        List<Produto> resultado = produtoRepository.buscarPorTermo("termo-que-nao-existe");

        assertTrue(resultado.isEmpty());
    }

    private void salvarProdutoAtivoEInativo() {
        Produto ativo = novoProduto();
        ativo.setAtivo(true);

        Produto inativo = novoProduto();
        inativo.setSku("SKU-INATIVO");
        inativo.setNome("Produto Inativo");
        inativo.setAtivo(false);

        produtoRepository.saveAndFlush(ativo);
        produtoRepository.saveAndFlush(inativo);
    }

    private Produto novoProduto() {
        Produto produto = new Produto();
        produto.setSku(SKU_PADRAO);
        produto.setNome(NOME_PADRAO);
        produto.setDescricao(DESCRICAO_PADRAO);
        produto.setPreco(PRECO_PADRAO);
        produto.setCategoria(CATEGORIA_PADRAO);
        produto.setAtivo(true);
        return produto;
    }
}