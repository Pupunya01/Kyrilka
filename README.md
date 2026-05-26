# Микросервисное приложение: Python + Java

Приложение состоит из двух независимых микросервисов, взаимодействующих по HTTP:
- **Python-сервис** (FastAPI) — принимает запросы от пользователя, выполняет валидацию и оркестрирует вызов Java-сервиса
- **Java-сервис** (Spring Boot) — выполняет расчёт стоимости с учётом скидок и налогов

## Предметная область

**Система расчёта стоимости заказа интернет-магазина**

Пользователь отправляет список товаров с категориями, типом клиента и промокодом. 
Python-сервис валидирует данные, затем отправляет их Java-сервису для расчёта итоговой стоимости 
с применением скидок и налогов.

### Бизнес-логика

#### Скидки по типу клиента:
- `regular` — 0%
- `premium` — 10%
- `vip` — 20%

#### Промокод:
- `SAVE15` — дополнительные 15% скидки

#### Налоговые ставки по категориям:
- `electronics` — 10%
- `clothing` — 5%
- `food` — 3%
- `books` — 0%

---

## Структура проекта

```
/workspace
├── docker-compose.yml          # Конфигурация для запуска всех сервисов
├── python-service/
│   ├── Dockerfile              # Docker-образ для Python-сервиса
│   ├── main.py                 # FastAPI приложение
│   └── requirements.txt        # Python зависимости
└── java-service/
    ├── Dockerfile              # Docker-образ для Java-сервиса
    ├── pom.xml                 # Maven конфигурация
    └── src/
        └── main/
            ├── java/com/microservice/pricecalculator/
            │   ├── PriceCalculatorApplication.java
            │   ├── controller/
            │   │   └── PriceCalculatorController.java
            │   ├── dto/
            │   │   ├── CalculationItemRequest.java
            │   │   ├── CalculatedItemResponse.java
            │   │   ├── PriceCalculationRequest.java
            │   │   └── PriceCalculationResponse.java
            │   └── service/
            │       └── PriceCalculatorService.java
            └── resources/
                └── application.yml
```

---

## Требования

- Docker и Docker Compose
- Java 17+ (для локальной сборки Java-сервиса)
- Python 3.11+ (для локального запуска Python-сервиса)

---

## Запуск приложения

### 1. Сборка и запуск через Docker Compose

```bash
cd /workspace
docker-compose up --build
```

После запуска сервисы будут доступны:
- Python-сервис: http://localhost:8080
- Java-сервис: http://localhost:8081

### 2. Проверка работоспособности

```bash
# Проверка Python-сервиса
curl http://localhost:8080/health

# Проверка Java-сервиса
curl http://localhost:8081/api/health
```

---

## API Документация (Swagger/OpenAPI)

Оба сервиса предоставляют Swagger UI для интерактивной документации:

- **Python-сервис**: http://localhost:8080/docs
- **Java-сервис**: http://localhost:8081/swagger-ui.html

---

## Примеры запросов

### 1. Расчёт стоимости заказа

**POST** `http://localhost:8080/api/process`

```json
{
  "items": [
    {
      "name": "Laptop",
      "price": 999.99,
      "quantity": 1,
      "category": "electronics"
    },
    {
      "name": "T-Shirt",
      "price": 29.99,
      "quantity": 3,
      "category": "clothing"
    },
    {
      "name": "Python Programming Book",
      "price": 49.99,
      "quantity": 2,
      "category": "books"
    }
  ],
  "customer_type": "premium",
  "promo_code": "SAVE15"
}
```

**Ответ:**

```json
{
  "items": [
    {
      "name": "Laptop",
      "base_price": 999.99,
      "quantity": 1,
      "subtotal": 999.99,
      "discount_applied": 227.5,
      "final_subtotal": 772.49
    },
    {
      "name": "T-Shirt",
      "base_price": 29.99,
      "quantity": 3,
      "subtotal": 89.97,
      "discount_applied": 20.47,
      "final_subtotal": 69.5
    },
    {
      "name": "Python Programming Book",
      "base_price": 49.99,
      "quantity": 2,
      "subtotal": 99.98,
      "discount_applied": 22.75,
      "final_subtotal": 77.23
    }
  ],
  "total_base_amount": 1189.94,
  "total_discount": 270.72,
  "tax_amount": 115.62,
  "final_total": 1034.84,
  "customer_type": "premium",
  "currency": "USD"
}
```

### 2. Получение списка категорий

**GET** `http://localhost:8080/api/categories`

```json
{
  "categories": ["electronics", "clothing", "food", "books"],
  "descriptions": {
    "electronics": "Electronic devices and gadgets (10% tax)",
    "clothing": "Apparel and accessories (5% tax)",
    "food": "Food and beverages (3% tax)",
    "books": "Books and publications (0% tax)"
  }
}
```

### 3. Health Check

**GET** `http://localhost:8080/health`

```json
{
  "status": "healthy",
  "service": "python-product-service",
  "version": "1.0.0",
  "java_service_available": true
}
```

---

## Схема взаимодействия

```
┌─────────────┐      ┌──────────────────┐      ┌──────────────────┐
│  Пользователь│─────▶│  Python-сервис   │─────▶│   Java-сервис    │
│             │◀─────│  (FastAPI:8080)  │◀─────│ (Spring:8081)    │
└─────────────┘      └──────────────────┘      └──────────────────┘
                           │                        │
                           ▼                        ▼
                    Валидация данных         Расчёт стоимости
                    Оркестрация запроса      Скидки + Налоги
```

---

## Endpoints

### Python-сервис (Port 8080)

| Метод | Endpoint | Описание |
|-------|----------|----------|
| GET | `/health` | Проверка работоспособности сервиса |
| POST | `/api/process` | Обработка заказа и расчёт стоимости |
| GET | `/api/categories` | Получение списка категорий товаров |

### Java-сервис (Port 8081)

| Метод | Endpoint | Описание |
|-------|----------|----------|
| GET | `/health` | Проверка работоспособности сервиса |
| POST | `/api/calculate` | Расчёт стоимости с учётом скидок и налогов |
| GET | `/api/tax-rates` | Получение налоговых ставок по категориям |

---

## Остановка приложения

```bash
docker-compose down
```

Для полной очистки (включая образы):

```bash
docker-compose down --rmi all
```

---

## Авторы

Курсовая работа: Разработка микросервисного приложения на Python и Java с межсервисным взаимодействием
