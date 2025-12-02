# Blockchain API Endpoints - Test Guide

Base URL: `http://localhost:8080` (hoặc `http://10.0.2.2:8080` cho Android emulator)

## 1. EVM Balances (Ethereum, BSC, Polygon, etc.)

**GET** `/api/blockchain/evm/balances`

Lấy native balance và ERC20 tokens từ Moralis.

### Parameters:
- `address` (required): Địa chỉ ví EVM (bắt đầu với 0x)
- `chainHex` (required): Chain ID dạng hex (ví dụ: 0x1 cho Ethereum, 0x38 cho BSC)

### Example Requests:

#### Ethereum Mainnet:
```bash
curl "http://localhost:8080/api/blockchain/evm/balances?address=0xF977814e90dA44bFA03b6295A0616a897441aceC&chainHex=0x1"
```

#### BSC (Binance Smart Chain):
```bash
curl "http://localhost:8080/api/blockchain/evm/balances?address=0xF977814e90dA44bFA03b6295A0616a897441aceC&chainHex=0x38"
```

#### Polygon:
```bash
curl "http://localhost:8080/api/blockchain/evm/balances?address=0xF977814e90dA44bFA03b6295A0616a897441aceC&chainHex=0x89"
```

### Response:
```json
{
  "nativeBalance": "1000000000000000000",
  "erc20Balances": [
    {
      "token_address": "0xdac17f958d2ee523a2206206994597c13d831ec7",
      "symbol": "USDT",
      "name": "Tether USD",
      "decimals": 6,
      "balance": "1000000"
    }
  ]
}
```

---

## 2. Solana Balances

**GET** `/api/blockchain/solana/balances`

Lấy native SOL balance và SPL tokens từ Helius.

### Parameters:
- `address` (required): Địa chỉ ví Solana

### Example Request:
```bash
curl "http://localhost:8080/api/blockchain/solana/balances?address=9WzDXwBbmkg8ZTbNMqUxvQRAyrZzDsGYdLVL9zYtAWWM"
```

### Response:
```json
{
  "nativeBalance": "1000000000",
  "splBalances": [
    {
      "mint": "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v",
      "decimals": 6,
      "amount": "1000000"
    }
  ]
}
```

---

## 3. Native Coin Price

**GET** `/api/blockchain/prices/native`

Lấy giá và % thay đổi 24h của native coin từ CoinGecko.

### Parameters:
- `chainId` (required): Chain ID (1=Ethereum, 56=BSC, 137=Polygon, etc.)

### Supported Chain IDs:
- `1` - Ethereum
- `56` - Binance Smart Chain
- `137` - Polygon
- `43114` - Avalanche
- `250` - Fantom
- `42161` - Arbitrum
- `10` - Optimism

### Example Requests:

#### Ethereum:
```bash
curl "http://localhost:8080/api/blockchain/prices/native?chainId=1"
```

#### BSC:
```bash
curl "http://localhost:8080/api/blockchain/prices/native?chainId=56"
```

#### Polygon:
```bash
curl "http://localhost:8080/api/blockchain/prices/native?chainId=137"
```

### Response:
```json
{
  "price": 2500.50,
  "priceChange24h": 2.5
}
```

---

## 4. Token Prices (ERC20)

**POST** `/api/blockchain/prices/tokens`

Lấy giá và % thay đổi 24h của các ERC20 tokens từ Moralis và CoinGecko.

### Request Body:
```json
{
  "chainId": 1,
  "addresses": [
    "0xdac17f958d2ee523a2206206994597c13d831ec7",
    "0xa0b86991c6218b36c1d19d4a2e9eb0ce3606eb48"
  ]
}
```

### Example Request:
```bash
curl -X POST "http://localhost:8080/api/blockchain/prices/tokens" \
  -H "Content-Type: application/json" \
  -d '{
    "chainId": 1,
    "addresses": [
      "0xdac17f958d2ee523a2206206994597c13d831ec7",
      "0xa0b86991c6218b36c1d19d4a2e9eb0ce3606eb48"
    ]
  }'
```

### Response:
```json
{
  "0xdac17f958d2ee523a2206206994597c13d831ec7": {
    "price": 1.0,
    "priceChange24h": 0.1
  },
  "0xa0b86991c6218b36c1d19d4a2e9eb0ce3606eb48": {
    "price": 1.0,
    "priceChange24h": 0.05
  }
}
```

