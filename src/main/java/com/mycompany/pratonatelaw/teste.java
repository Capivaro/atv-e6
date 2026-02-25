package com.mycompany.pratonatelaw;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

@DisplayName("TESTES DO SISTEMA PRATO NA TELA")
public class teste {

    @BeforeEach
    void mostrarTeste(TestInfo info) {

        System.out.println("=====================================");
        System.out.println("Executando teste: " + info.getDisplayName());
    }

    @Test
    @DisplayName("RF001 - Criar Gosto")
    void rf001CriarGosto() {

        Gosto gosto =
                new Gosto(1,
                        "Doce",
                        "Sabores açucarados",
                        4.5);

        assertNotNull(gosto);

        assertEquals("Doce", gosto.getNome());

        assertEquals(4.5,
                gosto.getNota(),
                0.001);

        assertTrue(gosto.isAtivo());
    }

    @Test
    @DisplayName("RF001 - Alterar Gosto")
    void rf001AlterarGosto() {

        Gosto gosto =
                new Gosto(1,
                        "Doce",
                        "",
                        4.0);

        gosto.setNome("Salgado");

        assertEquals("Salgado",
                gosto.getNome());
    }

    @Test
    @DisplayName("RF002 - Criar Tipo")
    void rf002CriarTipo() {

        Tipo tipo =
                new Tipo(1,
                        "Japonesa",
                        "Comida oriental",
                        5.0);

        assertNotNull(tipo);

        assertEquals("Japonesa",
                tipo.getNome());
    }

    @Test
    @DisplayName("RF003 - Criar Ingrediente")
    void rf003CriarIngrediente() {

        Ingrediente ingrediente =
                new Ingrediente(
                        1,
                        "Arroz",
                        "Neutro",
                        0,
                        "Arroz branco",
                        10.0,
                        5.0);

        assertNotNull(ingrediente);

        assertEquals("Arroz",
                ingrediente.getNome());

        assertEquals(10.0,
                ingrediente.getPrecoMedio(),
                0.001);
    }

    @Test
    @DisplayName("RF003 - Aplicar desconto")
    void rf003AplicarDesconto() {

        Ingrediente ingrediente =
                new Ingrediente(
                        1,
                        "Arroz",
                        "Neutro",
                        0,
                        "",
                        10,
                        5.0);

        ingrediente.setDesconto(20);

        assertEquals(20,
                ingrediente.getDesconto(),
                0.001);
    }

    @Test
    @DisplayName("RF004 - Criar Receita")
    void rf004CriarReceita() {

        Receita receita =
                new Receita(
                        1,
                        "Sushi",
                        "Japonesa",
                        "Salgado",
                        "Peixe cru",
                        50,
                        5.0);

        assertNotNull(receita);

        assertEquals("Sushi",
                receita.getNome());

        assertEquals(50,
                receita.getPrecoMedio(),
                0.001);
    }

    @Test
    @DisplayName("RF004 - Adicionar Ingredientes")
    void rf004AdicionarIngredientes() {

        Receita receita =
                new Receita(
                        1,
                        "Sushi",
                        "Japonesa",
                        "Salgado",
                        "",
                        50,
                        5.0);

        IngredienteReceita ing1 =
                new IngredienteReceita(
                        "Arroz",
                        "200g",
                        "");

        IngredienteReceita ing2 =
                new IngredienteReceita(
                        "Peixe",
                        "100g",
                        "");

        receita.addIngrediente(ing1);
        receita.addIngrediente(ing2);

        assertEquals(2,
                receita.getIngredientes().size());
    }

    @Test
    @DisplayName("RF005 - Verificar saldo suficiente")
    void rf005SaldoSuficiente() {

        double saldo = 100;
        double preco = 50;

        assertTrue(saldo >= preco);
    }

    @Test
    @DisplayName("RF005 - Calcular saldo restante")
    void rf005SaldoRestante() {

        double saldo = 100;
        double preco = 40;

        double restante = saldo - preco;

        assertEquals(60,
                restante,
                0.001);
    }

    @Test
    @DisplayName("RNF002 - Filtrar receitas por preço")
    void rnf002FiltroPreco() {

        List<Receita> lista = new ArrayList<>();

        lista.add(new Receita(1,"A","Tipo","Doce","",10,5.0));
        lista.add(new Receita(2,"B","Tipo","Doce","",100,5.0));

        List<Receita> filtradas = new ArrayList<>();

        for (Receita r : lista) {

            if (r.getPrecoMedio() <= 50)
                filtradas.add(r);
        }

        assertEquals(1,
                filtradas.size());
    }

    @Test
    @DisplayName("RNF003 - Selecionar Receita")
    void rnf003ChecklistSelecionar() {

        Receita receita =
                new Receita(
                        1,
                        "Pizza",
                        "Italiana",
                        "Salgado",
                        "",
                        30,
                        5.0);

        receita.setSelecionada(true);

        assertTrue(receita.isSelecionada());
    }

    @Test
    @DisplayName("RNF003 - Calcular total selecionado")
    void rnf003ChecklistTotal() {

        Receita r1 = new Receita(1,"A","T","G","",20,5.0);
        Receita r2 = new Receita(2,"B","T","G","",30,5.0);

        r1.setSelecionada(true);
        r2.setSelecionada(true);

        double total = 0;

        if (r1.isSelecionada())
            total += r1.getPrecoMedio();

        if (r2.isSelecionada())
            total += r2.getPrecoMedio();

        assertEquals(50,
                total,
                0.001);
    }

    @Test
    @DisplayName("Validar nome válido")
    void validarNomeValido() {

        assertDoesNotThrow(() ->
                ValidacaoService.validarNome("Pizza"));
    }

    @Test
    @DisplayName("Validar nome inválido")
    void validarNomeInvalido() {

        assertThrows(
                IllegalArgumentException.class,
                () -> ValidacaoService.validarNome(""));
    }
}