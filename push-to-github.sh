#!/bin/bash
# GitHub 推送脚本

echo "======================================"
echo "  推送到 GitHub"
echo "======================================"
echo ""
echo "仓库地址：https://github.com/EC-GST/MoneyKeeper-optimized.git"
echo ""

# 提示输入 GitHub 用户名和 Token
read -p "请输入您的 GitHub 用户名：" GITHUB_USER
read -sp "请输入您的 GitHub Token（https://github.com/settings/tokens）：" GITHUB_TOKEN
echo ""

# 设置 Git 用户信息
git config user.email "developer@example.com"
git config user.name "Developer"

# 提交更改
git add .
git commit -m "优化版本：AndroidX 迁移 + Room 升级 + 性能优化"

# 推送到 GitHub
echo ""
echo "正在推送到 GitHub..."
git push https://${GITHUB_USER}:${GITHUB_TOKEN}@github.com/EC-GST/MoneyKeeper-optimized.git master -f

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ 推送成功！"
    echo ""
    echo "克隆地址："
    echo "https://github.com/EC-GST/MoneyKeeper-optimized.git"
    echo ""
    echo "在本地电脑执行："
    echo "git clone https://github.com/EC-GST/MoneyKeeper-optimized.git"
else
    echo ""
    echo "❌ 推送失败，请检查 Token 是否正确"
fi
