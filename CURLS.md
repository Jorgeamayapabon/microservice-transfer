# Comandos cURL

Este archivo contiene comandos para probar el microservicio de transferencias.

## Base URL

```bash
BASE_URL="http://localhost:8080"
```

## 1) Crear transferencia

```bash
curl -X POST "$BASE_URL/transferencias" \
  -H "Content-Type: application/json" \
  -d '{
    "origen": "CuentaA",
    "destino": "CuentaB",
    "monto": 100.00,
    "moneda": "USD"
  }'
```

Guarda el `id` que devuelve la respuesta para los siguientes pasos.

## 2) Aceptar transferencia

```bash
TRANSFER_ID="<REEMPLAZAR_ID>"

curl -X PATCH "$BASE_URL/transferencias/$TRANSFER_ID/aceptar"
```

## 3) Rechazar transferencia

```bash
TRANSFER_ID="<REEMPLAZAR_ID>"

curl -X PATCH "$BASE_URL/transferencias/$TRANSFER_ID/rechazar" \
  -H "Content-Type: application/json" \
  -d '{
    "motivoRechazo": "Fondos insuficientes"
  }'
```

## 4) Modificar transferencia (caso permitido)

```bash
TRANSFER_ID="<REEMPLAZAR_ID>"

curl -X PUT "$BASE_URL/transferencias/$TRANSFER_ID" \
  -H "Content-Type: application/json" \
  -d '{
    "origen": "CuentaX",
    "destino": "CuentaY",
    "monto": 200.00,
    "moneda": "EUR"
  }'
```

## 5) Validar regla de negocio: una rechazada no se modifica

1. Rechaza una transferencia con el paso 3.
2. Intenta modificar esa misma transferencia con el paso 4.
3. Debe responder `409 Conflict`.

Ejemplo para ver status code:

```bash
TRANSFER_ID="<ID_RECHAZADA>"

curl -i -X PUT "$BASE_URL/transferencias/$TRANSFER_ID" \
  -H "Content-Type: application/json" \
  -d '{
    "origen": "CuentaX",
    "destino": "CuentaY",
    "monto": 200.00,
    "moneda": "EUR"
  }'
```

## 6) Flujo rápido completo (bash)

Este script crea, acepta, rechaza e intenta modificar para validar el `409`.

```bash
BASE_URL="http://localhost:8080"

CREATE_RESPONSE=$(curl -s -X POST "$BASE_URL/transferencias" \
  -H "Content-Type: application/json" \
  -d '{"origen":"CuentaA","destino":"CuentaB","monto":100.0,"moneda":"USD"}')

TRANSFER_ID=$(python3 -c 'import json,sys; print(json.loads(sys.argv[1])["id"])' "$CREATE_RESPONSE")

echo "CREATE_RESPONSE=$CREATE_RESPONSE"
echo "TRANSFER_ID=$TRANSFER_ID"

ACCEPT_RESPONSE=$(curl -s -X PATCH "$BASE_URL/transferencias/$TRANSFER_ID/aceptar")
echo "ACCEPT_RESPONSE=$ACCEPT_RESPONSE"

REJECT_RESPONSE=$(curl -s -X PATCH "$BASE_URL/transferencias/$TRANSFER_ID/rechazar" \
  -H "Content-Type: application/json" \
  -d '{"motivoRechazo":"Fondos insuficientes"}')
echo "REJECT_RESPONSE=$REJECT_RESPONSE"

MODIFY_STATUS=$(curl -s -o /tmp/modify_response.json -w "%{http_code}" -X PUT "$BASE_URL/transferencias/$TRANSFER_ID" \
  -H "Content-Type: application/json" \
  -d '{"origen":"CuentaX","destino":"CuentaY","monto":200.0,"moneda":"EUR"}')

echo "MODIFY_STATUS=$MODIFY_STATUS"
echo "MODIFY_BODY=$(cat /tmp/modify_response.json)"
```
