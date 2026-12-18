# 🛒 Projeto: **MiniShop Checkout**, um fluxo de compra em Java puro (CLI)

> 🎯 **Padrões:** Singleton + Strategy + Facade
> ⏱️ **Tempo estimado:** 2h a 2h30
> 🧰 **Requisitos:** JDK 17+ e um terminal. Sem Spring, Maven, Docker ou banco externo.

---

## 📖 1. Enunciado

Você vai construir o **núcleo de checkout de uma loja online**, rodando no terminal. O cliente monta um carrinho, escolhe **forma de pagamento** e **tipo de frete**, e o sistema calcula o total, valida o estoque, "processa" o pedido e o salva.

O ponto central da atividade é que o código que usa o sistema (o `Main`) **não deve conhecer** a complexidade interna. Ele só chama **uma linha**:

```java
Order order = checkout.placeOrder(cart, PaymentType.PIX, ShippingType.EXPRESS);
```

---

## 🧩 2. Onde cada padrão entra

| Padrão | Onde aplicar | Por quê |
|---|---|---|
| 🔒 **Singleton** | `StoreConfig` e `OrderRepository` | Só pode existir uma configuração da loja e um "banco" de pedidos em memória |
| 🔀 **Strategy** | `PaymentStrategy` (Pix, Cartão, Boleto) e `ShippingStrategy` (Econômico, Expresso, Retirada) | Cada forma tem uma regra de cálculo diferente, e você troca em runtime sem `if/else` gigante |
| 🏛️ **Facade** | `CheckoutFacade` | Esconde a orquestração: estoque → subtotal → frete → pagamento → persistência |

---

## 📋 3. Requisitos funcionais

### 📦 Catálogo e estoque
- [ ] `Product` com `id`, `name`, `price` (use **`BigDecimal`**, nunca `double` para dinheiro) e `stock`
- [ ] Catálogo inicial com ~5 produtos, carregado em memória (pode ser uma lista fixa no `Main` ou num `ProductCatalog`)

### 🛍️ Carrinho
- [ ] `Cart` com adicionar item, remover item e calcular subtotal
- [ ] Cada `CartItem` guarda o produto e a quantidade
- [ ] Adicionar o mesmo produto duas vezes **soma a quantidade**, e para isso o `Cart` deve usar um `Map`

### 💳 Strategy de pagamento (`PaymentStrategy`)

| Tipo | Regra |
|---|---|
| **PIX** | 5% de desconto sobre o subtotal |
| **CARTÃO** | Sem desconto, mas aceita parcelar em até 3x sem juros; acima disso, juros de 2% por parcela extra (até 6x) |
| **BOLETO** | Sem desconto, taxa fixa de R$ 3,50 |

### 🚚 Strategy de frete (`ShippingStrategy`)

| Tipo | Regra |
|---|---|
| **ECONOMY** | R$ 15,00 fixo |
| **EXPRESS** | R$ 30,00 + R$ 2,00 por item |
| **PICKUP** | R$ 0,00 |

> 💡 **Regra extra:** se o subtotal passar do valor `freeShippingThreshold` (lido do `StoreConfig`), o frete ECONOMY é grátis.

### ⚙️ Singleton `StoreConfig`
- [ ] Lê um arquivo `src/test/resources/testconfig.properties` (nome da loja, `freeShippingThreshold`, `maxItemsPerOrder`)
- [ ] Acesso via `StoreConfig.getInstance()`

### 🗄️ Singleton `OrderRepository`
- [ ] Guarda os pedidos num `Map<String, Order>`
- [ ] Métodos: `save(Order)`, `findById(String)` (retorna `Optional<Order>`) e `findAll()`
- [ ] **Persistência simples:** ao salvar, anexe uma linha em `data/orders.csv`

### 🏛️ Facade `CheckoutFacade`
O método `placeOrder(...)` deve, **nesta ordem**:
1. Validar o carrinho (não vazio, respeitando `maxItemsPerOrder`)
2. Validar e baixar o estoque
3. Calcular subtotal, frete e pagamento via Strategies
4. Montar o `Order` imutável
5. Salvar no `OrderRepository`
6. Imprimir um recibo formatado

