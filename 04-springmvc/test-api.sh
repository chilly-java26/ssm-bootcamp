#!/bin/bash

# API 测试脚本
# 用途：快速测试所有 RESTful 接口

BASE_URL="http://localhost:8080"
TOKEN=""

echo "=========================================="
echo "  SSM Bootcamp API 测试"
echo "=========================================="
echo ""

# 1. 健康检查
echo "1. 健康检查"
curl -s $BASE_URL/health | python3 -m json.tool
echo -e "\n"

# 2. 获取 Token
echo "2. 获取 Token"
RESPONSE=$(curl -s $BASE_URL/public/token)
echo $RESPONSE | python3 -m json.tool
TOKEN=$(echo $RESPONSE | python3 -c "import sys, json; print(json.load(sys.stdin)['data']['token'])")
echo "Token: $TOKEN"
echo -e "\n"

# 3. 查询所有员工
echo "3. 查询所有员工"
curl -s -H "Authorization: Bearer $TOKEN" $BASE_URL/employees | python3 -m json.tool
echo -e "\n"

# 4. 新增员工
echo "4. 新增员工"
curl -s -X POST \
     -H "Authorization: Bearer $TOKEN" \
     -H "Content-Type: application/json" \
     -d '{"name":"测试员工","department":"测试部","salary":11000}' \
     $BASE_URL/employees | python3 -m json.tool
echo -e "\n"

# 5. 根据 ID 查询员工
echo "5. 根据 ID 查询员工"
curl -s -H "Authorization: Bearer $TOKEN" $BASE_URL/employees/1 | python3 -m json.tool
echo -e "\n"

# 6. 条件查询员工
echo "6. 条件查询员工"
curl -s -H "Authorization: Bearer $TOKEN" \
     "$BASE_URL/employees/search?department=研发部&minSalary=10000" | python3 -m json.tool
echo -e "\n"

# 7. 测试 Token 拦截器（无 Token）
echo "7. 测试 Token 拦截器（无 Token，应该返回 401）"
curl -s $BASE_URL/employees | python3 -m json.tool
echo -e "\n"

echo "=========================================="
echo "  测试完成"
echo "=========================================="
