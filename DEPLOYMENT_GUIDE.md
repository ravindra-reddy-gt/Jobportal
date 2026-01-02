# NextHire - Deployment Guide for Mobile & Desktop

## 📱 Responsive Design Features

This application is fully responsive and works on:
- ✅ Mobile phones (320px and up)
- ✅ Tablets (768px and up)
- ✅ Laptops (1024px and up)
- ✅ Desktops (1400px and up)

## 🎨 Responsive Features Implemented

### 1. **Mobile Menu**
- Hamburger menu toggle on mobile devices
- Collapsible navigation menu
- Touch-friendly buttons (minimum 44x44px)

### 2. **Responsive Layout**
- Flexible grid system
- Auto-stacking columns on mobile
- Responsive images (max-width: 100%)
- Fluid containers

### 3. **Touch Optimization**
- Large tap targets (44px minimum)
- 16px font size on inputs (prevents iOS zoom)
- Swipe-friendly carousels
- Touch scrolling for tables

### 4. **Breakpoints**
- **320px**: Extra small devices
- **480px**: Small mobile devices
- **768px**: Tablets (mobile menu activates)
- **1024px**: Large tablets/small laptops
- **1400px+**: Desktops

## 🚀 Deployment Steps

### Option 1: Deploy to Cloud (Recommended)

#### **Heroku Deployment**
1. Install Heroku CLI
2. Login: `heroku login`
3. Create app: `heroku create your-app-name`
4. Add MySQL addon: `heroku addons:create cleardb:ignite`
5. Update `application.properties`:
   ```properties
   spring.datasource.url=${CLEARDB_DATABASE_URL}
   spring.datasource.username=${CLEARDB_USERNAME}
   spring.datasource.password=${CLEARDB_PASSWORD}
   app.base.url=https://your-app-name.herokuapp.com
   ```
6. Deploy: `git push heroku main`

#### **AWS Elastic Beanstalk**
1. Install EB CLI
2. Initialize: `eb init`
3. Create environment: `eb create`
4. Configure database (RDS MySQL)
5. Deploy: `eb deploy`

#### **DigitalOcean App Platform**
1. Connect GitHub repository
2. Configure build settings
3. Add MySQL database
4. Set environment variables
5. Deploy automatically

### Option 2: Traditional Server Deployment

#### **Requirements**
- Java 17 or higher
- MySQL 8.0 or higher
- 2GB RAM minimum
- 10GB storage

#### **Steps**
1. **Build the application:**
   ```bash
   mvn clean package
   ```

2. **Create production `application.properties`:**
   ```properties
   server.port=8080
   spring.datasource.url=jdbc:mysql://your-db-host:3306/jpadb
   spring.datasource.username=your-db-user
   spring.datasource.password=your-db-password
   app.base.url=https://your-domain.com
   spring.thymeleaf.cache=true
   spring.jpa.show-sql=false
   ```

3. **Run the application:**
   ```bash
   java -jar target/JobPortalApp-0.0.1-SNAPSHOT.jar
   ```

4. **Use a process manager (PM2, systemd, etc.)**

### Option 3: Docker Deployment

1. **Create Dockerfile:**
   ```dockerfile
   FROM openjdk:17-jdk-slim
   WORKDIR /app
   COPY target/JobPortalApp-0.0.1-SNAPSHOT.jar app.jar
   EXPOSE 8080
   ENTRYPOINT ["java", "-jar", "app.jar"]
   ```

2. **Build and run:**
   ```bash
   docker build -t nexthire .
   docker run -p 8080:8080 nexthire
   ```

## 🔧 Configuration for Production

### Environment Variables
Set these in your hosting platform:
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `APP_BASE_URL`
- `SPRING_MAIL_USERNAME`
- `SPRING_MAIL_PASSWORD`

### Security Checklist
- [ ] Change default admin credentials
- [ ] Use strong database passwords
- [ ] Enable HTTPS/SSL
- [ ] Set `spring.thymeleaf.cache=true` in production
- [ ] Set `spring.jpa.show-sql=false` in production
- [ ] Configure CORS if needed
- [ ] Set up firewall rules

## 📱 Mobile Testing

### Test on Real Devices
1. **iOS Devices**: Safari, Chrome
2. **Android Devices**: Chrome, Firefox
3. **Tablets**: iPad, Android tablets

### Browser Testing
- Chrome (Mobile & Desktop)
- Firefox (Mobile & Desktop)
- Safari (iOS & macOS)
- Edge (Desktop)

### Responsive Testing Tools
- Chrome DevTools (Device Mode)
- BrowserStack
- Responsive Design Mode in Firefox

## 🌐 Domain & SSL Setup

1. **Point domain to your server**
2. **Install SSL certificate** (Let's Encrypt recommended)
3. **Update `app.base.url`** in application.properties
4. **Configure reverse proxy** (Nginx/Apache) if needed

## 📊 Performance Optimization

### For Mobile
- Images are optimized (max-width: 100%)
- CSS is minified
- JavaScript is loaded asynchronously
- Touch events are optimized

### For Desktop
- Full feature set available
- Larger images and layouts
- Desktop-optimized navigation

## 🐛 Troubleshooting

### Mobile Issues
- **Menu not working**: Check if `mobile-menu.js` is loaded
- **Zoom on input**: Ensure inputs have `font-size: 16px`
- **Layout broken**: Check viewport meta tag is present
- **Buttons too small**: Verify min-height: 44px in CSS

### Deployment Issues
- **Database connection**: Check credentials and firewall
- **Static files not loading**: Verify resource paths
- **Email not sending**: Check SMTP configuration
- **Port conflicts**: Change `server.port` if needed

## 📞 Support

For deployment assistance, check:
- Spring Boot documentation
- Your hosting provider's documentation
- Application logs for errors

---

**Note**: Always test thoroughly on multiple devices before going live!

