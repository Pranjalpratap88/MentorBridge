# 🔧 MongoDB Atlas Connection Troubleshooting Guide

**Date**: July 27, 2026  
**Issue**: SSL Connection Error preventing Spring Boot from connecting to MongoDB Atlas

---

## 🚨 Current Error

```
javax.net.ssl.SSLException: (internal_error) Received fatal alert: internal_error
MongoTimeoutException: Timed out after 30000 ms while waiting for a server
```

**Affected Servers:**
- ac-baiohnu-shard-00-00.gjefpsn.mongodb.net:27017
- ac-baiohnu-shard-00-01.gjefpsn.mongodb.net:27017
- ac-baiohnu-shard-00-02.gjefpsn.mongodb.net:27017

---

## ✅ SOLUTION STEPS (In Priority Order)

### **Step 1: Check MongoDB Atlas IP Whitelist** ⭐ (MOST LIKELY ISSUE)

MongoDB Atlas blocks all connections by default unless your IP is whitelisted.

#### Fix:
1. Go to **MongoDB Atlas Dashboard**: https://cloud.mongodb.com/
2. Select your **Cluster0** project
3. Click **Network Access** in left sidebar
4. Check if your current IP address is whitelisted
5. Add your IP or allow all IPs temporarily:
   - Click **"+ ADD IP ADDRESS"**
   - Option A: Click **"ADD CURRENT IP ADDRESS"** (recommended for testing)
   - Option B: Enter **0.0.0.0/0** to allow all IPs (⚠️ not secure for production)
6. Click **"Confirm"**
7. Wait 1-2 minutes for the change to propagate

#### Verify Your Current IP:
```bash
curl ifconfig.me
```

---

### **Step 2: Verify MongoDB Atlas Cluster is Running**

#### Check Cluster Status:
1. Go to **MongoDB Atlas Dashboard**: https://cloud.mongodb.com/
2. Check if **Cluster0** shows **"Active"** status
3. If it shows **"Paused"** or **"Deleted"**:
   - Click **"Resume"** to start the cluster
   - Wait 2-3 minutes for cluster to become active

---

### **Step 3: Verify Connection String Credentials**

#### Current Connection String:
```
mongodb+srv://rajputboy88211_db_user:lT8ehnqQWbocND7G@cluster0.gjefpsn.mongodb.net/mentorbridge_db
```

#### Verify Credentials:
1. Go to **Database Access** in MongoDB Atlas
2. Check if user `rajputboy88211_db_user` exists
3. If password was changed, get new connection string:
   - Go to **Database** → **Connect** → **Connect your application**
   - Copy the new connection string
   - Update in `application.properties`

---

### **Step 4: Test Connection Manually**

#### Option A: Using MongoDB Compass (GUI)
1. Download MongoDB Compass: https://www.mongodb.com/try/download/compass
2. Paste connection string:
   ```
   mongodb+srv://rajputboy88211_db_user:lT8ehnqQWbocND7G@cluster0.gjefpsn.mongodb.net/mentorbridge_db
   ```
3. Click **Connect**
4. If successful, the issue is with your Java application
5. If failed, the issue is with MongoDB Atlas configuration

#### Option B: Using mongosh (CLI)
```bash
mongosh "mongodb+srv://rajputboy88211_db_user:lT8ehnqQWbocND7G@cluster0.gjefpsn.mongodb.net/mentorbridge_db"
```

---

### **Step 5: Check Firewall / VPN**

#### Check if port 27017 is blocked:
```bash
# Test if MongoDB port is reachable
curl -v telnet://ac-baiohnu-shard-00-00.gjefpsn.mongodb.net:27017
```

#### Common Issues:
- Corporate firewall blocking MongoDB ports
- VPN interfering with MongoDB Atlas connections
- Antivirus blocking outbound connections

#### Solutions:
- Temporarily disable VPN
- Check firewall rules
- Add exception for MongoDB ports (27017, 27018, 27019)

---

### **Step 6: Update Java SSL Configuration (Last Resort)**

If none of the above work, the issue might be with Java SSL/TLS.

#### Add to `application.properties`:
```properties
# MongoDB SSL Configuration
spring.data.mongodb.uri=mongodb+srv://rajputboy88211_db_user:lT8ehnqQWbocND7G@cluster0.gjefpsn.mongodb.net/mentorbridge_db?retryWrites=true&w=majority&ssl=true&tlsAllowInvalidCertificates=true
```

⚠️ **WARNING**: `tlsAllowInvalidCertificates=true` is NOT recommended for production!

---

## 🧪 After Fixing - Test Connection

Once you've completed the fixes above:

### 1. Restart the application:
```bash
cd e:\MentorBridge\backEnd
mvn spring-boot:run
```

### 2. Watch for successful connection:
Look for these log messages:
```
✅ Cluster created with settings {hosts=[...], mode=MULTIPLE}
✅ Discovered replica set primary
✅ Opened connection to cluster
✅ Started MentorBridge Application
```

### 3. Test a simple API call:
```bash
# Health check (if you have one)
curl http://localhost:8080/actuator/health

# Or check server is running
curl http://localhost:8080/api/auth/test
```

---

## 📝 Common MongoDB Atlas Issues & Solutions

| Issue | Symptom | Solution |
|-------|---------|----------|
| **IP Not Whitelisted** | SSL timeout/connection refused | Add IP to Network Access |
| **Cluster Paused** | Connection timeout | Resume cluster in Atlas |
| **Wrong Credentials** | Authentication failed | Verify user/password in Database Access |
| **Firewall Block** | Port 27017 unreachable | Add firewall exception |
| **VPN Interference** | Intermittent connection | Disable VPN temporarily |
| **Old Connection String** | DNS resolution fails | Get fresh connection string |

---

## 🎯 Quick Checklist

Before starting the server again, verify:

- [ ] Current IP is whitelisted in MongoDB Atlas Network Access
- [ ] Cluster0 shows "Active" status (not paused)
- [ ] User `rajputboy88211_db_user` exists in Database Access
- [ ] Connection string in `application.properties` is correct
- [ ] No VPN blocking MongoDB ports
- [ ] Port 27017 is not blocked by firewall
- [ ] Can connect using MongoDB Compass with same connection string

---

## 📞 Need More Help?

### MongoDB Atlas Support:
- Documentation: https://www.mongodb.com/docs/atlas/
- Support Portal: https://support.mongodb.com/
- Community Forums: https://www.mongodb.com/community/forums/

### Connection String Format:
```
mongodb+srv://<username>:<password>@<cluster-url>/<database>?<options>
```

**Your Cluster Details:**
- Username: `rajputboy88211_db_user`
- Cluster: `cluster0.gjefpsn.mongodb.net`
- Database: `mentorbridge_db`

---

## 🔄 Next Steps After Successful Connection

Once the connection works:

1. ✅ Verify collections are created automatically
2. ✅ Test user registration API
3. ✅ Test user login API
4. ✅ Verify JWT token generation
5. ✅ Test all CRUD operations
6. ✅ Check MongoDB Atlas dashboard for data

---

**Status**: ⏸️ **WAITING FOR MONGODB ATLAS CONFIGURATION**

The code migration is **100% complete**. We just need to fix the MongoDB Atlas connection!

