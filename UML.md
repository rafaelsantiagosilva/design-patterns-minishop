# UML

## Diagrama de Classes

```mermaid
classDiagram
    %% ============ ENTRADA ============
    class Main {
        +main(String[] args)$ void
    }

    %% ============ FACADE ============
    class CheckoutFacade {
        <<Facade>>
        -StoreConfig config
        -OrderRepository repository
        -InventoryService inventory
        -ReceiptPrinter printer
        +CheckoutFacade(InventoryService inventory)
        +CheckoutFacade(StoreConfig, OrderRepository, InventoryService, ReceiptPrinter)
        +placeOrder(Cart, PaymentType, ShippingType) Order
        +placeOrder(Cart, PaymentType, ShippingType, int installments) Order
        -validateCart(Cart) void
        -paymentFor(PaymentType, int) PaymentStrategy
        -shippingFor(ShippingType) ShippingStrategy
    }

    %% ============ SINGLETONS ============
    class StoreConfig {
        <<Singleton>>
        -Properties props
        -StoreConfig(Properties props)
        +getInstance()$ StoreConfig
        +forTesting(Properties)$ StoreConfig
        +getStoreName() String
        +getFreeShippingThreshold() BigDecimal
        +getMaxItemsPerOrder() int
    }

    class OrderRepository {
        <<Singleton>>
        -Map~String,Order~ orders
        -Path csvPath
        -OrderRepository(Path csvPath)
        +getInstance()$ OrderRepository
        +forTesting(Path)$ OrderRepository
        +save(Order) void
        +findById(String) Optional~Order~
        +findAll() List~Order~
    }

    %% ============ SERVICES ============
    class InventoryService {
        -Map~String,Integer~ stock
        +addStock(Product, int) void
        +available(String productId) int
        +reserve(Cart) void
    }

    class ReceiptPrinter {
        -PrintStream out
        +ReceiptPrinter(PrintStream out)
        +format(Order) String
        +print(Order) void
    }

    %% ============ MODEL ============
    class Product {
        <<record>>
        +String id
        +String name
        +BigDecimal price
    }

    class CartItem {
        <<record>>
        +Product product
        +int quantity
        +subtotal() BigDecimal
        +plus(CartItem) CartItem
    }

    class Cart {
        -Map~String,CartItem~ items
        +add(Product, int) void
        +remove(String productId) void
        +getItems() List~CartItem~
        +subtotal() BigDecimal
        +totalQuantity() int
        +isEmpty() boolean
    }

    class Order {
        <<record>>
        +String id
        +LocalDateTime createdAt
        +List~CartItem~ items
        +PaymentType paymentType
        +int installments
        +ShippingType shippingType
        +BigDecimal subtotal
        +BigDecimal paymentAdjustment
        +BigDecimal shippingCost
        +BigDecimal total
    }

    class PaymentType {
        <<enumeration>>
        PIX
        CREDIT_CARD
        BOLETO
    }

    class ShippingType {
        <<enumeration>>
        ECONOMY
        EXPRESS
        PICKUP
    }

    %% ============ STRATEGY: PAGAMENTO ============
    class PaymentStrategy {
        <<interface>>
        +calculateTotal(BigDecimal subtotal) BigDecimal
        +describe() String
    }
    class PixPayment
    class CreditCardPayment {
        -int installments
        +CreditCardPayment(int installments)
        +getInstallments() int
    }
    class BoletoPayment

    %% ============ STRATEGY: FRETE ============
    class ShippingStrategy {
        <<interface>>
        +calculate(int totalItems, BigDecimal subtotal) BigDecimal
        +describe() String
    }
    class EconomyShipping {
        -BigDecimal freeThreshold
        +EconomyShipping(BigDecimal freeThreshold)
    }
    class ExpressShipping
    class PickupShipping

    %% ============ EXCEPTIONS ============
    class MiniShopException {
        <<abstract>>
    }
    class EmptyCartException
    class InvalidOrderException
    class OutOfStockException {
        -String productName
        -int requested
        -int available
    }

    %% ============ RELAÇÕES ============
    Main ..> CheckoutFacade : usa
    Main ..> Cart : monta
    Main ..> InventoryService : carrega estoque

    CheckoutFacade --> StoreConfig
    CheckoutFacade --> OrderRepository
    CheckoutFacade --> InventoryService
    CheckoutFacade --> ReceiptPrinter
    CheckoutFacade ..> PaymentStrategy : escolhe via switch
    CheckoutFacade ..> ShippingStrategy : escolhe via switch
    CheckoutFacade ..> Order : cria
    CheckoutFacade ..> PaymentType
    CheckoutFacade ..> ShippingType

    PaymentStrategy <|.. PixPayment
    PaymentStrategy <|.. CreditCardPayment
    PaymentStrategy <|.. BoletoPayment
    ShippingStrategy <|.. EconomyShipping
    ShippingStrategy <|.. ExpressShipping
    ShippingStrategy <|.. PickupShipping

    Cart "1" *-- "0..*" CartItem
    CartItem --> Product
    Order "1" *-- "1..*" CartItem
    OrderRepository "1" o-- "0..*" Order
    InventoryService ..> Cart : lê itens
    ReceiptPrinter ..> Order : formata

    RuntimeException <|-- MiniShopException
    MiniShopException <|-- EmptyCartException
    MiniShopException <|-- InvalidOrderException
    MiniShopException <|-- OutOfStockException
    InventoryService ..> OutOfStockException : lança
    CreditCardPayment ..> InvalidOrderException : lança
```

## Diagram de Sequência

```mermaid
sequenceDiagram
    autonumber
    actor Main
    participant F as CheckoutFacade
    participant I as InventoryService
    participant P as PaymentStrategy
    participant S as ShippingStrategy
    participant R as OrderRepository
    participant T as ReceiptPrinter

    Main->>F: placeOrder(cart, CREDIT_CARD, EXPRESS, 5)
    F->>F: validateCart(cart)
    Note right of F: carrinho vazio gera EmptyCartException<br/>acima do limite gera InvalidOrderException
    F->>I: reserve(cart)
    Note right of I: valida TODOS os itens e só então baixa<br/>sem estoque gera OutOfStockException
    F->>F: paymentFor e shippingFor via switch
    F->>P: calculateTotal(subtotal)
    P-->>F: valor ajustado
    F->>S: calculate(totalItems, subtotal)
    S-->>F: frete
    F->>F: monta Order imutável
    F->>R: save(order)
    R-->>F: salvo em memória e no CSV
    F->>T: print(order)
    F-->>Main: Order
```