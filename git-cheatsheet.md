# Git 常用命令速查表

## 基础操作

- git init — 初始化新仓库
- git clone <url> — 克隆远程仓库
- git status — 查看工作区状态
- git add . — 暂存所有修改
- git commit -m "消息" — 提交更改

## 分支管理

- git branch — 查看分支列表
- git branch <name> — 创建新分支
- git checkout <name> — 切换分支
- git checkout -b <name> — 创建并切换分支
- git merge <branch> — 合并分支
- git branch -d <name> — 删除分支

## 远程操作

- git remote add origin <url> — 添加远程仓库
- git push -u origin main — 推送并关联分支
- git pull — 拉取并合并
- git fetch — 获取远程更新（不合并）

## 撤销与回退

- git reset HEAD~1 — 撤销最近一次 commit（保留文件）
- git checkout -- <file> — 丢弃工作区修改
- git stash — 暂存当前修改
- git stash pop — 恢复暂存的修改

## 查看历史

- git log --oneline — 简洁查看提交历史
- git diff — 查看未暂存的修改
- git diff --cached — 查看已暂存的修改
- git blame <file> — 查看文件逐行修改记录

## 标签管理

- git tag <name> — 创建标签
- git tag -a <name> -m "消息" — 创建带注释的标签
- git push origin <tag> — 推送标签到远程

---

> 小贴士：养成频繁 commit、写好 commit message 的好习惯！
