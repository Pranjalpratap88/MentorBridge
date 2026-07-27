# Pre-Push Checklist for GitHub

**Date**: July 27, 2026  
**Status**: ✅ Ready for review before pushing

---

## 🔒 Security Checklist

### Critical - Must Complete Before Push:

- [ ] **Verify `application.properties` is git-ignored**
  ```bash
  git check-ignore backEnd/src/main/resources/application.properties
  # Should output: backEnd/src/main/resources/application.properties
  ```

- [ ] **Check no sensitive data in staged files**
  ```bash
  git diff --cached | grep -i "password\|secret\|key\|mongodb"
  # Should return nothing or only template files
  ```

- [ ] **Verify `.env` files are ignored**
  ```bash
  git status | grep .env
  # Should show nothing
  ```

- [ ] **Remove any hardcoded credentials**
  - Search for: passwords, API keys, MongoDB URIs, JWT secrets
  - Replace with environment variables or template placeholders

- [ ] **Check `application.properties.template` has NO real credentials**
  - Only placeholders: `YOUR_USERNAME`, `YOUR_PASSWORD`, etc.
  - MongoDB URI should have template format
  - JWT secret should be `YOUR_SECRET_KEY_HERE`

---

## 📁 File Verification

### Files That MUST Be Ignored (git-ignored):

```bash
# Check these are NOT tracked:
git ls-files | grep -E "application\.properties$|\.env$|\.env\.local|uploads/"
# Should return NOTHING

# If any show up, remove them:
git rm --cached backEnd/src/main/resources/application.properties
git rm --cached .env
git rm --cached .env.local
git rm -r --cached backEnd/uploads/
```

### Files That MUST Be Included (committed):

```bash
# Check these ARE tracked:
git ls-files | grep -E "application\.properties\.template$|\.gitignore$|README\.md$"
# Should show all three files
```

---

## 🧹 Clean Up Checklist

### Remove Temporary/Test Files:

- [ ] **Delete test SQL scripts with real data**
  ```bash
  # These are git-ignored but good to clean up:
  rm backEnd/create_test_user.sql
  rm backEnd/create_mentor_test_users.sql
  rm backEnd/*_test*.sql
  ```

- [ ] **Remove uploaded files**
  ```bash
  rm -rf backEnd/uploads/*
  ```

- [ ] **Clear logs**
  ```bash
  rm -rf backEnd/*.log
  rm -rf backEnd/logs/
  rm -rf frontEnd/*.log
  ```

- [ ] **Remove build artifacts**
  ```bash
  # Backend
  rm -rf backEnd/target/
  
  # Frontend
  rm -rf frontEnd/dist/
  rm -rf frontEnd/build/
  rm -rf frontEnd/.vite/
  ```

- [ ] **Remove migration documentation (optional)**
  ```bash
  # These files contain our session history - you may want to keep or remove:
  # rm MIGRATION_*.md
  # rm MONGODB_*.md
  # rm SESSION_SUMMARY_*.md
  # rm FRONTEND_ROLE_FIX.md
  # rm BACK_BUTTON_*.md
  # rm PRE_PUSH_CHECKLIST.md
  # rm QUICK_FIX_GUIDE.md
  ```

---

## 📝 Documentation Review

### Update Before Push:

- [ ] **README.md**
  - [x] Updated with MongoDB Atlas instructions
  - [x] Removed MySQL references
  - [x] Added troubleshooting section
  - [x] Current prerequisites listed
  - [ ] Add your GitHub repo URL
  - [ ] Update screenshots (if any)

- [ ] **application.properties.template**
  - [x] MongoDB configuration template
  - [x] No real credentials
  - [x] Clear instructions
  - [x] All required properties included

- [ ] **LICENSE file**
  - [ ] Add LICENSE file if not present
  - [ ] Choose appropriate license (MIT, Apache 2.0, etc.)

- [ ] **.gitignore**
  - [x] Comprehensive rules
  - [x] Covers all sensitive files
  - [x] Backend and frontend patterns

---

## 🧪 Code Quality Checks

### Backend:

- [ ] **No compilation errors**
  ```bash
  cd backEnd
  mvn clean compile
  # Should end with: BUILD SUCCESS
  ```

- [ ] **No TODO/FIXME with sensitive info**
  ```bash
  grep -r "TODO.*password\|FIXME.*secret" backEnd/src/
  # Should return nothing
  ```

- [ ] **Remove debug code**
  - No `System.out.println()` with sensitive data
  - No commented-out credentials
  - No debug logging with passwords

### Frontend:

- [ ] **No build errors**
  ```bash
  cd frontEnd
  npm run build
  # Should complete successfully
  ```

- [ ] **No console.log with sensitive data**
  ```bash
  grep -r "console\.log.*password\|console\.log.*token" frontEnd/src/
  # Should return nothing or only safe logs
  ```

- [ ] **No hardcoded API URLs in production**
  - Check for `localhost:8080` in production code
  - Use environment variables for API base URL

---

## 🔍 Git Status Review

### Before Committing:

```bash
# Check what will be committed:
git status

# Review all changes:
git diff

# Check staged changes:
git diff --cached
```

### Verify:
- [ ] No `application.properties` (real credentials) in staging
- [ ] No `.env` files in staging
- [ ] No `uploads/` directory in staging
- [ ] No `target/` or `dist/` directories in staging
- [ ] No log files in staging
- [ ] No database dumps in staging
- [ ] `application.properties.template` IS in staging

