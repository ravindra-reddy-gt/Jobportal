# 🚀 Quick Start: Deploy to Render.com

## ⚡ Fast Deployment (5 Steps)

### Step 1: Push to GitHub
```bash
git add .
git commit -m "Ready for Render deployment"
git push origin main
```

### Step 2: Create Render Account
1. Go to: https://render.com
2. Sign up with GitHub (free)

### Step 3: Create Database
1. Dashboard → **"New +"** → **"PostgreSQL"**
2. Name: `nexthire-db`
3. Plan: **Free**
4. Click **"Create Database"**
5. **Copy the Internal Database URL**

### Step 4: Deploy Web Service
1. Dashboard → **"New +"** → **"Web Service"**
2. Connect your GitHub repo
3. Settings:
   - **Name**: `nexthire-jobportal`
   - **Build Command**: `./mvnw clean package -DskipTests`
   - **Start Command**: `java -jar target/JobPortalApp-0.0.1-SNAPSHOT.jar`
   - **Plan**: Free

4. **Add Environment Variables**:
   ```
   SPRING_PROFILES_ACTIVE = production
   SPRING_DATASOURCE_URL = (paste Internal Database URL from Step 3)
   APP_BASE_URL = https://nexthire-jobportal.onrender.com
   SPRING_MAIL_USERNAME = your-email@gmail.com
   SPRING_MAIL_PASSWORD = your-gmail-app-password
   ```

5. Click **"Create Web Service"**

### Step 5: Wait & Get URL
- Wait 5-10 minutes for build
- Your URL: `https://nexthire-jobportal.onrender.com`

---

## ⚠️ Important Notes

### Database Type
Render.com free tier uses **PostgreSQL**, not MySQL.

**Option 1: Use PostgreSQL** (Recommended for free tier)
- Update `pom.xml` to use PostgreSQL driver
- Update `application.properties` for PostgreSQL

**Option 2: Use External MySQL**
- Use a free MySQL service (PlanetScale, Railway, etc.)
- Update `SPRING_DATASOURCE_URL` with external MySQL URL

### Free Tier Limitations
- ⚠️ Spins down after 15 min inactivity
- ⚠️ First request after spin-down takes ~30 seconds
- ⚠️ 512MB RAM limit

---

## 📝 Need Help?

See `RENDER_DEPLOYMENT_GUIDE.md` for detailed instructions.

---

## ✅ Your Deployed URL Will Be:
```
https://nexthire-jobportal.onrender.com
```
(Or whatever name you choose)

