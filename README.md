# Warung POS

An event-driven Point of Sale (POS) microservices system built with **Spring Boot 4**, **PostgreSQL**, and **Apache Kafka**.

## Architecture

- **`inventory-service` (`:8081`)** — Manages products, multi-unit conversions (e.g., `Sachet`, `Renteng`, `Dus`), unit pricing, stock movements, and restock recommendations.
- **`transaction-service` (`:8082`)** — Validates stock synchronously against `inventory-service`, processes checkout payments, generates invoices, and publishes completed transaction events to Kafka.
- **PostgreSQL** — Schema-isolated database for inventory and transaction data.
- **Apache Kafka** — Asynchronously deducts product stock and records `OUT` stock movements after a transaction commits.

## Tech Stack

- Java 21 & Spring Boot 4
- Apache Kafka
- PostgreSQL
- Docker & Docker Compose

## Quick Start

1. **Build and start all containers:**
   ```bash
   docker compose up --build -d
   ```

2. **Verify running services:**
   ```bash
   docker compose ps
   ```

3. **Rebuild a single service after code changes:**
   ```bash
   docker compose up --build -d inventory-service
   docker compose up --build -d transaction-service
   ```

## Default Credentials

| Role | Username | Password | Access |
| :--- | :--- | :--- | :--- |
| **Admin** | `admin` | `admin123` | Product management, pricing, restock, and recommendations |
| **Cashier** | `kasir` | `kasir123` | Transaction checkout and sales history |

## API Endpoints

### Inventory Service (`http://localhost:8081`)

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/products` | Create a new product with initial units |
| `GET` | `/api/products` | List all products and their units |
| `POST` | `/api/products/units` | Add a new unit conversion to an existing product |
| `PATCH` | `/api/products/units/price` | Update the selling price of a product unit |
| `POST` | `/api/products/restock` | Add incoming stock using a specific unit |
| `GET` | `/api/products/{id}/movements` | View stock movement history for a product |
| `GET` | `/api/products/restock-recommendations` | Get products at or below minimum stock threshold |

#### Example: Create Product (`POST /api/products`)
```json
{
  "skuCode": "IDM-AYB-01",
  "name": "Indomie Ayam Bawang",
  "baseUnit": "Pcs",
  "stockQty": 100,
  "minStock": 20,
  "units": [
    { "unitName": "Pcs", "conversionQty": 1, "sellPrice": 3500 },
    { "unitName": "Dus", "conversionQty": 40, "sellPrice": 132000 }
  ]
}
```

#### Example: Add Product Unit (`POST /api/products/units`)
```json
{
  "productId": "e897597d-2d1f-49f4-b88d-7d1393798b88",
  "unitName": "Renteng",
  "conversionQty": 10,
  "sellPrice": 34000
}
```

#### Example: Update Unit Price (`PATCH /api/products/units/price`)
```json
{
  "productId": "e897597d-2d1f-49f4-b88d-7d1393798b88",
  "productUnitId": "a47f43e2-246a-4d3f-bc96-d05f66c1e434",
  "sellPrice": 135000
}
```

### Transaction Service (`http://localhost:8082`)

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/transactions` | Process a checkout transaction (`CASH`, `QRIS`, `TRANSFER`) |
| `GET` | `/api/transactions` | List all transactions ordered by newest |
| `GET` | `/api/transactions/{invoiceNo}` | Get transaction details by invoice number |

#### Example: Create Transaction (`POST /api/transactions`)
```json
{
  "paymentMethod": "QRIS",
  "paidAmount": 150000,
  "items": [
    {
      "productId": "e897597d-2d1f-49f4-b88d-7d1393798b88",
      "productUnitId": "a47f43e2-246a-4d3f-bc96-d05f66c1e434",
      "qty": 1
    }
  ]
}
```

#### Example: Create Transaction (`POST /api/transactions`)

**Request Body:**
```json
{
  "paymentMethod": "QRIS",
  "paidAmount": 400000,
  "items": [
    {
      "productId": "e897597d-2d1f-49f4-b88d-7d1393798b88",
      "productUnitId": "a47f43e2-246a-4d3f-bc96-d05f66c1e434",
      "qty": 3
    }
  ]
}
```

**Response (`200 OK`):**
```json
{
  "success": true,
  "message": "Transaksi berhasil diproses",
  "data": {
    "id": "fdc57278-c327-4b92-9d5d-fffafa1ddc64",
    "invoiceNo": "INV-20261215205414-47ED",
    "paymentMethod": "QRIS",
    "totalAmount": 396000.00,
    "paidAmount": 400000.00,
    "changeAmount": 4000.00,
    "cashierName": "kasir",
    "createdAt": "2026-12-15T20:54:14.812345",
    "items": [
      {
        "id": "2cc57a86-782f-46c4-a030-e05c6e5b4277",
        "productId": "e897597d-2d1f-49f4-b88d-7d1393798b88",
        "productUnitId": "a47f43e2-246a-4d3f-bc96-d05f66c1e434",
        "productName": "Indomie Ayam Bawang",
        "unitName": "Dus",
        "qty": 3,
        "conversionQty": 40,
        "unitPrice": 132000.00,
        "subtotal": 396000.00
      }
    ]
  }
}
```