---

## 5. Solana Price

**GET** `/api/blockchain/prices/solana`

Lấy giá và % thay đổi 24h của SOL từ CoinGecko.

### Example Request:
```bash
curl "http://localhost:8080/api/blockchain/prices/solana"
```

### Response:
```json
{
  "price": 150.25,
  "priceChange24h": 3.2
}
```

---

## 6. SPL Token Prices

**POST** `/api/blockchain/prices/spl`

Lấy giá các SPL tokens từ CoinGecko.

### Request Body:
```json
{
  "addresses": [
    "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v",
    "Es9vMFrzaCERmJfrF4H2FYD4KCoNkY11McCe8BenwNYB"
  ]
}
```

### Example Request:
```bash
curl -X POST "http://localhost:8080/api/blockchain/prices/spl" \
  -H "Content-Type: application/json" \
  -d '{
    "addresses": [
      "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v",
      "Es9vMFrzaCERmJfrF4H2FYD4KCoNkY11McCe8BenwNYB"
    ]
  }'
```

### Response:
```json
{
  "epjfwdd5aufqssqem2qn1xzybapc8g4weggkzwytdt1v": 1.0,
  "es9vmfrzaermjfrf4h2fyd4kconky11mcce8benwnyb": 1.0
}
```

---

## 7. Asset Platforms (Networks)

**GET** `/api/blockchain/networks/asset-platforms`

Lấy danh sách asset platforms từ CoinGecko.

### Example Request:
```bash
curl "http://localhost:8080/api/blockchain/networks/asset-platforms"
```

### Response:
```json
[
  {
    "id": "ethereum",
    "chain_identifier": 1,
    "name": "Ethereum"
  },
  {
    "id": "binance-smart-chain",
    "chain_identifier": 56,
    "name": "BNB Smart Chain"
  }
]
```

---

## Test với Postman hoặc Browser

### 1. Test EVM Balances (Browser):
```
http://localhost:8080/api/blockchain/evm/balances?address=0xF977814e90dA44bFA03b6295A0616a897441aceC&chainHex=0x1
```

### 2. Test Native Price (Browser):
```
http://localhost:8080/api/blockchain/prices/native?chainId=1
```

### 3. Test Solana Price (Browser):
```
http://localhost:8080/api/blockchain/prices/solana
```

---

## Chain Hex Mapping

| Chain | Chain ID | Chain Hex |
|-------|----------|-----------|
| Ethereum | 1 | 0x1 |
| BSC | 56 | 0x38 |
| Polygon | 137 | 0x89 |
| Avalanche | 43114 | 0xa86a |
| Fantom | 250 | 0xfa |
| Arbitrum | 42161 | 0xa4b1 |
| Optimism | 10 | 0xa |

---

## Lưu ý

1. **Backend phải đang chạy** trên port 8080
2. **API Keys** phải được cấu hình trong `application.properties`:
   - `app.moralis.api_key` - Moralis API key
   - `app.helius.api_key` - Helius API key
   - CoinGecko không cần API key (free tier)
3. **Test addresses**:
   - Ethereum: `0xF977814e90dA44bFA03b6295A0616a897441aceC` (Binance hot wallet)
   - Solana: `9WzDXwBbmkg8ZTbNMqUxvQRAyrZzDsGYdLVL9zYtAWWM`
4. Nếu backend không chạy, sẽ nhận lỗi connection refused

---

## Quick Test Script (bash)

Tạo file `test_apis.sh`:

```bash
#!/bin/bash

BASE_URL="http://localhost:8080"

echo "1. Testing EVM Balances (Ethereum)..."
curl "$BASE_URL/api/blockchain/evm/balances?address=0xF977814e90dA44bFA03b6295A0616a897441aceC&chainHex=0x1"

echo -e "\n\n2. Testing Native Price (Ethereum)..."
curl "$BASE_URL/api/blockchain/prices/native?chainId=1"

echo -e "\n\n3. Testing Solana Price..."
curl "$BASE_URL/api/blockchain/prices/solana"

echo -e "\n\n4. Testing Token Prices..."
curl -X POST "$BASE_URL/api/blockchain/prices/tokens" \
  -H "Content-Type: application/json" \
  -d '{"chainId": 1, "addresses": ["0xdac17f958d2ee523a2206206994597c13d831ec7"]}'
```

Chạy: `chmod +x test_apis.sh && ./test_apis.sh`

