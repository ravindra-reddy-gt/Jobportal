# 🚀 How to Start the Application

## Problem: ERR_CONNECTION_REFUSED
This error means the application is **not running**. You need to start it first.

## ✅ Steps to Start Application:

### Method 1: Using Maven (Recommended)

1. **Open Terminal/Command Prompt** in the project directory:
   ```
   C:\Users\admin\Downloads\JobPortalApp-main\JobPortalApp-main
   ```

2. **Clean and Compile:**
   ```bash
   mvn clean compile
   ```

3. **Start the Application:**
   ```bash
   mvn spring-boot:run
   ```

4. **Wait for startup** - You should see:
   ```
   Started JobPortalAppApplication in X.XXX seconds
   ```

5. **Then open browser:**
   - Go to: `http://localhost:8081/home`
   - Or: `http://localhost:8081/login`

### Method 2: Using IDE (Eclipse/IntelliJ)

1. **Open the project** in your IDE
2. **Find the main class:** `JobPortalAppApplication.java`
3. **Right-click** on the file
4. **Select:** "Run As" → "Java Application"
5. **Wait for startup**
6. **Open browser** to `http://localhost:8081/home`

### Method 3: Using Maven Wrapper (if available)

```bash
./mvnw clean spring-boot:run
```

## ⚠️ Important Checks:

### 1. Check if MySQL is Running
The application needs MySQL database. Make sure:
- MySQL is installed
- MySQL service is running
- Database `jpadb` exists
- Username: `root`, Password: `Root`

### 2. Check if Port 8081 is Available
If port 8081 is already in use:
- Stop the other application using port 8081
- Or change port in `application.properties`:
  ```
  server.port=8082
  ```

### 3. Check Java Version
Make sure you have Java 17 installed:
```bash
java -version
```

## 🔍 Troubleshooting:

### If Maven is not found:
1. Install Maven: https://maven.apache.org/download.cgi
2. Add Maven to PATH
3. Or use Maven wrapper: `./mvnw`

### If Database Connection Error:
1. Check MySQL is running
2. Verify database `jpadb` exists
3. Check username/password in `application.properties`

### If Port Already in Use:
1. Find process using port 8081:
   ```bash
   netstat -ano | findstr :8081
   ```
2. Kill the process or change port

## ✅ After Starting:

1. **Wait for:** "Started JobPortalAppApplication"
2. **Open browser** in **incognito mode** (`Ctrl + Shift + N`)
3. **Go to:** `http://localhost:8081/home`
4. **Should work now!**

## 📝 Quick Start Command:

```bash
# Navigate to project directory
cd "C:\Users\admin\Downloads\JobPortalApp-main\JobPortalApp-main"

# Clean and start
mvn clean spring-boot:run
```

Then open `http://localhost:8081/home` in your browser!

