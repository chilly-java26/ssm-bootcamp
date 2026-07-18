#!/bin/bash

# MyBatis Generator 运行脚本
# 用途：一键运行 MyBatis 逆向工程，生成实体类、Mapper 接口和 XML 文件

echo "=========================================="
echo "  MyBatis Generator 逆向工程"
echo "=========================================="
echo ""

# 检查配置文件是否存在
if [ ! -f "src/main/resources/generatorConfig.xml" ]; then
    echo "❌ 错误：找不到配置文件 generatorConfig.xml"
    echo "请确保文件存在：src/main/resources/generatorConfig.xml"
    exit 1
fi

# 提示用户修改数据库密码
echo "⚠️  提示：请确保已修改 generatorConfig.xml 中的数据库密码"
echo ""
read -p "是否继续运行 Generator？(y/n) " -n 1 -r
echo ""

if [[ ! $REPLY =~ ^[Yy]$ ]]; then
    echo "已取消"
    exit 0
fi

echo ""
echo "开始运行 MyBatis Generator..."
echo ""

# 运行 Maven 插件
mvn mybatis-generator:generate

# 检查执行结果
if [ $? -eq 0 ]; then
    echo ""
    echo "=========================================="
    echo "✅ Generator 运行成功！"
    echo "=========================================="
    echo ""
    echo "生成的文件："
    echo "  - src/main/java/com/bootcamp/entity/Employee.java"
    echo "  - src/main/java/com/bootcamp/mapper/EmployeeMapper.java"
    echo "  - src/main/resources/mapper/EmployeeMapper.xml"
    echo ""
    echo "下一步："
    echo "  1. 查看生成的代码"
    echo "  2. 运行测试：mvn test"
    echo "  3. 查看文档：GENERATOR.md"
else
    echo ""
    echo "=========================================="
    echo "❌ Generator 运行失败"
    echo "=========================================="
    echo ""
    echo "常见问题："
    echo "  1. 数据库连接失败：检查 generatorConfig.xml 中的密码"
    echo "  2. 表不存在：运行 sql/init.sql 初始化数据库"
    echo "  3. MySQL 未启动：启动 MySQL 服务"
    echo ""
    exit 1
fi
