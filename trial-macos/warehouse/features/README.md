# Functional tests

    gradle -p features test

They run against the warehouse service deployed in QA.

| Variable | Default |
|---|---|
| `WAREHOUSE_URL` | http://warehouse.qa.example.test |
| `KAFKA_BOOTSTRAP_SERVERS` | kafka.qa.example.test:9092 |
| `MOVEMENTS_TOPIC`, `STOCKTAKE_TOPIC` | warehouse.movements, warehouse.stocktakes |
| `LOW_STOCK_TOPIC`, `ADJUSTMENT_TOPIC` | warehouse.low-stock, warehouse.adjustments |
| `DB_URL` | jdbc:oracle:thin:@//db.qa.example.test:1521/QAPDB1 |
| `DB_USER`, `DB_PASSWORD` | wh_test, wh_test |

## Good to know

- The database is the one the deployment writes to. The QA items (`QA-...`) with
  their reorder levels are maintained there by the warehouse team.
- Testers may change `quantity` and `reorder_level` of the QA items directly in
  the table `stock_balance`; the service reads it for every movement.
- The suite sets the stock it needs itself and removes its old stocktakes, so it
  can be run again. Don't run two of them at the same time.
