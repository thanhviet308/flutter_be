#!/bin/bash

# Blockchain API Test Script
# Đảm bảo backend đang chạy trên port 8080 trước khi chạy script này

BASE_URL="http://localhost:8080"

echo "=========================================="
echo "Blockchain API Test Script"
echo "=========================================="
echo ""

# Test 1: EVM Balances (Ethereum)
echo "1. Testing EVM Balances (Ethereum Mainnet)..."
echo "URL: $BASE_URL/api/blockchain/evm/balances?address=0xF977814e90dA44bFA03b6295A0616a897441aceC&chainHex=0x1"
curl -s "$BASE_URL/api/blockchain/evm/balances?address=0xF977814e90dA44bFA03b6295A0616a897441aceC&chainHex=0x1" | jq '.' || echo "Error or jq not installed"
echo ""
echo "---"
echo ""

# Test 2: Native Coin Price (Ethereum)
echo "2. Testing Native Coin Price (Ethereum)..."
echo "URL: $BASE_URL/api/blockchain/prices/native?chainId=1"
curl -s "$BASE_URL/api/blockchain/prices/native?chainId=1" | jq '.' || echo "Error or jq not installed"
echo ""
echo "---"
echo ""

# Test 3: Solana Price
echo "3. Testing Solana Price..."
echo "URL: $BASE_URL/api/blockchain/prices/solana"
curl -s "$BASE_URL/api/blockchain/prices/solana" | jq '.' || echo "Error or jq not installed"
echo ""
echo "---"
echo ""

# Test 4: Token Prices (ERC20)
echo "4. Testing Token Prices (USDT on Ethereum)..."
echo "URL: $BASE_URL/api/blockchain/prices/tokens"
curl -s -X POST "$BASE_URL/api/blockchain/prices/tokens" \
  -H "Content-Type: application/json" \
  -d '{"chainId": 1, "addresses": ["0xdac17f958d2ee523a2206206994597c13d831ec7"]}' | jq '.' || echo "Error or jq not installed"
echo ""
echo "---"
echo ""

# Test 5: Solana Balances
echo "5. Testing Solana Balances..."
echo "URL: $BASE_URL/api/blockchain/solana/balances?address=9WzDXwBbmkg8ZTbNMqUxvQRAyrZzDsGYdLVL9zYtAWWM"
curl -s "$BASE_URL/api/blockchain/solana/balances?address=9WzDXwBbmkg8ZTbNMqUxvQRAyrZzDsGYdLVL9zYtAWWM" | jq '.' || echo "Error or jq not installed"
echo ""
echo "=========================================="
echo "Test completed!"
echo "=========================================="