### 🚨 Exceções customizadas
Crie ao menos **3**:
- `EmptyCartException`
- `OutOfStockException` (com o nome do produto e a quantidade pedida)
- `InvalidOrderException` (por exemplo, limite de itens excedido)

---

## 🏗️ 4. Arquitetura sugerida

```
minishop/
├── config.properties
├── data/
│   └── orders.csv              # gerado em runtime
└── src/
    └── com/minishop/
        ├── Main.java
        ├── config/
        │   └── StoreConfig.java            🔒 Singleton
        ├── model/
        │   ├── Product.java                (record ou classe)
        │   ├── CartItem.java
        │   ├── Cart.java
        │   ├── Order.java
        │   ├── PaymentType.java            (enum)
        │   └── ShippingType.java           (enum)
        ├── strategy/
        │   ├── payment/
        │   │   ├── PaymentStrategy.java    (interface)
        │   │   ├── PixPayment.java
        │   │   ├── CreditCardPayment.java
        │   │   └── BoletoPayment.java
        │   └── shipping/
        │       ├── ShippingStrategy.java   (interface)
        │       ├── EconomyShipping.java
        │       ├── ExpressShipping.java
        │       └── PickupShipping.java
        ├── repository/
        │   └── OrderRepository.java        🔒 Singleton
        ├── service/
        │   ├── InventoryService.java       (estoque)
        │   ├── ReceiptPrinter.java
        │   └── CheckoutFacade.java         🏛️ Facade
        └── exception/
            ├── EmptyCartException.java
            ├── OutOfStockException.java
            └── InvalidOrderException.java
```

### 🧭 Regras de dependência
```
Main ──► CheckoutFacade ──► InventoryService
                       ├──► Strategies (pagamento/frete)
                       ├──► OrderRepository (Singleton)
                       └──► StoreConfig (Singleton)
```
> ⚠️ O `Main` **só** importa `CheckoutFacade`, `Cart`, os enums e `Product`. Se ele importar uma Strategy diretamente, o Facade perdeu o sentido.

---

## 🧱 5. Esqueletos para você se orientar

### 🔀 Strategy: interface + enum que escolhe a implementação
```java
package com.minishop.strategy.payment;

import java.math.BigDecimal;

public interface PaymentStrategy {
    /** Retorna o valor final a pagar, já com descontos/taxas aplicados. */
    BigDecimal calculateTotal(BigDecimal amount);
    String describe();
}
```

```java
package com.minishop.model;

public enum PaymentType {
    PIX, CREDIT_CARD, BOLETO
}
```
> 💭 **Desafio:** onde você instancia a Strategy correta a partir do enum? Pense em um `switch` expression dentro do Facade, ou em um mapa `Map<PaymentType, PaymentStrategy>`. Um método estático em uma `PaymentStrategyFactory` também serve.

### 🔒 Singleton (versão segura e simples: *Initialization-on-demand holder*)
```java
package com.minishop.config;

public final class StoreConfig {

    private StoreConfig() { /* carrega o testconfig.properties aqui */ }

    private static class Holder {
        private static final StoreConfig INSTANCE = new StoreConfig();
    }

    public static StoreConfig getInstance() {
        return Holder.INSTANCE;
    }
}
```
> 📝 Existe também o Singleton via `enum`, que é a forma recomendada pelo livro *Effective Java*. Vale citar no README qual você escolheu e por quê.

### 🏛️ Facade: só a assinatura
```java
public class CheckoutFacade {
    public Order placeOrder(Cart cart, PaymentType payment, ShippingType shipping) {
        // orquestração aqui
    }
}
```

---

## 🔄 6. Guia rápido: Node.js ➜ Java

