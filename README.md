# 校园二手交易平台管理系统

需要 JDK 17 或 21、Maven，以及用于启动静态前端的 Python 3。

在仓库根目录运行：

```powershell
mvn -f campus-trade-backend/pom.xml clean package
java -jar campus-trade-backend/target/campus-trade-1.0.0.jar
```

首次启动会创建 SQLite 数据库并加载演示数据。访问 http://localhost:8080/api/health 检查后端。

另开一个终端，在仓库根目录运行：

```powershell
python -m http.server 8765 --bind 127.0.0.1 --directory frontend
```

在浏览器打开 http://localhost:8765/ 。演示账号可使用 admin / admin123 或 zhangsan / 123456。
