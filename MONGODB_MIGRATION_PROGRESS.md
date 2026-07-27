# MongoDB Migration Progress - Session 1

## ✅ COMPLETED IN THIS SESSION

### Phase 1: Dependencies (100% Complete)
- ✅ Updated `pom.xml`
- ✅ Removed `spring-boot-starter-data-jpa`
- ✅ Removed `mysql-connector-j`
- ✅ Added `spring-boot-starter-data-mongodb`

### Phase 2: Configuration (100% Complete)
- ✅ Updated `application.properties`
- ✅ Removed all MySQL/JPA configuration
- ✅ Added MongoDB Atlas connection string
- ✅ Database: `mentorbridge_db`
- ✅ Cluster: `cluster0.gjefpsn.mongodb.net`

---

## 🔄 NEXT SESSION: MODEL CLASSES CONVERSION

### Critical Models to Convert (Priority Order):

#### 1. User.java (PRIORITY 1)
**Current**: JPA Entity with @Entity, @Table, @GeneratedValue  
**Changes Needed**:
```java
// REMOVE
import jakarta.persistence.*;

// ADD
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.index.Indexed;

// CHANGE
@Entity → @Document(collection = "users")
@Table(name = "users") → DELETE
@Id @GeneratedValue → @Id (MongoDB auto-generates)
private Long id → private String id
@Column → @Field or remove
@ElementCollection → @DBRef or embedded list
@ManyToMany → @DBRef List<String> (store IDs)
```

#### 2. Query.java
- Change @Entity to @Document
- Change Long id → String id
- Convert relationships to @DBRef
- User references become String userId

#### 3. Response.java
- Convert to MongoDB document
- Change foreign keys to String references

#### 4. Connection.java
- Many-to-many becomes two String fields
- senderId, receiverId as String

#### 5. Message.java
- Sender/receiver as String IDs

#### 6. Notification.java
- Actor/recipient as String IDs

#### 7. Resume.java
- Owner as String ownerId

#### 8. ResumeReview.java
- Resume reference as String

#### 9. ResumeComment.java
- Resume/user references as String

#### 10. Feedback.java
- User references as String

#### 11. OtpVerification.java
- Simple document, email as indexed field

#### 12. MentorLevel.java
- Simple document collection

#### 13. MentorActivity.java
- User reference as String

---

## 📝 MODEL CONVERSION TEMPLATE

For EACH model file, follow this pattern:

```java
// OLD (JPA)
package com.myanatomy.sandboxpro.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "table_name")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ModelName {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String field;
    
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}

// NEW (MongoDB)
package com.myanatomy.sandboxpro.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.*;

@Document(collection = "table_name")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ModelName {
    @Id
    private String id;
    
    @Indexed
    private String field;
    
    // Option A: Reference by ID (recommended)
    private String userId;
    
    // Option B: Full reference (use sparingly)
    @DBRef
    private User user;
}
```

---

## 🔄 REPOSITORY CONVERSION TEMPLATE

For EACH repository file:

```java
// OLD (JPA)
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}

// NEW (MongoDB)
public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByEmail(String email);
    // Query derivation works the same!
}
```

---

## 🔄 SERVICE LAYER CHANGES

### Key Changes Needed:

1. **ID Type Changes**:
   ```java
   // OLD
   public User getUserById(Long id)
   
   // NEW
   public User getUserById(String id)
   ```

2. **Remove JdbcTemplate Usage**:
   ```java
   // OLD (AdminServiceImpl, UserServiceImpl)
   jdbcTemplate.update("DELETE FROM...", userId);
   
   // NEW
   userRepository.deleteById(userId);
   // Or use MongoTemplate for complex queries
   ```

3. **Transaction Handling**:
   ```java
   // OLD
   @Transactional
   
   // NEW
   @Transactional (still works but configure MongoDB transactions)
   ```

4. **Cascade Deletes**:
   ```java
   // OLD: Database handles cascades
   
   // NEW: Manual cascade in service layer
   public void deleteUser(String userId) {
       queryRepository.deleteByUserId(userId);
       responseRepository.deleteByUserId(userId);
       userRepository.deleteById(userId);
   }
   ```

---

## 🔄 CONTROLLER CHANGES

Minimal changes - just update parameter types:

```java
// OLD
@GetMapping("/{id}")
public ResponseEntity<User> getUser(@PathVariable Long id)

// NEW
@GetMapping("/{id}")
public ResponseEntity<User> getUser(@PathVariable String id)
```

---

## 🔄 DTO CHANGES

Update all ID fields:

```java
// OLD
private Long id;
private Long userId;

// NEW
private String id;
private String userId;
```

---

## 📊 FILES TO CONVERT (Checklist)

### Models (13 files):
- [ ] User.java
- [ ] Query.java
- [ ] Response.java  
- [ ] Connection.java
- [ ] Message.java
- [ ] Notification.java
- [ ] Resume.java
- [ ] ResumeReview.java
- [ ] ResumeComment.java
- [ ] Feedback.java
- [ ] OtpVerification.java
- [ ] MentorLevel.java
- [ ] MentorActivity.java

### Repositories (13 files):
- [ ] UserRepository.java
- [ ] QueryRepository.java
- [ ] ResponseRepository.java
- [ ] ConnectionRepository.java
- [ ] MessageRepository.java
- [ ] NotificationRepository.java
- [ ] ResumeRepository.java
- [ ] ResumeReviewRepository.java
- [ ] ResumeCommentRepository.java
- [ ] FeedbackRepository.java
- [ ] OtpVerificationRepository.java
- [ ] MentorLevelRepository.java
- [ ] MentorActivityRepository.java

### Services (Complex - 20+ files):
- [ ] UserServiceImpl.java (COMPLEX - cascade deletes)
- [ ] AdminServiceImpl.java (COMPLEX - JdbcTemplate)
- [ ] QueryServiceImpl.java
- [ ] ResponseServiceImpl.java
- [ ] ConnectionServiceImpl.java
- [ ] MessageServiceImpl.java
- [ ] NotificationServiceImpl.java
- [ ] ResumeServiceImpl.java
- [ ] FeedbackServiceImpl.java
- [ ] OtpService.java
- [ ] MentorLevelServiceImpl.java
- [ ] AuthServiceImpl.java
- [ ] EmailService.java (minimal changes)

### Controllers (13 files):
- [ ] All controllers - just change Long → String

### DTOs (20+ files):
- [ ] All DTOs - change Long → String

---

## 🚀 NEXT SESSION START HERE

1. Open conversation with: "Continue MongoDB migration from User.java"
2. I'll start converting models one by one
3. Then repositories
4. Then services (most complex)
5. Then controllers and DTOs

---

## ⚠️ IMPORTANT NOTES

### Data Migration
- Current: MySQL has data
- MongoDB: Will be empty initially
- Need data migration script (later phase)
- For now: Fresh start with MongoDB

### Testing Strategy
1. Convert all models first
2. Convert all repositories
3. Test compilation
4. Convert services one by one
5. Test each feature incrementally

### Rollback
- Keep MySQL data intact
- Can rollback by reverting git changes
- MongoDB cluster can be deleted/recreated

---

## 📞 Session 1 Summary

**Completed**: Dependencies + Configuration  
**Next**: Model conversion (13 files)  
**Status**: 🟡 IN PROGRESS (15% complete)  
**Time**: ~30 minutes used  
**Remaining**: ~2-3 hours estimated

---

**Continue in next conversation!** 🚀
