# 🚀 COMPLETE STARTUP GUIDE - Fix All Errors

## Which Error Are You Getting?

### Error 1: ERR_CONNECTION_REFUSED
**Meaning:** Application is NOT running
**Solution:** Start the application (see below)

### Error 2: ERR_TOO_MANY_REDIRECTS  
**Meaning:** Redirect loop (browser cache issue)
**Solution:** Clear browser cache (see below)

---

## ✅ STEP-BY-STEP SOLUTION:

### STEP 1: START THE APPLICATION

**Option A: Using IDE (Easiest)**
1. Open your IDE (Eclipse/IntelliJ)
2. Open the project
3. Find `JobPortalAppApplication.java`
4. Right-click → "Run As" → "Java Application"
5. **Wait for:** "Started JobPortalAppApplication in X.XXX seconds"
6. **Keep the console window open!**

**Option B: Using Command Line**
1. Open Command Prompt or PowerShell
2. Navigate to project:
   ```
   cd "C:\Users\admin\Downloads\JobPortalApp-main\JobPortalApp-main"
   ```
3. Run:
   ```
   mvn spring-boot:run
   ```
4. **Wait for:** "Started JobPortalAppApplication"
5. **Keep the terminal open!**

### STEP 2: CHECK APPLICATION IS RUNNING

Look in the console for:
```
Started JobPortalAppApplication in X.XXX seconds
```

If you see errors:
- **Database connection error?** → Check MySQL is running
- **Port already in use?** → Change port in `application.properties`
- **Compilation errors?** → Fix errors first

### STEP 3: CLEAR BROWSER CACHE (CRITICAL!)

**This fixes redirect loops!**

1. Press `Ctrl + Shift + Delete`
2. Select:
   - ✅ Cookies and other site data
   - ✅ Cached images and files
3. Time range: **"All time"**
4. Click **"Clear data"**
5. **Close ALL browser windows**
6. **Restart browser**

### STEP 4: TEST IN INCOGNITO MODE

1. Press `Ctrl + Shift + N` (Chrome) or `Ctrl + Shift + P` (Firefox)
2. Go to: `http://localhost:8081/home`
3. **Should work now!**

---

## 🔍 TROUBLESHOOTING:

### If Application Won't Start:

**Check 1: MySQL is Running**
- Open MySQL Workbench or Command Line
- Verify database `jpadb` exists
- Check username: `root`, password: `Root`

**Check 2: Port 8081 is Available**
- If port is in use, change in `application.properties`:
  ```
  server.port=8082
  ```

**Check 3: Java Version**
- Must be Java 17
- Check: `java -version`

**Check 4: Maven is Installed**
- If using command line, Maven must be installed
- Or use IDE to run instead

### If Pages Still Don't Work:

**Test These URLs:**
1. `http://127.0.0.1:8081/home` (IP instead of localhost)
2. `http://localhost:8081/register` (test register)
3. `http://localhost:8081/login` (test login)

**Check Console Logs:**
- Look for any errors in the console
- Check for database connection errors
- Check for port conflicts

---

## ✅ CURRENT CONFIGURATION (All Correct):

### SecurityConfig.java
- ✅ All public pages permitted
- ✅ Login page: `/login` - permitted
- ✅ Login processing: `/doLogin` - permitted
- ✅ No redirect loops in code

### AuthController.java
- ✅ Simple method - just returns "login"
- ✅ No redirects

### login.html
- ✅ Form action: `@{/doLogin}`
- ✅ Method: POST

---

## 🎯 QUICK CHECKLIST:

- [ ] Application is running (see "Started" message)
- [ ] Browser cache cleared (ALL time)
- [ ] Testing in incognito mode
- [ ] MySQL is running
- [ ] Port 8081 is available
- [ ] No errors in console

---

## 📝 SUMMARY:

1. **Start application** (IDE or command line)
2. **Wait for "Started" message**
3. **Clear browser cache** (ALL time)
4. **Test in incognito mode**
5. **Should work now!**

The configuration is correct. The issue is either:
- Application not running → Start it
- Browser cache → Clear it