---

## 📦 Commit Preparation

### Create Meaningful Commit Message:

```bash
git add .
git status  # Final check

# Good commit message format:
git commit -m "feat: MongoDB Atlas migration complete

- Migrated from MySQL to MongoDB Atlas
- Updated all models, repositories, services, controllers
- Fixed role-based access control for query responses
- Fixed back button navigation issues
- Updated documentation and configuration templates
- Added comprehensive .gitignore rules

Database: MongoDB Atlas (cloud-hosted)
Backend: Spring Boot 3.2.4 + Spring Data MongoDB
Frontend: React 18 + Vite + Tailwind CSS

Breaking Changes:
- Database changed from MySQL to MongoDB
- All entity IDs changed from Long to String (ObjectId)
- Manual cascade delete operations required
- Configuration file format changed

Closes #[issue-number]"
```

---

## 🚀 Pre-Push Commands

### Final Verification:

```bash
# 1. Ensure we're on the right branch
git branch
# Should show: * main (or your working branch)

# 2. Pull latest changes (if working with team)
git pull origin main

# 3. Run tests (if you have them)
cd backEnd && mvn test
cd ../frontEnd && npm test

# 4. Check remote
git remote -v
# Verify pointing to correct repository

# 5. Dry-run push to see what will be pushed
git push --dry-run origin main

# 6. Verify file count
git ls-files | wc -l
# Should be reasonable (not thousands due to node_modules or target/)
```

---

## ✅ Final Checklist Before `git push`

### Security:
- [ ] No credentials in any tracked files
- [ ] `application.properties` is git-ignored
- [ ] `.env` files are git-ignored
- [ ] All secrets in template files are placeholders

### Code Quality:
- [ ] Backend compiles without errors
- [ ] Frontend builds without errors
- [ ] No TODO/FIXME with sensitive info
- [ ] Code is clean and documented

### Documentation:
- [ ] README.md is up to date
- [ ] Configuration templates are correct
- [ ] .gitignore is comprehensive
- [ ] LICENSE file exists

### Repository:
- [ ] Correct branch selected
- [ ] Meaningful commit message
- [ ] No large files (> 50MB)
- [ ] No unnecessary files (node_modules, target, uploads, logs)

---

## 🎯 Push Commands

### Safe Push Process:

```bash
# Option 1: Push to main
git push origin main

# Option 2: Push to a feature branch first (recommended)
git checkout -b mongodb-migration
git push -u origin mongodb-migration
# Then create Pull Request on GitHub

# Option 3: Force push (DANGEROUS - only if necessary)
# git push --force origin main
# ⚠️ Use only if you're absolutely sure!
```

---

## 📋 Post-Push Verification

### After Pushing:

1. **Check GitHub Repository:**
   - [ ] Files are present and correct
   - [ ] No `application.properties` visible
   - [ ] `application.properties.template` is present
   - [ ] README.md displays correctly
   - [ ] .gitignore is working

2. **Test Fresh Clone:**
   ```bash
   cd /tmp
   git clone <your-repo-url>
   cd MentorBridge
   
   # Verify setup works:
   cd backEnd/src/main/resources
   ls -la
   # Should show: application.properties.template (not application.properties)
   
   # Try to set up:
   cp application.properties.template application.properties
   # Should work without errors
   ```

3. **Security Scan (Optional):**
   - Use GitHub secret scanning alerts
   - Check for exposed credentials
   - Review Dependabot alerts

---

## 🛡️ What to Do If You Accidentally Push Secrets

### Emergency Response:

1. **Rotate ALL compromised secrets immediately:**
   - Change MongoDB Atlas password
   - Generate new JWT secret
   - Create new Gmail App Password
   - Rotate any other exposed credentials

2. **Remove from Git history:**
   ```bash
   # Install BFG Repo-Cleaner or use git-filter-branch
   bfg --delete-files application.properties
   git push --force origin main
   ```

3. **Inform team/users:**
   - If public repo: Assume secrets are compromised
   - Force password reset if needed
   - Update security documentation

4. **Review access logs:**
   - Check MongoDB Atlas access logs
   - Check for unauthorized API calls
   - Monitor for suspicious activity

---

## 📚 Additional Resources

### GitHub Documentation:
- [Removing sensitive data](https://docs.github.com/en/authentication/keeping-your-account-and-data-secure/removing-sensitive-data-from-a-repository)
- [.gitignore templates](https://github.com/github/gitignore)
- [About secret scanning](https://docs.github.com/en/code-security/secret-scanning/about-secret-scanning)

### Security Tools:
- [git-secrets](https://github.com/awslabs/git-secrets) - Prevent committing secrets
- [BFG Repo-Cleaner](https://rtyley.github.io/bfg-repo-cleaner/) - Remove sensitive data from history
- [Gitleaks](https://github.com/zricethezav/gitleaks) - Scan for secrets

---

## ✨ You're Ready!

Once all checkboxes are marked:

```bash
git push origin main
```

🎉 **Congratulations! Your MentorBridge project is now on GitHub!** 🎉

---

**Prepared By**: Kiro AI Assistant  
**Status**: Ready for final review  
**Next Step**: Complete checklist → Push to GitHub  