| Node/JS/TS | Java | 📝 Observação |
|---|---|---|
| `Array` | `List<T>` / `ArrayList<T>` | Sempre declare pelo tipo da interface: `List<Product> list = new ArrayList<>();` |
| `Object` / `Map` | `Map<K,V>` / `HashMap` | `LinkedHashMap` mantém a ordem de inserção |
| `Set` | `Set<T>` / `HashSet` | |
| `arr.map().filter()` | `list.stream().map().filter().toList()` | Streams (Java 16+ tem `.toList()`) |
| `undefined` / `null` | `Optional<T>` | Use no retorno de `findById` |
| `interface` (TS) | `interface` | Em Java ela é **implementada** com `implements` |
| `type`/`enum` TS | `enum` | Em Java, enums podem ter métodos e campos 🔥 |
| `throw new Error()` | `throw new MinhaException()` | Veja a seção abaixo |
| `import x from './x'` | `import com.minishop.x.X;` | O `package` precisa **bater com a pasta** |
| `number` | `int`, `long`, `BigDecimal` | Para dinheiro: **sempre `BigDecimal`** |
| `===` em strings | `.equals()` | `==` compara referência em Java! ⚠️ |
| `JSON.stringify` | não existe nativo | Por isso o CSV neste projeto 😉 |
| `fs.appendFileSync` | `Files.writeString(path, text, StandardOpenOption.APPEND, CREATE)` | Pacote `java.nio.file` |

### ⚠️ Exceptions: a grande diferença
- **Checked** (`extends Exception`): o compilador **obriga** a tratar (`try/catch`) ou declarar (`throws`). `IOException` é o exemplo clássico.
- **Unchecked** (`extends RuntimeException`): não obriga nada, e é o comportamento mais parecido com o JS.

✅ **Sugestão para este projeto:** faça suas exceções de negócio estenderem `RuntimeException`, para o código ficar mais limpo. Já o `IOException` do arquivo, você precisa tratar de verdade, por exemplo capturando e relançando como `UncheckedIOException`.

### 📦 Packages e execução sem build tool
```bash
# Na raiz do projeto: compila tudo para a pasta out/
javac -d out $(find src -name "*.java")

# Executa informando o nome completo da classe (com package)
java -cp out com.minishop.Main
```
> 🪟 No Windows (PowerShell): `javac -d out (Get-ChildItem -Recurse -Filter *.java src).FullName`

### 🎁 Recursos modernos de Java que facilitam sua vida
- `record Product(String id, String name, BigDecimal price) {}` dá construtor, getters, `equals` e `toString` automáticos (equivale a um objeto imutável do TS)
- `switch` com setas: `case PIX -> new PixPayment();`
- `var` para inferência de tipo local
- `String.format("%-20s R$ %8.2f", name, value)` para formatar o recibo

---

## ⏲️ 7. Roteiro sugerido (2h ~ 2h30)

| ⏱️ Tempo | Etapa |
|---|---|
| 0:00 – 0:15 | Criar a estrutura de pastas, os `package` e os enums |
| 0:15 – 0:35 | `Product`, `CartItem`, `Cart` (com `Map`) e as exceptions |
| 0:35 – 1:00 | **Strategy**: interfaces + 3 pagamentos + 3 fretes |
| 1:00 – 1:25 | **Singleton**: `StoreConfig` (com `Properties`) e `OrderRepository` (com CSV) |
| 1:25 – 1:55 | **Facade**: `CheckoutFacade`, `InventoryService` e `Order` |
| 1:55 – 2:15 | `Main` com 3 cenários + recibo |
| 2:15 – 2:30 | README curto explicando onde cada padrão foi usado e por quê |

---

## ✅ 8. Critérios de aceite

Seu `Main` deve demonstrar **3 cenários**:

1. 🟢 **Sucesso com Pix + frete econômico**: imprime o recibo com desconto
2. 🟡 **Sucesso com cartão em 5x + frete expresso**: mostra os juros
3. 🔴 **Falha controlada**: pedir mais itens do que o estoque (ou carrinho vazio) e capturar a exception com mensagem amigável, sem *stack trace* vazando

Verifique também:
- [ ] `StoreConfig.getInstance() == StoreConfig.getInstance()` imprime `true`
- [ ] Nenhum `if (paymentType == ...)` espalhado fora do ponto onde a Strategy é escolhida
- [ ] Nenhum `double` com valores monetários
- [ ] `data/orders.csv` contém os pedidos bem-sucedidos

---

## 🚀 9. Bônus (só se sobrar tempo)

- ⭐ Adicionar um **cupom de desconto** como uma nova Strategy (`DiscountStrategy`)
- ⭐ Fazer o `OrderRepository` **recarregar** os pedidos do CSV ao iniciar
- ⭐ Tornar o Singleton **thread-safe** e testar com 2 threads
- ⭐ Um teste simples com JUnit 5 para uma Strategy

---