# 🚀 Render.com Deployment Guide for NextHire

## Step-by-Step Deployment Instructions

### Prerequisites
1. GitHub account
2. Render.com account (free tier available)
3. Your project code ready

---

## 📋 Step 1: Prepare Your Code

### 1.1 Initialize Git (if not already done)
```bash
git init
git add .
git commit -m "Initial commit - Ready for Render deployment"
```

### 1.2 Push to GitHub
```bash
# Create a new repository on GitHub, then:
git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPO_NAME.git
git branch -M main
git push -u origin main
```

---

## 📋 Step 2: Create Database on Render

1. **Go to Render Dashboard**: https://dashboard.render.com
2. **Click "New +"** → Select **"PostgreSQL"** or **"MySQL"**
3. **Configure Database**:
   - Name: `nexthire-db`
   - Plan: **Free** (or paid if needed)
   - Region: Choose closest to you
   - Click **"Create Database"**

4. **Copy Database Credentials**:
   - Internal Database URL (for Render services)
   - External Database URL (if needed)
   - Database Name
   - Username
   - Password
   - Host
   - Port

---

## 📋 Step 3: Deploy Web Service

### Option A: Using render.yaml (Recommended)

1. **Go to Render Dashboard** → Click **"New +"** → **"Blueprint"**
2. **Connect your GitHub repository**
3. **Select the repository** containing your code
4. **Render will detect `render.yaml`** and create services automatically
5. **Review and click "Apply"**

### Option B: Manual Setup

1. **Go to Render Dashboard** → Click **"New +"** → **"Web Service"**
2. **Connect GitHub** and select your repository
3. **Configure Service**:
   - **Name**: `nexthire-jobportal`
   - **Region**: Choose closest to you
   - **Branch**: `main` (or your default branch)
   - **Root Directory**: (leave empty if root)
   - **Runtime**: `Java`
   - **Build Command**: `./mvnw clean package -DskipTests`
   - **Start Command**: `java -jar target/JobPortalApp-0.0.1-SNAPSHOT.jar`
   - **Plan**: **Free** (or paid)

4. **Add Environment Variables**:
   ```
   SPRING_PROFILES_ACTIVE = production
   JAVA_VERSION = 17
   SPRING_DATASOURCE_URL = (from your database - use Internal Database URL)
   SPRING_DATASOURCE_USERNAME = (from database credentials)
   SPRING_DATASOURCE_PASSWORD = (from database credentials)
   APP_BASE_URL = https://your-app-name.onrender.com
   SPRING_MAIL_USERNAME = your-email@gmail.com
   SPRING_MAIL_PASSWORD = your-app-password
   APP_ADMIN_EMAIL = admin@next-hire.local
   APP_ADMIN_PASSWORD = admin@12345
   SPRING_THYMELEAF_CACHE = true
   SPRING_JPA_SHOW_SQL = false
   ```

5. **Click "Create Web Service"**

---

## 📋 Step 4: Configure Environment Variables

### Required Variables:

1. **Database Connection**:
   ```
   SPRING_DATASOURCE_URL=jdbc:mysql://your-db-host:3306/jpadb
   SPRING_DATASOURCE_USERNAME=your-db-username
   SPRING_DATASOURCE_PASSWORD=your-db-password
   ```

2. **Application URL**:
   ```
   APP_BASE_URL=https://your-app-name.onrender.com
   ```
   ⚠️ **Important**: Update this after deployment with your actual Render URL

3. **Email Configuration**:
   ```
   SPRING_MAIL_USERNAME=your-email@gmail.com
   SPRING_MAIL_PASSWORD=your-gmail-app-password
   ```
   📧 **Note**: Use Gmail App Password, not regular password

---

## 📋 Step 5: Wait for Deployment

1. Render will:
   - Clone your repository
   - Build your application
   - Deploy it
   - This takes **5-10 minutes** for first deployment

2. **Monitor the logs** in Render dashboard

3. **Check for errors** and fix if needed

---

## 📋 Step 6: Update APP_BASE_URL

After deployment completes:

1. **Copy your Render URL** (e.g., `https://nexthire-jobportal.onrender.com`)
2. **Go to Environment Variables** in Render dashboard
3. **Update `APP_BASE_URL`** with your actual URL
4. **Redeploy** (or it will auto-redeploy on next push)

---

## 🔗 Your Deployed URL

Once deployed, your application will be available at:
```
https://your-app-name.onrender.com
```

Example:
```
https://nexthire-jobportal.onrender.com
```

---

## 🔧 Troubleshooting

### Build Fails
- Check Maven wrapper exists (`mvnw` file)
- Verify Java version (should be 17)
- Check build logs for errors

### Database Connection Issues
- Verify database credentials
- Use **Internal Database URL** for Render services
- Check database is running

### Application Won't Start
- Check start command is correct
- Verify JAR file name matches
- Check application logs

### Static Files Not Loading
- Verify resource paths
- Check `application.properties` settings
- Ensure files are committed to Git

### Email Not Working
- Verify Gmail App Password (not regular password)
- Check SMTP settings
- Test email configuration

---

## 📝 Important Notes

### Free Tier Limitations:
- ⚠️ **Spins down after 15 minutes of inactivity**
- ⚠️ **First request after spin-down takes ~30 seconds**
- ⚠️ **512MB RAM limit**
- ⚠️ **Limited CPU**

### Upgrade to Paid:
- No spin-down
- More resources
- Better performance
- Custom domains

### Auto-Deploy:
- Render auto-deploys on every Git push
- Monitor deployments in dashboard
- Rollback available if needed

---

## ✅ Post-Deployment Checklist

- [ ] Application is accessible via Render URL
- [ ] Database connection working
- [ ] Can register new users
- [ ] Can login
- [ ] Can create job posts (HR)
- [ ] Can apply for jobs
- [ ] Email notifications working
- [ ] File uploads working
- [ ] Mobile responsive design working
- [ ] All features functional

---

## 🎉 Success!

Your NextHire application is now live on Render.com!

**Share your URL**: `https://your-app-name.onrender.com`

---

## 📞 Need Help?

- Render Documentation: https://render.com/docs
- Render Support: support@render.com
- Check application logs in Render dashboard

