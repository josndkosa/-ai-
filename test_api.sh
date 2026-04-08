#!/bin/bash

echo "======== 测试管理端API连通性 ========"
curl -v -H "X-API-SECRET: ecstudy_api_secret_2024" -H "Accept: application/json" -H "Content-Type: application/json" "http://localhost:8081/api/auth/external-check-access?externalUserId=1&systemCode=wwy"

echo ""
echo ""
echo "======== 测试使用User-Agent ========"
curl -v -H "X-API-SECRET: ecstudy_api_secret_2024" -H "Accept: application/json" -H "Content-Type: application/json" -H "User-Agent: curl/7.64.1" "http://localhost:8081/api/auth/external-check-access?externalUserId=1&systemCode=wwy"

echo ""
echo ""
echo "======== 测试使用accept-charset ========"
curl -v -H "X-API-SECRET: ecstudy_api_secret_2024" -H "Accept: application/json" -H "Accept-Charset: utf-8" -H "Content-Type: application/json" "http://localhost:8081/api/auth/external-check-access?externalUserId=1&systemCode=wwy"

echo ""
echo ""
echo "======== 测试使用URL编码参数 ========"
curl -v -H "X-API-SECRET: ecstudy_api_secret_2024" -H "Accept: application/json" -H "Content-Type: application/json" "http://localhost:8081/api/auth/external-check-access?externalUserId=1&systemCode=wwy" 