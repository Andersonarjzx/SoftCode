# SoftCode — Sistema de Gestão em Java

Sistema desktop de gestão para pequenas lojas, feito em **Java (Swing)** sem nenhuma biblioteca externa. Controla clientes, produtos, estoque e vendas, com dashboard de faturamento.

![Dashboard do SoftCode](docs/dashboard.png)

## ⬇️ Download

**[Baixar SoftCode.jar](https://github.com/Andersonarjzx/SoftCode/releases/latest/download/SoftCode.jar)**

Requer **Java 8 ou superior** ([baixar Java](https://www.java.com/pt-BR/download/)). Depois de baixar, dê dois cliques no arquivo ou rode:

```
java -jar SoftCode.jar
```

O sistema já abre com dados de demonstração. Tudo o que você cadastra fica salvo em `~/.softcode/dados.bin`.

## Funcionalidades

- **Dashboard** — faturamento, número de vendas, ticket médio, valor em estoque, gráfico dos últimos 7 dias, produtos mais vendidos, últimas vendas e alertas de estoque
- **Clientes** — cadastro, edição e exclusão, com quantidade de compras e total gasto por cliente
- **Produtos** — cadastro com categoria, preço, estoque e estoque mínimo; entrada de mercadoria; destaque dos itens que precisam de reposição
- **Vendas** — registro de venda com cálculo automático do total e baixa no estoque (bloqueia vendas sem estoque suficiente)
- **Relatório** — exportação das vendas em CSV (abre direto no Excel)
- Busca instantânea e ordenação por coluna em todas as tabelas

| Clientes | Produtos | Vendas |
|---|---|---|
| ![Clientes](docs/clientes.png) | ![Produtos](docs/produtos.png) | ![Vendas](docs/vendas.png) |

## Tecnologias

Java 8+ · Swing · Java2D (gráficos e ícones desenhados em código) · Serialização para persistência local

## Estrutura

```
src/softcode/
├── App.java            # janela principal, menu lateral e navegação
├── Theme.java          # cores, fontes, botões, tabelas e ícones
├── Database.java       # modelo de dados, regras de negócio e persistência
├── TablePanel.java     # base das telas com tabela e busca
├── DashboardPanel.java # indicadores e gráfico
├── ClientesPanel.java
├── ProdutosPanel.java
└── VendasPanel.java
test/DatabaseTest.java  # testes das regras de negócio
```

## Compilar

Com um JDK 8+ instalado:

```
build.bat      # Windows
./build.sh     # Linux / macOS
```

O arquivo gerado fica em `dist/SoftCode.jar`.

---

Desenvolvido por [Anderson Costa](https://github.com/Andersonarjzx).
