# 🔄 Switching to PostgreSQL for Render.com

Since Render.com free tier uses PostgreSQL, you need to update your application.

## Option 1: Quick Switch to PostgreSQL (Recommended)

### Step 1: Update pom.xml
Replace MySQL dependency with PostgreSQL:

```xml
<!-- Remove this -->
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>

<!-- Add this -->
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

### Step 2: Update application-production.properties
Change the dialect:

```properties
# Change from:
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect

# To:
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

### Step 3: Database URL Format
Render provides PostgreSQL URL in this format:
```
postgresql://user:password@host:port/database
```

Spring Boot will automatically convert it to:
```
jdbc:postgresql://host:port/database?user=user&password=password
```

---

## Option 2: Keep MySQL (Use External Service)

If you prefer to keep MySQL:

1. **Use PlanetScale** (Free MySQL):
   - Sign up: https://planetscale.com
   - Create database
   - Get connection string
   - Use in `SPRING_DATASOURCE_URL`

2. **Use Railway MySQL** (Free tier):
   - Sign up: https://railway.app
   - Create MySQL service
   - Get connection string

3. **Use Aiven** (Free tier):
   - Sign up: https://aiven.io
   - Create MySQL service

---

## Recommendation

**Use PostgreSQL** - It's easier and free on Render.com!

