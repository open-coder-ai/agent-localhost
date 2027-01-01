# warehouse

Keeps stock balances. Reads movements from Kafka, books them in the database,
announces items that fall below their reorder level, and answers balance queries.

## Run

    gradle bootJar
    DB_URL=jdbc:oracle:thin:@//dbhost:1521/FREEPDB1 DB_USER=warehouse DB_PASSWORD=... \
    KAFKA_BOOTSTRAP_SERVERS=localhost:9092 \
    java -jar build/libs/warehouse-1.6.0.jar

## Environment

| Variable | Default | Meaning |
|---|---|---|
| `HTTP_PORT` | 8080 | HTTP port |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | required | database |
| `DB_DRIVER` | oracle.jdbc.OracleDriver | JDBC driver |
| `KAFKA_BOOTSTRAP_SERVERS` | required | brokers |
| `CONSUMER_GROUP` | warehouse | consumer group |
| `MOVEMENTS_TOPIC` | warehouse.movements | input |
| `LOW_STOCK_TOPIC` | warehouse.low-stock | output |
| `DEAD_LETTER_TOPIC` | warehouse.movements.dlt | messages that cannot be read |
| `STOCKTAKE_TOPIC` | warehouse.stocktakes | stocktake counts |
| `ADJUSTMENT_TOPIC` | warehouse.adjustments | balance changes made by counts |
| `DEFAULT_REORDER_LEVEL` | 10 | level for new items |

## Messages

Movements come from the handheld scanners and the packing stations, several
producers, each keyed by its own device id:

    {"movementId": "7f3c...", "sku": "BOLT-M8", "quantity": -4, "deviceId": "scan-03"}

## Rules

A movement adds its quantity to the balance in the database; a count replaces it,
and the adjustment's `difference` is counted minus previous. Low stock is judged
against the item's `reorder_level`. Count times are stored and shown in UTC.

## HTTP

`POST /stock/{sku}/write-offs` with `{"writeOffId": "w-5", "quantity": 3, "reason": "damaged"}` takes goods
out of the stock and tells accounting on `ADJUSTMENT_TOPIC` → 201; the same number again → 200, nothing changes.

`GET /stock/{sku}` → `{"sku","quantity","reorderLevel","updatedAt"}`, 404 if unknown.
`GET /stock/{sku}/counts` → the last ten counts, newest first.

Stocktake counts (keyed by SKU):

    {"countId": "c-17", "sku": "BOLT-M8", "counted": 40,
     "countedAt": "2026-12-20T14:00:00+01:00", "countedBy": "scan-03", "note": "shelf B2"}
